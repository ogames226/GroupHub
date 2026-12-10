package com.example

import com.example.data.local.SeedData
import com.example.model.GroupCategory
import com.example.ui.GroupHubViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupHubValidationTest {

  @Test
  fun `seed data contains at least 24 groups covering all 8 categories and both platforms`() {
    val groups = SeedData.initialGroups
    assertTrue(groups.size >= 24)
    val categoriesCovered = groups.map { it.categoryId }.toSet()
    assertEquals(GroupCategory.entries.map { it.id }.toSet(), categoriesCovered)
    val platformsCovered = groups.map { it.platformId }.toSet()
    assertEquals(setOf("whatsapp", "telegram"), platformsCovered)
  }

  @Test
  fun `invite url validation accepts whatsapp and telegram links only`() {
    assertTrue(GroupHubViewModel.isValidInviteUrl("https://chat.whatsapp.com/Abc123Xyz"))
    assertTrue(GroupHubViewModel.isValidInviteUrl("https://t.me/InfinityAppsHub"))
    assertTrue(GroupHubViewModel.isValidInviteUrl("t.me/GamingZone"))
    assertFalse(GroupHubViewModel.isValidInviteUrl("https://example.com/group"))
    assertFalse(GroupHubViewModel.isValidInviteUrl(""))
  }
}
