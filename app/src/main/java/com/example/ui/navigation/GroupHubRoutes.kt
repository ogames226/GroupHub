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
