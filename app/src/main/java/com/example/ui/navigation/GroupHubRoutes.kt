package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable object HomeRoute

@Serializable object CategoriesRoute

@Serializable object FavoritesRoute

@Serializable object NotificationsRoute

@Serializable object SettingsRoute

@Serializable object PublishGroupRoute

@Serializable data class GroupDetailsRoute(val groupId: String)

@Serializable object AdminLoginRoute

@Serializable object AdminPanelRoute
