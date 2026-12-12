package com.example.ai

import com.example.BuildConfig
import com.example.i18n.AppLanguage
import com.example.model.AiAutofillResult
import com.example.model.AiDiscoveryMatch
import com.example.model.AiSafetyResult
import com.example.model.AiSmartSearchResult
import com.example.model.AiToneOption
import com.example.model.CategoryItem
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.PlatformFilter
import com.example.model.PostType
import com.example.model.PostTypeFilter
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
    preferredType: PostType? = null,
  ): AiAutofillResult =
    withContext(Dispatchers.IO) {
      val cleanName = name.trim()
      val cleanUrl = inviteUrl.trim()
      val heuristic = heuristicAutoFill(cleanName, cleanUrl, categories, appLanguage, preferredType)
      val model = activeGeminiModel() ?: return@withContext heuristic

      val catSummary = categories.joinToString(", ") { "${it.id}:${it.nameEn}/${it.nameAr}" }
      val prompt =
        """
        You are an assistant for GroupHub (WhatsApp & Telegram groups & channels directory).
        Given title "$cleanName" and invite URL "$cleanUrl", return ONLY valid JSON with keys:
        {"type":"group|channel","platform":"whatsapp|telegram","categoryId":"one of [$catSummary]","iconKey":"matching category id","shortDescription":"concise 1-line summary in ${appLanguage.code}","fullDescription":"engaging description + 3 short community rules or highlights in ${appLanguage.code}","tags":["tag1","tag2","tag3"],"detectedLanguage":"ar|en|fr"}
        """.trimIndent()

      runCatching {
        val raw = model.generateContent(prompt).text.orEmpty()
        val jsonText = extractJsonObject(raw) ?: return@withContext heuristic
        val obj = JSONObject(jsonText)
        val type = preferredType ?: PostType.fromId(obj.optString("type", heuristic.type.id))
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
            (0 until tagsArray.length()).mapNotNull { tagsArray.optString(it).takeIf { t -> t.isNotBlank() } }.take(3)
          } else {
            heuristic.tags.take(3)
          }
        AiAutofillResult(
          type = type,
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

  suspend fun generateThreeTones(
    name: String,
    postType: PostType,
    categoryLabel: String,
    languageCode: String,
  ): List<AiToneOption> =
    withContext(Dispatchers.IO) {
      val fallback = heuristicThreeTones(name, postType, categoryLabel, languageCode)
      val model = activeGeminiModel() ?: return@withContext fallback

      val langLabel = when (languageCode) {
        "ar" -> "Arabic"
        "fr" -> "French"
        else -> "English"
      }
      val prompt =
        """
        Write 3 distinct descriptions in $langLabel for a ${postType.id} named "$name" in category "$categoryLabel".
        Return ONLY valid JSON:
        {"tones":[
          {"toneId":"formal","shortDescription":"1 sentence","fullDescription":"2-3 lines professional"},
          {"toneId":"friendly","shortDescription":"1 sentence","fullDescription":"2-3 lines warm welcoming"},
          {"toneId":"engaging","shortDescription":"1 sentence","fullDescription":"2-3 lines exciting catchy"}
        ]}
        """.trimIndent()

      runCatching {
        val raw = model.generateContent(prompt).text.orEmpty()
        val jsonText = extractJsonObject(raw) ?: return@withContext fallback
        val arr = JSONObject(jsonText).optJSONArray("tones") ?: return@withContext fallback
        val parsed =
          (0 until arr.length()).mapNotNull { idx ->
            val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
            val shortD = obj.optString("shortDescription").trim()
            val fullD = obj.optString("fullDescription").trim()
            if (shortD.isBlank() || fullD.isBlank()) return@mapNotNull null
            AiToneOption(
              toneId = obj.optString("toneId", listOf("formal", "friendly", "engaging").getOrElse(idx) { "friendly" }),
              shortDescription = shortD.take(220),
              fullDescription = fullD.take(1500),
              usedCloudAi = true,
            )
          }
        parsed.ifEmpty { fallback }
      }.getOrElse { fallback }
    }

  suspend fun rewriteText(
    shortDesc: String,
    fullDesc: String,
    targetLanguage: String,
  ): Pair<String, String> =
    withContext(Dispatchers.IO) {
      val fallback = heuristicRewrite(shortDesc, fullDesc, targetLanguage)
      val model = activeGeminiModel() ?: return@withContext fallback

      val prompt =
        """
        Improve clarity, grammar, and appeal of this community description in language "$targetLanguage".
        Keep meaning accurate and return ONLY JSON:
        {"shortDescription":"improved 1-line summary","fullDescription":"improved clear detailed text"}
        Short: $shortDesc
        Full: $fullDesc
        """.trimIndent()

      runCatching {
        val raw = model.generateContent(prompt).text.orEmpty()
        val jsonText = extractJsonObject(raw) ?: return@withContext fallback
        val obj = JSONObject(jsonText)
        val s = obj.optString("shortDescription").trim().take(220).ifBlank { fallback.first }
        val f = obj.optString("fullDescription").trim().take(1500).ifBlank { fallback.second }
        s to f
      }.getOrElse { fallback }
    }

  suspend fun suggestCategoryAndTags(
    name: String,
    shortDesc: String,
    fullDesc: String,
    categories: List<CategoryItem>,
    appLanguage: AppLanguage,
  ): Triple<String, List<String>, String> =
    withContext(Dispatchers.IO) {
      val combined = "$name $shortDesc $fullDesc".lowercase()
      val fallbackCat = matchCategoryId(combined, categories)
      val fallbackLang = detectLanguage("$name $shortDesc", appLanguage)
      val fallbackTags = suggestTags(combined, fallbackCat, fallbackLang).take(3)
      val model = activeGeminiModel() ?: return@withContext Triple(fallbackCat, fallbackTags, fallbackLang)

      val catSummary = categories.joinToString(", ") { "${it.id}:${it.nameEn}/${it.nameAr}" }
      val prompt =
        """
        Choose the single best categoryId from [$catSummary], up to 3 concise tags, and detect language (ar|en|fr) for:
        Name: $name
        Desc: $shortDesc $fullDesc
        Return ONLY JSON: {"categoryId":"...","tags":["t1","t2","t3"],"language":"ar|en|fr"}
        """.trimIndent()

      runCatching {
        val raw = model.generateContent(prompt).text.orEmpty()
        val jsonText = extractJsonObject(raw) ?: return@withContext Triple(fallbackCat, fallbackTags, fallbackLang)
        val obj = JSONObject(jsonText)
        val catId =
          obj.optString("categoryId", fallbackCat).let { cand ->
            if (categories.any { it.id == cand }) cand else fallbackCat
          }
        val lang = obj.optString("language", fallbackLang).let {
          if (it in listOf("ar", "en", "fr")) it else fallbackLang
        }
        val arr = obj.optJSONArray("tags")
        val tags =
          if (arr != null && arr.length() > 0) {
            (0 until arr.length()).mapNotNull { arr.optString(it).trim().takeIf { t -> t.isNotBlank() } }.take(3)
          } else {
            fallbackTags
          }
        Triple(catId, tags, lang)
      }.getOrElse { Triple(fallbackCat, fallbackTags, fallbackLang) }
    }

  fun detectTextLanguage(text: String, fallback: AppLanguage): String =
    detectLanguage(text, fallback)

  suspend fun parseSmartSearch(
    naturalQuery: String,
    categories: List<CategoryItem>,
    appLanguage: AppLanguage,
  ): AiSmartSearchResult =
    withContext(Dispatchers.IO) {
      val fallback = heuristicSmartSearch(naturalQuery, categories, appLanguage)
      val model = activeGeminiModel() ?: return@withContext fallback

      val catIds = categories.joinToString(", ") { "${it.id}(${it.nameEn}/${it.nameAr})" }
      val prompt =
        """
        Convert this natural-language directory search query into structured filters.
        Query: "$naturalQuery"
        Categories: [$catIds]
        Return ONLY valid JSON:
        {"cleanQuery":"keywords or empty string","type":"all|group|channel","platform":"all|whatsapp|telegram","categoryId":"matching id or empty","language":"ALL|ar|en|fr","summary":"short 1-line summary in ${appLanguage.code}"}
        """.trimIndent()

      runCatching {
        val raw = model.generateContent(prompt).text.orEmpty()
        val jsonText = extractJsonObject(raw) ?: return@withContext fallback
        val obj = JSONObject(jsonText)
        val typeFilter =
          when (obj.optString("type").lowercase()) {
            "group" -> PostTypeFilter.GROUPS
            "channel" -> PostTypeFilter.CHANNELS
            else -> PostTypeFilter.ALL
          }
        val platformFilter =
          when (obj.optString("platform").lowercase()) {
            "whatsapp" -> PlatformFilter.WHATSAPP
            "telegram" -> PlatformFilter.TELEGRAM
            else -> PlatformFilter.ALL
          }
        val catId =
          obj.optString("categoryId").takeIf { cand -> categories.any { it.id == cand } }
        val lang = obj.optString("language", "ALL").let {
          if (it in listOf("ALL", "ar", "en", "fr")) it else "ALL"
        }
        AiSmartSearchResult(
          cleanQuery = obj.optString("cleanQuery", fallback.cleanQuery).trim(),
          typeFilter = typeFilter,
          platformFilter = platformFilter,
          categoryId = catId,
          languageFilter = lang,
          summary = obj.optString("summary", fallback.summary).ifBlank { fallback.summary },
          usedCloudAi = true,
        )
      }.getOrElse { fallback }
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
          "${m.group.id}|${m.group.type.id}|${m.group.name}|${m.group.categoryId}|${m.group.shortDescription}|tags:${m.group.tags.joinToString(",")}"
        }
      val prompt =
        """
        User query: "$query". Language: ${appLanguage.code}.
        Rank up to 5 best matching groups/channels from:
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
        Evaluate spam/scam/adult-content safety of this community submission in ${appLanguage.code}:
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
    targetLanguage: AppLanguage?,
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
    preferredType: PostType? = null,
  ): AiAutofillResult {
    val combined = "$name $inviteUrl".lowercase()
    val platform =
      when {
        combined.contains("whatsapp") || combined.contains("wa.me") -> GroupPlatform.WHATSAPP
        combined.contains("t.me") || combined.contains("telegram") -> GroupPlatform.TELEGRAM
        else -> GroupPlatform.TELEGRAM
      }
    val type =
      preferredType ?: when {
        combined.contains("whatsapp.com/channel/") ||
          combined.contains("قناة") ||
          combined.contains("channel") ||
          combined.contains("chaîne") -> PostType.CHANNEL
        else -> PostType.GROUP
      }
    val detectedLang = detectLanguage(name, appLanguage)
    val categoryId = matchCategoryId(combined, categories)
    val cat = categories.firstOrNull { it.id == categoryId }
    val catLabel = cat?.localizedName(AppLanguage.fromCode(detectedLang)) ?: categoryId

    val displayName = name.ifBlank { catLabel }
    val shortDesc =
      when (detectedLang) {
        "ar" ->
          if (type == PostType.CHANNEL) "قناة متخصصة في $catLabel — $displayName لمتابعة أحدث المنشورات"
          else "مجتمع نشط ومتخصص في $catLabel — $displayName لمشاركة الفائدة والروابط"
        "fr" ->
          if (type == PostType.CHANNEL) "Chaîne dédiée à $catLabel — $displayName pour suivre les actualités"
          else "Communauté active dédiée à $catLabel — $displayName pour partager ressources et conseils"
        else ->
          if (type == PostType.CHANNEL) "Curated $catLabel channel — $displayName for daily updates & highlights"
          else "Active $catLabel community — $displayName for curated discussions & resources"
      }
    val fullDesc =
      when (detectedLang) {
        "ar" ->
          if (type == PostType.CHANNEL) {
            """
            مرحباً بكم في قناة $displayName ضمن تصنيف $catLabel!
            • منشورات يومية مختارة ومحدثة باستمرار.
            • محتوى منظم وموثوق خالٍ من الإزعاج.
            • تابع القناة وشاركها مع المهتمين بالمجال.
            """.trimIndent()
          } else {
            """
            أهلاً بكم في مجموعة $displayName ضمن تصنيف $catLabel!
            • الاحترام المتبادل بين جميع الأعضاء والمشرفين.
            • يُمنع نشر الروابط المزعجة أو الإعلانات العشوائية.
            • شارك كل ما هو مفيد وذو صلة بموضوع المجموعة.
            """.trimIndent()
          }
        "fr" ->
          """
          Bienvenue sur $displayName ($catLabel) !
          • Contenu vérifié et publié régulièrement.
          • Aucun spam ni lien promotionnel non autorisé.
          • Respect et entraide au sein de la communauté.
          """.trimIndent()
        else ->
          """
          Welcome to $displayName ($catLabel)!
          • Focused, up-to-date content & helpful resources.
          • No spam, scams, or unrelated self-promotion.
          • Respectful participation for everyone.
          """.trimIndent()
      }
    val tags = suggestTags(combined, categoryId, detectedLang).take(3)
    return AiAutofillResult(
      type = type,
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

  private fun heuristicThreeTones(
    name: String,
    postType: PostType,
    categoryLabel: String,
    languageCode: String,
  ): List<AiToneOption> {
    val label = name.ifBlank { categoryLabel }
    return when (languageCode) {
      "ar" ->
        listOf(
          AiToneOption(
            toneId = "formal",
            shortDescription = if (postType == PostType.CHANNEL) "قناة رسمية متخصصة في $categoryLabel — $label" else "مجموعة احترافية متخصصة في $categoryLabel — $label",
            fullDescription = "منصة منظمة في مجال $categoryLabel تهدف إلى تقديم محتوى موثوق ومفيد ضمن بيئة احترافية واضحة القوانين.",
          ),
          AiToneOption(
            toneId = "friendly",
            shortDescription = "أهلاً بك في $label — مساحة دافئة لمحبي $categoryLabel!",
            fullDescription = "انضم إلينا في $label للتعرف على أصدقاء جدد وتبادل الخبرات والملفات في $categoryLabel بأسلوب ودي ومتعاون.",
          ),
          AiToneOption(
            toneId = "engaging",
            shortDescription = "لا تفوّت جديد $categoryLabel في $label — تحديثات ومناقشات يومية!",
            fullDescription = "محتوى متجدد وأفكار ملهمة يومياً في $categoryLabel. كن جزءاً من مجتمع $label النشط واكتشف الأفضل أولاً بأول!",
          ),
        )
      "fr" ->
        listOf(
          AiToneOption(
            toneId = "formal",
            shortDescription = "Espace dédié à $categoryLabel — $label (contenu structuré)",
            fullDescription = "Rejoignez $label pour accéder à des ressources fiables et organisées autour de $categoryLabel.",
          ),
          AiToneOption(
            toneId = "friendly",
            shortDescription = "Bienvenue sur $label — entraide et partage en $categoryLabel !",
            fullDescription = "Une communauté conviviale où chacun partage astuces, questions et découvertes sur $categoryLabel.",
          ),
          AiToneOption(
            toneId = "engaging",
            shortDescription = "Le meilleur de $categoryLabel chaque jour sur $label !",
            fullDescription = "Ne manquez aucune nouveauté ! Rejoignez $label pour des contenus exclusifs et des échanges dynamiques.",
          ),
        )
      else ->
        listOf(
          AiToneOption(
            toneId = "formal",
            shortDescription = "Structured $categoryLabel ${postType.id} — $label",
            fullDescription = "$label provides curated, reliable updates and well-moderated resources focused on $categoryLabel.",
          ),
          AiToneOption(
            toneId = "friendly",
            shortDescription = "Welcome to $label — a friendly hub for $categoryLabel!",
            fullDescription = "Connect with helpful people who love $categoryLabel. Ask questions, share ideas, and learn together.",
          ),
          AiToneOption(
            toneId = "engaging",
            shortDescription = "Don't miss daily $categoryLabel gems in $label!",
            fullDescription = "Fresh picks, active discussions, and top resources every single day. Tap in and explore $label now!",
          ),
        )
    }
  }

  private fun heuristicRewrite(
    shortDesc: String,
    fullDesc: String,
    targetLanguage: String,
  ): Pair<String, String> {
    val cleanShort =
      shortDesc.trim().replace(Regex("\\s+"), " ").let {
        if (it.isBlank()) {
          when (targetLanguage) {
            "ar" -> "مجتمع نشط ومنظم لمشاركة المحتوى المفيد."
            "fr" -> "Communauté active pour partager du contenu utile."
            else -> "Active and curated community for helpful sharing."
          }
        } else {
          it.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase() else ch.toString() }
        }
      }
    val cleanFull =
      fullDesc.trim().replace(Regex("[ \\t]+"), " ").replace(Regex("\\n{3,}"), "\n\n").ifBlank {
        cleanShort
      }
    return cleanShort.take(220) to cleanFull.take(1500)
  }

  private fun heuristicSmartSearch(
    query: String,
    categories: List<CategoryItem>,
    appLanguage: AppLanguage,
  ): AiSmartSearchResult {
    val q = query.lowercase()
    val typeFilter =
      when {
        q.contains("channel") || q.contains("قنوات") || q.contains("قناة") || q.contains("chaîne") -> PostTypeFilter.CHANNELS
        q.contains("group") || q.contains("قروبات") || q.contains("مجموعات") || q.contains("مجموعة") || q.contains("groupe") -> PostTypeFilter.GROUPS
        else -> PostTypeFilter.ALL
      }
    val platformFilter =
      when {
        q.contains("whatsapp") || q.contains("واتس") -> PlatformFilter.WHATSAPP
        q.contains("telegram") || q.contains("تليجرام") || q.contains("تلجرام") || q.contains("تيليجرام") -> PlatformFilter.TELEGRAM
        else -> PlatformFilter.ALL
      }
    val langFilter =
      when {
        q.contains("عربي") || q.contains("arabic") || q.contains("arabe") -> "ar"
        q.contains("انجليزي") || q.contains("إنجليزي") || q.contains("english") || q.contains("anglais") -> "en"
        q.contains("فرنسي") || q.contains("french") || q.contains("français") -> "fr"
        else -> "ALL"
      }
    val matchedCat = matchCategoryIdOrNull(q, categories)
    val stopWords = setOf(
      "whatsapp", "telegram", "group", "groups", "channel", "channels", "arabic", "english", "french",
      "واتساب", "واتس", "تليجرام", "تلجرام", "تيليجرام", "قروب", "قروبات", "مجموعة", "مجموعات", "قناة", "قنوات", "عربي", "انجليزي", "فرنسي",
      "groupe", "groupes", "chaîne", "chaînes", "pour", "avec", "best", "top", "أفضل", "ابحث", "عن", "في",
    )
    val remainingKeywords =
      tokenize(query)
        .filterNot { it in stopWords }
        .joinToString(" ")

    val summary =
      when (appLanguage) {
        AppLanguage.ARABIC -> "تم تطبيق الفلاتر الذكية حسب طلبك"
        AppLanguage.FRENCH -> "Filtres intelligents appliqués à votre recherche"
        AppLanguage.ENGLISH -> "Smart filters applied from your query"
      }
    return AiSmartSearchResult(
      cleanQuery = remainingKeywords,
      typeFilter = typeFilter,
      platformFilter = platformFilter,
      categoryId = matchedCat,
      languageFilter = langFilter,
      summary = summary,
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
      "ربح مضمون", "ثراء سريع", "تهكير", "اختراق", "كروت بنكية", "فيزا مسروقة", "سكس", "اباحي", "إباحي",
      "free money", "guaranteed profit", "hacked account", "carding", "xxx", "18+", "nsfw", "porn",
      "argent facile", "piratage", "arnaque", "adulte",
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
        Triple("قناة", "Channel", "Chaîne"),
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
    if (lower.contains("groupe") || lower.contains("chaîne") || lower.contains("bonjour") || lower.contains("français") || lower.contains("avec")) {
      return "fr"
    }
    if (text.any { it in 'a'..'z' || it in 'A'..'Z' }) return "en"
    return fallback.code
  }

  private fun matchCategoryIdOrNull(lowerText: String, categories: List<CategoryItem>): String? {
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
    return null
  }

  private fun matchCategoryId(lowerText: String, categories: List<CategoryItem>): String =
    matchCategoryIdOrNull(lowerText, categories)
      ?: categories.firstOrNull { it.id == "general" }?.id
      ?: categories.firstOrNull()?.id
      ?: "general"

  private fun suggestTags(lowerText: String, categoryId: String, lang: String): List<String> {
    val base =
      when (categoryId) {
        "tech" -> listOf("AI", "Tech", "تقنية")
        "programming" -> listOf("Coding", "Dev", "برمجة")
        "games" -> listOf("Gaming", "Esports", "ألعاب")
        "jobs" -> listOf("Jobs", "Freelance", "وظائف")
        "crypto" -> listOf("Trading", "Crypto", "تداول")
        "anime_movies" -> listOf("Anime", "Movies", "أنمي")
        "education" -> listOf("Courses", "Study", "تعليم")
        else ->
          when (lang) {
            "ar" -> listOf("مجتمع", "فائدة", categoryId)
            "fr" -> listOf("communauté", "partage", categoryId)
            else -> listOf("community", "resources", categoryId)
          }
      }
    val extra = lowerText.split(Regex("\\s+")).filter { it.length in 3..14 && !it.startsWith("http") }.take(1)
    return (extra + base).distinct().take(3)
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
