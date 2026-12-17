package com.example.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.data.local.ChannelPostEntity
import com.example.data.local.CommunityDao
import com.example.data.local.CommunitySpaceEntity
import com.example.data.local.GroupChatMessageEntity
import com.example.data.local.SpaceMemberEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.FirebaseSpaceSyncDataSource
import com.example.model.SyncState
import com.example.model.SyncStatusState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Coordinates bidirectional offline-first synchronization between Room and Firestore.
 * Uses single-flight locking, UUID deduplication, conflict resolution, and automatic
 * retry when connectivity returns (unless manual Offline Mode is enabled).
 */
class SmartSyncEngine(
  private val context: Context,
  private val dao: CommunityDao,
  private val remote: FirebaseSpaceSyncDataSource,
  private val prefsRepository: UserPreferencesRepository,
  private val scope: CoroutineScope,
) {
  private val syncMutex = Mutex()
  private val _isDeviceConnected = MutableStateFlow(checkNetworkConnected())
  val isDeviceConnected: StateFlow<Boolean> = _isDeviceConnected

  private val _syncStatus = MutableStateFlow(SyncStatusState())
  val syncStatus: StateFlow<SyncStatusState> = _syncStatus

  private var networkCallback: ConnectivityManager.NetworkCallback? = null

  init {
    registerConnectivityObserver()
    scope.launch {
      combine(
        dao.observePendingSyncCount(),
        dao.observeConflictCount(),
        prefsRepository.preferencesFlow,
      ) { pending, conflicts, prefs ->
        Triple(pending, conflicts, prefs.lastSuccessfulSyncMillis)
      }.collect { (pending, conflicts, lastSync) ->
        _syncStatus.value =
          _syncStatus.value.copy(
            pendingCount = pending,
            conflictCount = conflicts,
            lastSyncMillis = lastSync,
          )
      }
    }
  }

  private fun registerConnectivityObserver() {
    runCatching {
      val cm =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
      val request =
        NetworkRequest.Builder()
          .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
          .build()
      val cb =
        object : ConnectivityManager.NetworkCallback() {
          override fun onAvailable(network: Network) {
            _isDeviceConnected.value = true
            scope.launch(Dispatchers.IO) {
              val prefs = prefsRepository.preferencesFlow.first()
              if (!prefs.manualOfflineMode) {
                syncNow(force = false)
              }
            }
          }

          override fun onLost(network: Network) {
            _isDeviceConnected.value = checkNetworkConnected()
          }
        }
      cm.registerNetworkCallback(request, cb)
      networkCallback = cb
    }
  }

  fun unregister() {
    runCatching {
      val cm =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
      networkCallback?.let { cm.unregisterNetworkCallback(it) }
    }
  }

  suspend fun syncNow(force: Boolean = true): Result<Int> {
    val prefs = prefsRepository.preferencesFlow.first()
    if (prefs.manualOfflineMode && !force) {
      return Result.success(0)
    }
    if (!checkNetworkConnected()) {
      _syncStatus.value =
        _syncStatus.value.copy(
          isSyncing = false,
          lastError = "OFFLINE_NO_NETWORK",
        )
      return Result.failure(IllegalStateException("OFFLINE_NO_NETWORK"))
    }

    return syncMutex.withLock {
      var syncedItems = 0
      runCatching {
        _syncStatus.value =
          _syncStatus.value.copy(
            isSyncing = true,
            progress = 0.1f,
            currentLabel = "AUTH",
            lastError = null,
          )
        val uid = remote.ensureUid()

        // 1. Push pending local spaces (skip isLocalOnly == true)
        val pendingSpaces = dao.getPendingSyncSpaces().filter { !it.isLocalOnly }
        _syncStatus.value = _syncStatus.value.copy(progress = 0.25f, currentLabel = "PUSH_SPACES")
        for (entity in pendingSpaces) {
          val domain = entity.toDomain()
          if (remote.pushSpace(domain, uid).isSuccess) {
            dao.upsertSpace(CommunitySpaceEntity.fromDomain(domain.copy(syncState = SyncState.SYNCED)))
            syncedItems++
          }
        }

        // 2. Push pending posts
        val pendingPosts = dao.getPendingSyncPosts()
        _syncStatus.value = _syncStatus.value.copy(progress = 0.42f, currentLabel = "PUSH_POSTS")
        for (entity in pendingPosts) {
          val space = dao.getSpaceByIdOnce(entity.spaceId)?.toDomain()
          if (space != null && space.isLocalOnly) continue
          val domain = entity.toDomain()
          if (remote.pushPost(domain, uid).isSuccess) {
            dao.upsertPost(ChannelPostEntity.fromDomain(domain.copy(syncState = SyncState.SYNCED)))
            syncedItems++
          }
        }

        // 3. Push pending messages
        val pendingMessages = dao.getPendingSyncMessages()
        _syncStatus.value = _syncStatus.value.copy(progress = 0.58f, currentLabel = "PUSH_MESSAGES")
        for (entity in pendingMessages) {
          val space = dao.getSpaceByIdOnce(entity.spaceId)?.toDomain()
          if (space != null && space.isLocalOnly) continue
          val domain = entity.toDomain()
          if (remote.pushMessage(domain, uid).isSuccess) {
            dao.upsertMessage(GroupChatMessageEntity.fromDomain(domain.copy(syncState = SyncState.SYNCED)))
            syncedItems++
          }
        }

        // 4. Push pending members
        val pendingMembers = dao.getPendingSyncMembers()
        for (entity in pendingMembers) {
          val space = dao.getSpaceByIdOnce(entity.spaceId)?.toDomain()
          if (space != null && space.isLocalOnly) continue
          val domain = entity.toDomain()
          if (remote.pushMember(domain).isSuccess) {
            dao.upsertMember(SpaceMemberEntity.fromDomain(domain.copy(syncState = SyncState.SYNCED)))
            syncedItems++
          }
        }

        // 5. Pull accessible spaces & merge using SyncConflictResolver
        _syncStatus.value = _syncStatus.value.copy(progress = 0.74f, currentLabel = "PULL_SPACES")
        val remoteSpaces = remote.pullAccessibleSpaces(uid).getOrDefault(emptyList())
        for (remoteSpace in remoteSpaces) {
          val localSpace = dao.getSpaceByIdOnce(remoteSpace.id)?.toDomain()
          val resolution = SyncConflictResolver.resolveSpace(localSpace, remoteSpace)
          dao.upsertSpace(CommunitySpaceEntity.fromDomain(resolution.winner))
          syncedItems++
        }

        // 6. Pull posts, messages & members for active subscribed cloud spaces
        _syncStatus.value = _syncStatus.value.copy(progress = 0.9f, currentLabel = "PULL_CONTENT")
        val activeCloudSpaces =
          dao.getAllActiveSpacesOnce()
            .map { it.toDomain() }
            .filter { !it.isLocalOnly && it.isSubscribedOrJoined }
        for (space in activeCloudSpaces.take(25)) {
          val rPosts = remote.pullPostsForSpace(space.id).getOrDefault(emptyList())
          for (rp in rPosts) {
            val lp = dao.getPostByIdOnce(rp.id)?.toDomain()
            val res = SyncConflictResolver.resolvePost(lp, rp)
            dao.upsertPost(ChannelPostEntity.fromDomain(res.winner))
          }
          val rMessages = remote.pullMessagesForSpace(space.id).getOrDefault(emptyList())
          for (rm in rMessages) {
            val lm = dao.getMessageByIdOnce(rm.id)?.toDomain()
            val res = SyncConflictResolver.resolveMessage(lm, rm)
            dao.upsertMessage(GroupChatMessageEntity.fromDomain(res.winner))
          }
          val rMembers = remote.pullMembersForSpace(space.id).getOrDefault(emptyList())
          for (rmem in rMembers) {
            val lmem = dao.getMemberOnce(space.id, rmem.userId)?.toDomain()
            val res = SyncConflictResolver.resolveMember(lmem, rmem)
            dao.upsertMember(SpaceMemberEntity.fromDomain(res.winner))
          }
        }

        val now = System.currentTimeMillis()
        prefsRepository.setLastSuccessfulSyncMillis(now)
        _syncStatus.value =
          _syncStatus.value.copy(
            isSyncing = false,
            progress = 1f,
            currentLabel = "DONE",
            lastSyncMillis = now,
            lastError = null,
          )
        syncedItems
      }.onFailure { err ->
        _syncStatus.value =
          _syncStatus.value.copy(
            isSyncing = false,
            progress = 0f,
            currentLabel = "",
            lastError = err.localizedMessage ?: "SYNC_FAILED",
          )
      }
    }
  }

  private fun checkNetworkConnected(): Boolean =
    runCatching {
      val cm =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
      val network = cm.activeNetwork ?: return false
      val caps = cm.getNetworkCapabilities(network) ?: return false
      caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(true)
}
