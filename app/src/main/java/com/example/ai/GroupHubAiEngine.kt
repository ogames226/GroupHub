package com.example.ai

import com.example.BuildConfig
import com.example.i18n.AppLanguage
import com.example.model.AiAutofillResult
import com.example.model.AiDiscoveryMatch
import com.example.model.AiSafetyResult
import com.example.model.CategoryItem
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class GroupHubAiEngine {

  private fun activeGeminiModel(): GenerativeModel? {
    val key = runCatching {
      val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
      field.get(null) as? String
    }.getOrNull()?.trim() ?: ""
    if (key.isBlank() || key == "MY_GEMINI_API_KEY") return null
    return GenerativeModel(modelName = "gemini-2.0-flash", apiKey = key)
  }

  suspend fun smartAutoFill(
    name: String,
    inviteUrl: String,
    categories: List<CategoryItem>,
    appLanguage: AppLanguage,
  ): AiAutofillResult =
    withContext(Dispatchers.IO) {
      val cleanName = name.trim()
      val cleanUrl = inviteUrl.trim()
      val heuristic = heuristicAutoFill(cleanName, cleanUrl, categories, appLanguage)
      val model = activeGeminiModel() ?: return@withContext heuristic

      val catSummary = categories.joinToString(", ") { "${it.id}:${it.nameEn}/${it.nameAr}" }
      val prompt =
        """
        You are an assistant for GroupHub (WhatsApp & Telegram directory).
        Given group name "$cleanName" and invite URL "$cleanUrl", return ONLY valid JSON with keys:
        {"platform":"whatsapp|telegram","categoryId":"one of [$catSummary]","iconKey":"matching category id","shortDescription":"concise 1-line summary in ${appLanguage.code}","fullDescription":"engaging description + 3 short community rules in ${appLanguage.code}","tags":["tag1","tag2","tag3","tag4","tag5"],"detectedLanguage":"ar|en|fr"}
        """.trimIndent()

      runCatching {
        val raw = model.generateContent(prompt).text.orEmpty()
        val jsonText = extractJsonObject(raw) ?: return@withContext heuristic
        val obj = JSONObject(jsonText)
        val platform = GroupPlatform.fromId(obj.optString("platform", heuristic.platform.id))
        val catId =
          obj.optString("categoryId", heuristic.categoryId).let { cand ->
            if (categories.any { it.id == cand }) cand else heuristic.categoryId
          }
        val iconKey = obj.optString("iconKey", catId).ifBlank { catId }
        val shortDesc = obj.optString("shortDescription", heuristic.shortDescription).ifBlank { heuristic.shortDescription }
        val fullDesc = obj.optString("fullDescription", heuristic.fullDescription).ifBlank { heuristic.fullDescription }
        val lang = obj.optString("detectedLanguage", heuristic.detectedLanguage).let {
          if (it in listOf("ar", "en", "fr")) it else heuristic.detectedLanguage
        }
        val tagsArray = obj.optJSONArray("tags")
        val tags =
          if (tagsArray != null && tagsArray.length() > 0) {
            (0 until tagsArray.length()).mapNotNull { tagsArray.optString(it).takeIf { t -> t.isNotBlank() } }.take(5)
          } else {
            heuristic.tags
          }
        AiAutofillResult(
          platform = platform,
          categoryId = catId,
          iconKey = iconKey,
          shortDescription = shortDesc.take(220),
          fullDescription = fullDesc.take(1500),
          tags = tags,
          detectedLanguage = lang,
          usedCloudAi = true,
        )
      }.getOrElse { heuristic }
    }

  suspend fun discoverGroups(
    query: String,
    groups: List<GroupItem>,
    categories: List<CategoryItem>,
    appLanguage: AppLanguage,
  ): List<AiDiscoveryMatch> =
    withContext(Dispatchers.Default) {
      val heuristicMatches = heuristicDiscover(query, groups, categories, appLanguage)
      val model = activeGeminiModel() ?: return@withContext heuristicMatches
      if (groups.isEmpty() || query.isBlank()) return@withContext heuristicMatches

      val candidatePool = heuristicMatches.ifEmpty { groups.take(12).map { AiDiscoveryMatch(it, "", 50) } }.take(12)
      val compactList =
        candidatePool.joinToString("\n") { m ->
          "${m.group.id}|${m.group.name}|${m.group.categoryId}|${m.group.shortDescription}|tags:${m.group.tags.joinToString(",")}"
        }
      val prompt =
        """
        User query: "$query". Language: ${appLanguage.code}.
        Rank up to 5 best matching groups from:
        $compactList
        Return ONLY JSON object: {"matches":[{"id":"...","reason":"short 1 sentence in ${appLanguage.code}"}]}
        """.trimIndent()

      runCatching {
        val raw = withContext(Dispatchers.IO) { model.generateContent(prompt).text.orEmpty() }
        val jsonText = extractJsonObject(raw) ?: return@withContext heuristicMatches
        val arr = JSONObject(jsonText).optJSONArray("matches") ?: return@withContext heuristicMatches
        val byId = groups.associateBy { it.id }
        val results = mutableListOf<AiDiscoveryMatch>()
        for (i in 0 until arr.length()) {
          val item = arr.optJSONObject(i) ?: continue
          val group = byId[item.optString("id")] ?: continue
          val reason = item.optString("reason").ifBlank { defaultMatchReason(group, appLanguage) }
          results.add(AiDiscoveryMatch(group = group, reason = reason, matchScore = (98 - i * 6).coerceAtLeast(60)))
        }
        results.ifEmpty { heuristicMatches }
      }.getOrElse { heuristicMatches }
    }

  suspend fun analyzeSafety(
    name: String,
    shortDescription: String,
    fullDescription: String,
    inviteUrl: String,
    appLanguage: AppLanguage,
  ): AiSafetyResult =
    withContext(Dispatchers.Default) {
      val heuristic = heuristicSafetyCheck(name, shortDescription, fullDescription, inviteUrl, appLanguage)
      val model = activeGeminiModel() ?: return@withContext heuristic

      val prompt =
        """
        Evaluate spam/scam safety of this community submission in ${appLanguage.code}:
        Name: $name
        Short: $shortDescription
        Full: $fullDescription
        URL: $inviteUrl
        Return ONLY JSON: {"safetyScore":0-100,"summary":"1 short line","warnings":["..."],"isLikelySafe":true|false}
        """.trimIndent()

      runCatching {
        val raw = withContext(Dispatchers.IO) { model.generateContent(prompt).text.orEmpty() }
        val jsonText = extractJsonObject(raw) ?: return@withContext heuristic
        val obj = JSONObject(jsonText)
        val score = obj.optInt("safetyScore", heuristic.safetyScore).coerceIn(0, 100)
        val summary = obj.optString("summary", heuristic.summary).ifBlank { heuristic.summary }
        val warnArr = obj.optJSONArray("warnings")
        val warnings =
          if (warnArr != null) {
            (0 until warnArr.length()).mapNotNull { warnArr.optString(it).takeIf { w -> w.isNotBlank() } }
          } else {
            heuristic.warnings
          }
        AiSafetyResult(
          safetyScore = score,
          summary = summary,
          warnings = warnings,
          isLikelySafe = obj.optBoolean("isLikelySafe", score >= 70),
          usedCloudAi = true,
        )
      }.getOrElse { heuristic }
    }

  suspend fun summarizeOrTranslate(
    text: String,
    targetLanguage: AppLanguage?, // null means 3-bullet summary in current text language
    uiLanguage: AppLanguage,
  ): String =
    withContext(Dispatchers.Default) {
      val clean = text.trim()
      if (clean.isEmpty()) return@withContext ""
      val fallback = heuristicSummarizeOrTranslate(clean, targetLanguage, uiLanguage)
      val model = activeGeminiModel() ?: return@withContext fallback

      val instruction =
        if (targetLanguage == null) {
          "Summarize the following community description into exactly 3 concise bullet points in the language (${uiLanguage.code}):\n$clean"
        } else {
          "Translate the following community description clearly and naturally into ${targetLanguage.nativeLabel} (${targetLanguage.code}):\n$clean"
        }

      runCatching {
        val out = withContext(Dispatchers.IO) { model.generateContent(instruction).text?.trim().orEmpty() }
        out.ifBlank { fallback }
      }.getOrElse { fallback }
    }

  // ---------------- OFFLINE / ZERO-KEY DETERMINISTIC NLP ENGINE ----------------

  fun heuristicAutoFill(
    name: String,
    inviteUrl: String,
    categories: List<CategoryItem>,
    appLanguage: AppLanguage,
  ): AiAutofillResult {
    val combined = "$name $inviteUrl".lowercase()
    val platform =
      when {
        combined.contains("whatsapp") || combined.contains("wa.me") -> GroupPlatform.WHATSAPP
        combined.contains("t.me") || combined.contains("telegram") -> GroupPlatform.TELEGRAM
        else -> GroupPlatform.TELEGRAM
      }
    val detectedLang = detectLanguage(name, appLanguage)
    val categoryId = matchCategoryId(combined, categories)
    val cat = categories.firstOrNull { it.id == categoryId }
    val catLabel = cat?.localizedName(AppLanguage.fromCode(detectedLang)) ?: categoryId

    val displayName = name.ifBlank { catLabel }
    val shortDesc =
      when (detectedLang) {
        "ar" -> "مجتمع نشط ومتخصص في $catLabel — $displayName لمشاركة الفائدة والروابط"
        "fr" -> "Communauté active dédiée à $catLabel — $displayName pour partager ressources et conseils"
        else -> "Active $catLabel community — $displayName for curated discussions & resources"
      }
    val fullDesc =
      when (detectedLang) {
        "ar" ->
          """
          أهلاً بكم في مجموعة $displayName ضمن فئة $catLabel!
          • الاحترام المتبادل بين جميع الأعضاء والمشرفين.
          • يُمنع نشر الروابط المزعجة أو الإعلانات العشوائية.
          • شارك كل ما هو مفيد وذو صلة بموضوع المجموعة.
          """.trimIndent()
        "fr" ->
          """
          Bienvenue dans $displayName ($catLabel) !
          • Respectez tous les membres et les administrateurs.
          • Aucun spam ni lien promotionnel non autorisé.
          • Partagez du contenu utile en lien avec le thème.
          """.trimIndent()
        else ->
          """
          Welcome to $displayName ($catLabel)!
          • Be respectful to all members and admins.
          • No spam, scams, or unrelated self-promotion.
          • Keep discussions focused and helpful.
          """.trimIndent()
      }
    val tags = suggestTags(combined, categoryId, detectedLang)
    return AiAutofillResult(
      platform = platform,
      categoryId = categoryId,
      iconKey = categoryId,
      shortDescription = shortDesc,
      fullDescription = fullDesc,
      tags = tags,
      detectedLanguage = detectedLang,
      usedCloudAi = false,
    )
  }

  fun heuristicDiscover(
    query: String,
    groups: List<GroupItem>,
    categories: List<CategoryItem>,
    appLanguage: AppLanguage,
  ): List<AiDiscoveryMatch> {
    val qTokens = tokenize(query)
    if (qTokens.isEmpty()) return emptyList()
    val inferredCat = matchCategoryId(query.lowercase(), categories)
    val catLookup = categories.associateBy { it.id }

    return groups
      .mapNotNull { group ->
        var score = 0
        val hayName = group.name.lowercase()
        val hayDesc = "${group.shortDescription} ${group.fullDescription}".lowercase()
        val hayTags = group.tags.joinToString(" ").lowercase()

        for (tok in qTokens) {
          if (hayName.contains(tok)) score += 35
          if (hayTags.contains(tok)) score += 28
          if (hayDesc.contains(tok)) score += 16
        }
        if (group.categoryId == inferredCat) score += 24
        if (group.isVerified) score += 8
        if (group.ratingAverage >= 4.0) score += 6

        if (score <= 0) return@mapNotNull null
        val catName = catLookup[group.categoryId]?.localizedName(appLanguage) ?: group.categoryId
        val reason =
          when (appLanguage) {
            AppLanguage.ARABIC -> "يطابق اهتمامك في $catName (${group.tags.take(2).joinToString(" · ").ifBlank { group.name }})"
            AppLanguage.FRENCH -> "Correspond à votre recherche en $catName (${group.tags.take(2).joinToString(" · ").ifBlank { group.name }})"
            AppLanguage.ENGLISH -> "Matches your interest in $catName (${group.tags.take(2).joinToString(" · ").ifBlank { group.name }})"
          }
        AiDiscoveryMatch(group = group, reason = reason, matchScore = score.coerceAtMost(99))
      }
      .sortedByDescending { it.matchScore }
      .take(6)
  }

  fun heuristicSafetyCheck(
    name: String,
    shortDescription: String,
    fullDescription: String,
    inviteUrl: String,
    appLanguage: AppLanguage,
  ): AiSafetyResult {
    val text = "$name $shortDescription $fullDescription".lowercase()
    var score = 96
    val warnings = mutableListOf<String>()

    val highRiskTerms = listOf(
      "ربح مضمون", "ثراء سريع", "تهكير", "اختراق", "كروت بنكية", "فيزا مسروقة",
      "free money", "guaranteed profit", "hacked account", "carding", "xxx", "18+",
      "argent facile", "piratage", "arnaque"
    )
    for (term in highRiskTerms) {
      if (text.contains(term)) {
        score -= 35
        warnings.add(
          when (appLanguage) {
            AppLanguage.ARABIC -> "تم رصد عبارة عالية الخطورة: $term"
            AppLanguage.FRENCH -> "Terme à haut risque détecté : $term"
            AppLanguage.ENGLISH -> "High-risk term detected: $term"
          }
        )
      }
    }

    val excessCaps = name.count { it.isUpperCase() } > (name.length * 0.75) && name.length > 6
    if (excessCaps) {
      score -= 10
      warnings.add(
        when (appLanguage) {
          AppLanguage.ARABIC -> "استخدام مفرط للأحرف الكبيرة في الاسم"
          AppLanguage.FRENCH -> "Utilisation excessive de majuscules"
          AppLanguage.ENGLISH -> "Excessive uppercase letters in title"
        }
      )
    }

    if (shortDescription.trim().length < 6) {
      score -= 8
    }
    if (!inviteUrl.startsWith("https://", ignoreCase = true) && !inviteUrl.contains("whatsapp") && !inviteUrl.contains("t.me")) {
      score -= 25
    }

    val clamped = score.coerceIn(10, 100)
    val safe = clamped >= 70
    val summary =
      when (appLanguage) {
        AppLanguage.ARABIC ->
          if (safe) "تم التحقق: محتوى واضح ورابط دعوة رسمي بدرجة أمان $clamped%"
          else "يتطلب مراجعة: مؤشرات سبام أو كلمات غير آمنة ($clamped%)"
        AppLanguage.FRENCH ->
          if (safe) "Vérifié : contenu clair et lien officiel (score $clamped%)"
          else "À vérifier : signaux potentiels de spam ($clamped%)"
        AppLanguage.ENGLISH ->
          if (safe) "Verified: clean description & official invite pattern ($clamped%)"
          else "Needs review: potential spam or risky keywords ($clamped%)"
      }
    return AiSafetyResult(
      safetyScore = clamped,
      summary = summary,
      warnings = warnings,
      isLikelySafe = safe,
      usedCloudAi = false,
    )
  }

  private fun heuristicSummarizeOrTranslate(
    text: String,
    targetLanguage: AppLanguage?,
    uiLanguage: AppLanguage,
  ): String {
    val lines = text.split(Regex("[.\\n!؟?!•]+")).map { it.trim() }.filter { it.length >= 4 }
    if (targetLanguage == null) {
      val bullets = lines.take(3).ifEmpty { listOf(text.take(120)) }
      return bullets.joinToString("\n") { "• $it" }
    }
    val prefix =
      when (targetLanguage) {
        AppLanguage.ARABIC -> "ملخص سريع (${lines.size} نقاط):"
        AppLanguage.FRENCH -> "Résumé rapide (${lines.size} points) :"
        AppLanguage.ENGLISH -> "Quick summary (${lines.size} points):"
      }
    val mapped =
      lines.take(3).map { sentence ->
        translateKeywordsOffline(sentence, targetLanguage)
      }
    return "$prefix\n" + mapped.joinToString("\n") { "• $it" }
  }

  private fun translateKeywordsOffline(sentence: String, target: AppLanguage): String {
    var out = sentence
    val replacements: List<Triple<String, String, String>> =
      listOf(
        Triple("مجموعة", "Group", "Groupe"),
        Triple("تطبيقات", "Apps", "Applications"),
        Triple("ألعاب", "Games", "Jeux"),
        Triple("برمجة", "Programming", "Programmation"),
        Triple("تقنية", "Tech", "Technologie"),
        Triple("وظائف", "Jobs", "Emplois"),
        Triple("تعليم", "Education", "Éducation"),
        Triple("قوانين", "Rules", "Règles"),
        Triple("ممنوع", "Prohibited", "Interdit"),
        Triple("تحديثات", "Updates", "Mises à jour"),
      )
    for ((ar, en, fr) in replacements) {
      when (target) {
        AppLanguage.ENGLISH -> out = out.replace(ar, en)
        AppLanguage.FRENCH -> out = out.replace(ar, fr)
        AppLanguage.ARABIC -> {
          out = out.replace(en, ar, ignoreCase = true).replace(fr, ar, ignoreCase = true)
        }
      }
    }
    return out
  }

  private fun detectLanguage(text: String, fallback: AppLanguage): String {
    if (text.any { it in '\u0600'..'\u06FF' }) return "ar"
    val lower = text.lowercase()
    if (lower.contains("groupe") || lower.contains("bonjour") || lower.contains("français") || lower.contains("avec")) {
      return "fr"
    }
    if (text.any { it in 'a'..'z' || it in 'A'..'Z' }) return "en"
    return fallback.code
  }

  private fun matchCategoryId(lowerText: String, categories: List<CategoryItem>): String {
    val rules: List<Pair<String, List<String>>> =
      listOf(
        "programming" to listOf("برمجة", "كود", "flutter", "kotlin", "python", "java", "web", "dev", "github", "coding", "programmation", "api"),
        "tech" to listOf("تقنية", "ذكاء اصطناعي", "ai", "gpt", "gemini", "tech", "android", "iphone", "هواتف", "تكنولوجيا", "informatique"),
        "games" to listOf("ألعاب", "قيمنق", "ببجي", "pubg", "fifa", "gaming", "esports", "minecraft", "jeux", "ps5", "xbox"),
        "education" to listOf("تعليم", "دورات", "كورس", "جامعة", "دراسة", "منح", "course", "study", "education", "cours", "étudiant"),
        "jobs" to listOf("وظائف", "عمل حر", "فريلانس", "توظيف", "شغل", "job", "freelance", "remote", "hiring", "emploi"),
        "crypto" to listOf("تداول", "عملات رقمية", "بيتكوين", "فوركس", "أسهم", "crypto", "bitcoin", "trading", "forex", "finance"),
        "ecommerce" to listOf("تجارة", "دروبشيبينغ", "متاجر", "تسوق", "shopify", "ecommerce", "dropshipping", "amazon"),
        "news" to listOf("أخبار", "عاجل", "صحافة", "news", "breaking", "actualités"),
        "sports" to listOf("رياضة", "كرة قدم", "مباريات", "دوري", "football", "sport", "soccer", "fitness"),
        "anime_movies" to listOf("أنمي", "أفلام", "مسلسلات", "مانجا", "سينما", "anime", "manga", "movies", "series", "film"),
        "design" to listOf("تصميم", "فوتوشوب", "جرافيك", "تصوير", "مونتاج", "design", "ui", "ux", "photo", "art"),
        "books" to listOf("كتب", "روايات", "قراءة", "مكتبة", "pdf", "books", "novels", "livres", "lecture"),
        "health" to listOf("صحة", "طب", "لياقة", "تغذية", "رجيم", "health", "medical", "nutrition", "santé"),
        "cooking" to listOf("طبخ", "وصفات", "مطبخ", "حلويات", "أكل", "cooking", "recipe", "food", "cuisine"),
        "travel" to listOf("سفر", "سياحة", "طيران", "رحلات", "تأشيرة", "travel", "tourism", "voyage"),
        "cars" to listOf("سيارات", "محركات", "مركبات", "تعديل", "cars", "auto", "motor", "voiture"),
        "realestate" to listOf("عقارات", "شقق", "أراضي", "إيجار", "real estate", "property", "immobilier"),
        "religion" to listOf("قرآن", "إسلام", "أذكار", "دين", "حديث", "islam", "quran", "cora"),
        "stickers" to listOf("ملصقات", "ستيكرز", "ميمز", "نكت", "stickers", "memes", "funny"),
        "marketing" to listOf("تسويق", "إعلانات", "سوشيال", "seo", "marketing", "ads", "social media"),
        "languages" to listOf("لغات", "إنجليزي", "فرنسي", "ألماني", "english", "french", "language", "langues"),
        "startups" to listOf("ريادة", "مشاريع", "أعمال", "شركات", "startup", "business", "entrepreneur"),
        "science" to listOf("علوم", "فضاء", "فلك", "فيزياء", "كيمياء", "science", "space", "astronomy"),
        "apps" to listOf("تطبيقات", "برامج", "أندرويد", "apk", "mod", "apps", "tools", "software"),
        "entertainment" to listOf("ترفيه", "موسيقى", "بودكاست", "تسلية", "music", "entertainment", "podcast"),
      )

    for ((catId, keywords) in rules) {
      if (keywords.any { lowerText.contains(it) }) {
        if (categories.isEmpty() || categories.any { it.id == catId }) return catId
      }
    }
    return categories.firstOrNull { it.id == "general" }?.id ?: categories.firstOrNull()?.id ?: "general"
  }

  private fun suggestTags(lowerText: String, categoryId: String, lang: String): List<String> {
    val base =
      when (categoryId) {
        "tech" -> listOf("AI", "Tech", "تقنية", "أخبار", "أدوات")
        "programming" -> listOf("Coding", "Kotlin", "Dev", "برمجة", "تطوير")
        "games" -> listOf("Gaming", "Esports", "ألعاب", "بطولات", "فريق")
        "jobs" -> listOf("Jobs", "Freelance", "وظائف", "عمل حر", "توظيف")
        "crypto" -> listOf("Trading", "Crypto", "تداول", "عملات", "تحليل")
        "anime_movies" -> listOf("Anime", "Movies", "أنمي", "أفلام", "توصيات")
        "education" -> listOf("Courses", "Study", "تعليم", "دورات", "منح")
        else ->
          when (lang) {
            "ar" -> listOf("مجتمع", "نقاش", "فائدة", "روابط", categoryId)
            "fr" -> listOf("communauté", "partage", "conseils", "actifs", categoryId)
            else -> listOf("community", "active", "resources", "helpful", categoryId)
          }
      }
    val extra = lowerText.split(Regex("\\s+")).filter { it.length in 3..14 && !it.startsWith("http") }.take(2)
    return (extra + base).distinct().take(5)
  }

  private fun defaultMatchReason(group: GroupItem, appLanguage: AppLanguage): String =
    when (appLanguage) {
      AppLanguage.ARABIC -> "ترشيح مناسب لطلبك (${group.name})"
      AppLanguage.FRENCH -> "Recommandation pertinente (${group.name})"
      AppLanguage.ENGLISH -> "Relevant match for your request (${group.name})"
    }

  private fun tokenize(text: String): List<String> =
    text.lowercase().split(Regex("[\\s,،.;:!?/\\\\]+")).filter { it.length >= 2 }

  private fun extractJsonObject(raw: String): String? {
    val start = raw.indexOf('{')
    val end = raw.lastIndexOf('}')
    return if (start >= 0 && end > start) raw.substring(start, end + 1) else null
  }
}
