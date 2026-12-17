package com.example

import com.example.data.sync.SyncConflictResolver
import com.example.model.ChannelPost
import com.example.model.CommunitySpace
import com.example.model.GroupChatMessage
import com.example.model.MediaValidationPolicy
import com.example.model.MemberRole
import com.example.model.MessageType
import com.example.model.NearbyPacket
import com.example.model.PostMediaType
import com.example.model.SpaceKind
import com.example.model.SpaceMember
import com.example.model.SpacePermissions
import com.example.model.SpaceVisibility
import com.example.model.SyncState
import com.example.nearby.NearbyPacketCodec
import com.example.security.CryptoCipherCore
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommunitySystemUnitTest {

  @Test
  fun aesGcmRoundTrip_andTamperDetection() {
    val key = CryptoCipherCore.generateAes256Key()
    val secret = "PRIVATE_INVITE_CODE_XY89"
    val encrypted = CryptoCipherCore.encryptStringBase64(secret, key)
    assertNotEquals(secret, encrypted)
    assertEquals(secret, CryptoCipherCore.decryptStringBase64(encrypted, key))

    // Wrong key must fail decryption
    val wrongKey = CryptoCipherCore.generateAes256Key()
    val failed = runCatching { CryptoCipherCore.decryptStringBase64(encrypted, wrongKey) }.isFailure
    assertTrue(failed)
  }

  @Test
  fun ecdhHandshake_andEncryptedNearbyPacketFraming() {
    val aliceKp = CryptoCipherCore.generateEcdhKeyPair()
    val bobKp = CryptoCipherCore.generateEcdhKeyPair()

    val (aliceKey, alicePin) = CryptoCipherCore.deriveSharedSession(aliceKp, bobKp.public.encoded)
    val (bobKey, bobPin) = CryptoCipherCore.deriveSharedSession(bobKp, aliceKp.public.encoded)

    assertEquals(alicePin, bobPin)
    assertEquals(4, alicePin.length)

    val packet =
      NearbyPacket(
        packetId = "pkt-uuid-1001",
        senderId = "user-alice",
        senderName = "Alice",
        targetSpaceId = "space-local-1",
        targetSpaceName = "Local Field Team",
        targetSpaceKind = SpaceKind.GROUP,
        payloadType = MessageType.TEXT,
        text = "مرحباً عبر الاتصال القريب المشفر",
        timestampMillis = 1700000000000L,
      )

    val baos = ByteArrayOutputStream()
    val out = DataOutputStream(baos)
    NearbyPacketCodec.writeEncryptedPacket(out, packet, aliceKey)

    val input = DataInputStream(ByteArrayInputStream(baos.toByteArray()))
    val (frameType, payload) = NearbyPacketCodec.readFrame(input)
    assertEquals(NearbyPacketCodec.FRAME_ENCRYPTED_PACKET, frameType)

    val decoded = NearbyPacketCodec.decryptPacket(payload, bobKey)
    assertEquals(packet.packetId, decoded.packetId)
    assertEquals(packet.text, decoded.text)
    assertEquals(packet.targetSpaceId, decoded.targetSpaceId)
  }

  @Test
  fun syncConflictResolver_preservesLocalFlags_andResolvesByVersionAndTimestamp() {
    val localSpace =
      CommunitySpace(
        id = "space-uuid-1",
        name = "Offline Updated Name",
        description = "Local edit",
        kind = SpaceKind.CHANNEL,
        visibility = SpaceVisibility.PUBLIC,
        isFavorite = true,
        isMuted = true,
        isSubscribedOrJoined = true,
        version = 2L,
        updatedAtMillis = 2000L,
        syncState = SyncState.PENDING_UPDATE,
      )
    val remoteNewerSpace =
      CommunitySpace(
        id = "space-uuid-1",
        name = "Cloud Newer Name",
        description = "Remote edit",
        kind = SpaceKind.CHANNEL,
        visibility = SpaceVisibility.PUBLIC,
        isFavorite = false,
        isMuted = false,
        isSubscribedOrJoined = false,
        version = 3L,
        updatedAtMillis = 3000L,
        syncState = SyncState.SYNCED,
      )

    val res = SyncConflictResolver.resolveSpace(localSpace, remoteNewerSpace)
    assertEquals("Cloud Newer Name", res.winner.name)
    assertTrue(res.winner.isFavorite)
    assertTrue(res.winner.isMuted)
    assertTrue(res.winner.isSubscribedOrJoined)
    assertEquals(SyncState.SYNCED, res.winner.syncState)
    assertTrue(res.hadConflict)

    // Local newer post wins & bumps version for push
    val localPost =
      ChannelPost(
        id = "post-1",
        spaceId = "space-uuid-1",
        authorId = "u1",
        authorName = "Owner",
        content = "Updated offline post",
        mediaType = PostMediaType.TEXT,
        isSavedOffline = true,
        version = 4L,
        updatedAtMillis = 5000L,
        syncState = SyncState.PENDING_UPDATE,
      )
    val remoteOlderPost =
      ChannelPost(
        id = "post-1",
        spaceId = "space-uuid-1",
        authorId = "u1",
        authorName = "Owner",
        content = "Old cloud post",
        mediaType = PostMediaType.TEXT,
        isSavedOffline = false,
        version = 2L,
        updatedAtMillis = 2500L,
        syncState = SyncState.SYNCED,
      )

    val postRes = SyncConflictResolver.resolvePost(localPost, remoteOlderPost)
    assertEquals("Updated offline post", postRes.winner.content)
    assertTrue(postRes.winner.isSavedOffline)
    assertEquals(SyncState.PENDING_UPDATE, postRes.winner.syncState)
    assertEquals(5L, postRes.winner.version)
  }

  @Test
  fun syncConflictResolver_mergesMessagesAndMembersDeterministically() {
    val msg =
      GroupChatMessage(
        id = "msg-1",
        spaceId = "grp-1",
        senderId = "u1",
        senderName = "Ali",
        text = "Hi",
        attachmentLocalPath = "/data/files/img.webp",
        viaNearby = true,
        version = 1L,
        updatedAtMillis = 1000L,
        syncState = SyncState.SYNCED,
      )
    val remoteMsg = msg.copy(text = "Hi edited", attachmentLocalPath = null, viaNearby = false, version = 2L, updatedAtMillis = 2000L)
    val resolvedMsg = SyncConflictResolver.resolveMessage(msg, remoteMsg)
    assertEquals("Hi edited", resolvedMsg.winner.text)
    assertEquals("/data/files/img.webp", resolvedMsg.winner.attachmentLocalPath)
    assertTrue(resolvedMsg.winner.viaNearby)

    val memberRes =
      SyncConflictResolver.resolveMember(
        null,
        SpaceMember("grp-1_u2", "grp-1", "u2", "Nadia", MemberRole.MODERATOR),
      )
    assertEquals(SyncState.SYNCED, memberRes.winner.syncState)
  }

  @Test
  fun rbacPermissions_enforcesRolesStrictly() {
    assertTrue(SpacePermissions.canManageSpace(MemberRole.OWNER))
    assertTrue(SpacePermissions.canManageSpace(MemberRole.ADMIN))
    assertFalse(SpacePermissions.canManageSpace(MemberRole.MODERATOR))
    assertFalse(SpacePermissions.canManageSpace(MemberRole.MEMBER))

    assertTrue(SpacePermissions.canPostInChannel(MemberRole.MODERATOR))
    assertFalse(SpacePermissions.canPostInChannel(MemberRole.MEMBER))

    assertTrue(SpacePermissions.canPinContent(MemberRole.MODERATOR))
    assertFalse(SpacePermissions.canPinContent(MemberRole.MEMBER))

    assertTrue(SpacePermissions.canDeleteMessage(MemberRole.MEMBER, senderId = "u1", currentUserId = "u1"))
    assertFalse(SpacePermissions.canDeleteMessage(MemberRole.MEMBER, senderId = "u2", currentUserId = "u1"))
    assertTrue(SpacePermissions.canDeleteMessage(MemberRole.MODERATOR, senderId = "u2", currentUserId = "u1"))
  }

  @Test
  fun mediaValidationPolicy_blocksExecutablesAndOversizedFiles() {
    val badApk = MediaValidationPolicy.validateAttachment("payload.apk", "application/vnd.android.package-archive", 1024L)
    assertTrue(badApk is MediaValidationPolicy.ValidationResult.Invalid)

    val badSize = MediaValidationPolicy.validateAttachment("huge.webp", "image/webp", 15L * 1024L * 1024L)
    assertTrue(badSize is MediaValidationPolicy.ValidationResult.Invalid)

    val goodPdf = MediaValidationPolicy.validateAttachment("notes.pdf", "application/pdf", 512L * 1024L)
    assertTrue(goodPdf is MediaValidationPolicy.ValidationResult.Valid)

    val goodImg = MediaValidationPolicy.validateAttachment("cover.webp", "image/webp", 250L * 1024L)
    assertTrue(goodImg is MediaValidationPolicy.ValidationResult.Valid)
  }
}
