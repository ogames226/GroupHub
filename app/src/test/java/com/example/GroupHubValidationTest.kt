package com.example

import com.example.data.remote.FirebaseGroupRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupHubValidationTest {

  @Test
  fun `default admin categories contain all 21 required categories with ar en fr names`() {
    val defaults = FirebaseGroupRepository.DEFAULT_ADMIN_CATEGORIES
    assertEquals(21, defaults.size)
    val expectedNamesEn =
      setOf(
        "Games",
        "Apps",
        "Movies",
        "Series",
        "Anime",
        "Tech",
        "Programming",
        "Education",
        "Jobs",
        "Sports",
        "News",
        "Business",
        "Shopping",
        "Cars",
        "Travel",
        "Cooking",
        "Health",
        "Design",
        "Religion",
        "General",
        "Entertainment",
      )
    assertEquals(expectedNamesEn, defaults.map { it.nameEn }.toSet())
    assertTrue(defaults.all { it.nameAr.isNotBlank() && it.nameFr.isNotBlank() && it.iconKey.isNotBlank() })
  }

  @Test
  fun `invite url validation accepts whatsapp groups whatsapp channels and telegram links only`() {
    assertTrue(FirebaseGroupRepository.isValidInviteUrl("https://chat.whatsapp.com/Abc123Xyz"))
    assertTrue(FirebaseGroupRepository.isValidInviteUrl("https://whatsapp.com/channel/0029VaAbCdEf"))
    assertTrue(FirebaseGroupRepository.isValidInviteUrl("https://t.me/InfinityAppsHub"))
    assertTrue(FirebaseGroupRepository.isValidInviteUrl("t.me/GamingZone"))
    assertFalse(FirebaseGroupRepository.isValidInviteUrl("https://example.com/group"))
    assertFalse(FirebaseGroupRepository.isValidInviteUrl("https://whatsapp.com/about"))
    assertFalse(FirebaseGroupRepository.isValidInviteUrl(""))
  }

  @Test
  fun `invite url normalization forces https and trims trailing slashes`() {
    assertEquals(
      "https://chat.whatsapp.com/Abc123",
      FirebaseGroupRepository.normalizeInviteUrl("  http://chat.whatsapp.com/Abc123/ "),
    )
    assertEquals(
      "https://t.me/GroupHub",
      FirebaseGroupRepository.normalizeInviteUrl("t.me/GroupHub/"),
    )
  }
}
