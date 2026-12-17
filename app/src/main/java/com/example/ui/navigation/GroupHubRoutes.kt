package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable object HomeRoute

@Serializable object CategoriesRoute

@Serializable object FavoritesRoute

@Serializable object NotificationsRoute

@Serializable object SettingsRoute

@Serializable data class PublishGroupRoute(val initialInviteUrl: String = "", val editGroupId: String? = null)

@Serializable object MyGroupsRoute

@Serializable data class GroupDetailsRoute(val groupId: String)

@Serializable object AdminLoginRoute

@Serializable object AdminPanelRoute

@Serializable object CommunityHubsRoute

@Serializable data class ChannelWorkspaceRoute(val spaceId: String)

@Serializable data class GroupChatWorkspaceRoute(val spaceId: String)

@Serializable object NearbyRadarRoute
