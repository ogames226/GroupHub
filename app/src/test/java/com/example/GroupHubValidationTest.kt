package com.example

import com.example.ai.GroupHubAiEngine
import com.example.data.remote.FirebaseGroupRepository
import com.example.i18n.AppLanguage
import com.example.model.ContributorLevel
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.ui.components.ALL_CURATED_ICON_KEYS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupHubValidationTest {

  @Test
  fun `default admin categories contain 26 rich categories with ar en fr names`() {
    val defaults = FirebaseGroupRepository.DEFAULT_ADMIN_CATEGORIES
    assertEquals(26, defaults.size)
    assertTrue(defaults.all { it.id.isNotBlank() && it.nameAr.isNotBlank() && it.nameEn.isNotBlank() && it.nameFr.isNotBlank() && it.iconKey.isNotBlank() })
    val ids = defaults.map { it.id }.toSet()
    assertEquals(26, ids.size)
    assertTrue(ids.containsAll(listOf("tech", "programming", "games", "crypto", "ecommerce", "anime_movies", "startups", "science")))
  }

  @Test
  fun `curated icon keys contain at least 30 unique keys`() {
    assertTrue(ALL_CURATED_ICON_KEYS.size >= 30)
    assertEquals(ALL_CURATED_ICON_KEYS.size, ALL_CURATED_ICON_KEYS.distinct().size)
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

  @Test
  fun `offline ai autofill detects platform category and generates tags`() {
    val engine = GroupHubAiEngine()
    val res =
      engine.heuristicAutoFill(
        name = "Kotlin & Android Devs",
        inviteUrl = "https://chat.whatsapp.com/AbcDef123456",
        categories = FirebaseGroupRepository.DEFAULT_ADMIN_CATEGORIES,
        appLanguage = AppLanguage.ENGLISH,
      )
    assertEquals(GroupPlatform.WHATSAPP, res.platform)
    assertEquals("programming", res.categoryId)
    assertTrue(res.shortDescription.isNotBlank())
    assertTrue(res.fullDescription.isNotBlank())
    assertTrue(res.tags.isNotEmpty())
  }

  @Test
  fun `offline ai safety check flags spam keywords and passes clean groups`() {
    val engine = GroupHubAiEngine()
    val clean =
      engine.heuristicSafetyCheck(
        name = "مجتمع مطوري كوتلن",
        shortDescription = "نقاشات تقنية ومشاريع برمجية مفيدة",
        fullDescription = "قوانين محترمة ومشاركة مصادر تعليمية",
        inviteUrl = "https://t.me/KotlinArabic",
        appLanguage = AppLanguage.ARABIC,
      )
    assertTrue(clean.isLikelySafe)
    assertTrue(clean.safetyScore >= 70)

    val spam =
      engine.heuristicSafetyCheck(
        name = "ربح مضمون 1000$",
        shortDescription = "ثراء سريع وتهكير حسابات",
        fullDescription = "كروت بنكية مجانية",
        inviteUrl = "https://t.me/ScamTest",
        appLanguage = AppLanguage.ARABIC,
      )
    assertFalse(spam.isLikelySafe)
    assertTrue(spam.safetyScore < 70)
    assertTrue(spam.warnings.isNotEmpty())
  }

  @Test
  fun `offline ai discovery ranks matching groups first`() {
    val engine = GroupHubAiEngine()
    val groups =
      listOf(
        GroupItem(
          id = "1",
          name = "Football Fans Club",
          shortDescription = "Latest match highlights",
          fullDescription = "World cup and champions league",
          memberCount = 500,
          joinCount = 20,
          platform = GroupPlatform.TELEGRAM,
          categoryId = "sports",
          inviteUrl = "https://t.me/FootballClub",
        ),
        GroupItem(
          id = "2",
          name = "Android Kotlin Hub",
          shortDescription = "Jetpack Compose & Firebase tips",
          fullDescription = "Learn Kotlin and Android development",
          memberCount = 900,
          joinCount = 40,
          platform = GroupPlatform.WHATSAPP,
          categoryId = "programming",
          inviteUrl = "https://chat.whatsapp.com/KotlinHub",
          tags = listOf("kotlin", "android"),
        ),
      )
    val matches =
      engine.heuristicDiscover(
        query = "kotlin android compose",
        groups = groups,
        categories = FirebaseGroupRepository.DEFAULT_ADMIN_CATEGORIES,
        appLanguage = AppLanguage.ENGLISH,
      )
    assertTrue(matches.isNotEmpty())
    assertEquals("2", matches.first().group.id)
  }

  @Test
  fun `contributor level scales accurately with user activity`() {
    assertEquals(ContributorLevel.BEGINNER, ContributorLevel.fromStats(0, 0, 0).first)
    assertEquals(ContributorLevel.EXPLORER, ContributorLevel.fromStats(1, 0, 0).first)
    assertEquals(ContributorLevel.AMBASSADOR, ContributorLevel.fromStats(2, 2, 0).first)
  }
}
