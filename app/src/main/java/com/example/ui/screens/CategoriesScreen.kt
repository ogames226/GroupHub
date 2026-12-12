package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SubdirectoryArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.AsyncState
import com.example.model.CategoryItem
import com.example.ui.components.ALL_CURATED_ICON_KEYS
import com.example.ui.components.CategoryIcon3D
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.PressableScaleBox
import com.example.ui.components.StarIcon3D
import com.example.ui.components.categoryVisualTheme
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoriesScreen(
  categoriesState: AsyncState<List<CategoryItem>>,
  categoryCounts: Map<String, Int> = emptyMap(),
  language: AppLanguage,
  strings: AppStrings,
  onBack: () -> Unit,
  onRetry: () -> Unit,
  onCategorySelected: (CategoryItem) -> Unit,
  onBrowseAll: () -> Unit,
  onSuggestCategory: suspend (
    nameAr: String,
    nameEn: String,
    nameFr: String,
    parentId: String,
    iconKey: String,
    colorHex: String,
  ) -> Result<Unit> = { _, _, _, _, _, _ -> Result.success(Unit) },
  onShowMessage: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val scope = rememberCoroutineScope()
  var searchQuery by remember { mutableStateOf("") }
  var showSuggestDialog by remember { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .statusBarsPadding()
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.size(48.dp).testTag("categories_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = strings.backContentDesc,
            tint = colors.textPrimary,
          )
        }
        Text(
          text = strings.categoriesTitle,
          color = colors.textPrimary,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        IconButton(
          onClick = { showSuggestDialog = true },
          modifier = Modifier.size(48.dp).testTag("categories_suggest_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.AddCircleOutline,
            contentDescription = strings.suggestCategoryButton,
            tint = NeonBlueEnd,
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Category search bar
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.inputBg)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Search, null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
          Spacer(modifier = Modifier.width(10.dp))
          Box(modifier = Modifier.weight(1f)) {
            if (searchQuery.isEmpty()) {
              Text(
                text = strings.searchCategoriesPlaceholder,
                color = colors.textMuted,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            BasicTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              singleLine = true,
              textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
              cursorBrush = SolidColor(NeonBlueEnd),
              modifier = Modifier.fillMaxWidth().testTag("categories_search_input"),
            )
          }
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { searchQuery = "" },
              modifier = Modifier.size(36.dp),
            ) {
              Icon(Icons.Rounded.Close, strings.clearCategoryFilter, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      when (categoriesState) {
        is AsyncState.Loading -> {
          LoadingSkeletonList(count = 4)
        }

        is AsyncState.Error -> {
          ErrorStateCard(
            title = strings.errorTitle,
            message = categoriesState.message,
            retryLabel = strings.retryButton,
            onRetry = onRetry,
          )
        }

        is AsyncState.Success -> {
          val allCategories = categoriesState.data
          val q = searchQuery.trim().lowercase()
          val filtered =
            remember(allCategories, q) {
              if (q.isEmpty()) {
                allCategories
              } else {
                allCategories.filter { cat ->
                  cat.nameAr.lowercase().contains(q) ||
                    cat.nameEn.lowercase().contains(q) ||
                    cat.nameFr.lowercase().contains(q) ||
                    cat.id.lowercase().contains(q)
                }
              }
            }
          val childrenByParent = remember(allCategories) { allCategories.filter { it.parentId.isNotBlank() }.groupBy { it.parentId } }
          val topLevel = remember(filtered, q) { if (q.isEmpty()) filtered.filter { it.parentId.isBlank() } else filtered }
          val subcategories = remember(allCategories, q) { if (q.isEmpty()) allCategories.filter { it.parentId.isNotBlank() } else emptyList() }
          val parentNameMap = remember(allCategories, language) { allCategories.associate { it.id to it.localizedName(language) } }

          if (filtered.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(Icons.Rounded.Category, null, tint = NeonBlueEnd, modifier = Modifier.size(44.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = strings.categoriesEmptyTitle,
                  color = colors.textPrimary,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = strings.categoriesEmptyHint,
                  color = colors.textSecondary,
                  style = MaterialTheme.typography.bodyMedium,
                  textAlign = TextAlign.Center,
                )
              }
            }
          } else {
            LazyVerticalGrid(
              columns = GridCells.Fixed(2),
              modifier = Modifier.weight(1f).fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
              contentPadding = PaddingValues(bottom = 24.dp),
            ) {
              items(items = topLevel, key = { it.id }) { category ->
                val theme = categoryVisualTheme(category.iconKey)
                val accent = remember(category.colorHex, theme.accent) { parseCategoryColor(category.colorHex, theme.accent) }
                val bgList = if (colors.isDark) theme.darkBg else theme.lightBg
                val shape = RoundedCornerShape(20.dp)
                val childList = childrenByParent[category.id].orEmpty()
                val directCount = categoryCounts[category.id] ?: 0
                val childrenCountSum = childList.sumOf { categoryCounts[it.id] ?: 0 }
                val groupCount = directCount + childrenCountSum
                val parentLabel = category.parentId.takeIf { it.isNotBlank() }?.let { parentNameMap[it] }

                PressableScaleBox(
                  onClick = { onCategorySelected(category) },
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .height(148.dp)
                      .testTag("category_card_${category.id}")
                      .shadow(
                        elevation = 10.dp,
                        shape = shape,
                        ambientColor = accent.copy(alpha = 0.42f),
                        spotColor = accent.copy(alpha = 0.42f),
                      )
                      .clip(shape)
                      .background(Brush.verticalGradient(bgList))
                      .border(1.2.dp, accent.copy(alpha = 0.55f), shape),
                ) {
                  Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                  ) {
                    CategoryIcon3D(iconKey = category.iconKey, size = 50.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = category.localizedName(language),
                      color = colors.textPrimary,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      textAlign = TextAlign.Center,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    if (parentLabel != null) {
                      Text(
                        text = parentLabel,
                        color = accent,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    } else if (childList.isNotEmpty()) {
                      Text(
                        text = "+${childList.size} ${strings.subcategoriesCountLabel}",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                      )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                      modifier =
                        Modifier
                          .clip(RoundedCornerShape(50))
                          .background(
                            if (colors.isDark) Color.Black.copy(alpha = 0.30f)
                            else Color.White.copy(alpha = 0.78f)
                          )
                          .padding(horizontal = 10.dp, vertical = 2.dp),
                    ) {
                      Text(
                        text = "$groupCount ${strings.groupsCountSuffix}",
                        color = accent,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                      )
                    }
                  }
                }
              }

              // Nested Subcategories section when browsing without search
              if (subcategories.isNotEmpty()) {
                item(span = { GridItemSpan(2) }) {
                  Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Rounded.SubdirectoryArrowRight, null, tint = NeonBlueEnd, modifier = Modifier.size(18.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = strings.subcategoriesCountLabel,
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      subcategories.forEach { sub ->
                        val accent = parseCategoryColor(sub.colorHex, NeonBlueEnd)
                        val count = categoryCounts[sub.id] ?: 0
                        val parentName = parentNameMap[sub.parentId].orEmpty()
                        Row(
                          modifier =
                            Modifier
                              .clip(RoundedCornerShape(14.dp))
                              .background(colors.surfaceElevated)
                              .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                              .clickable { onCategorySelected(sub) }
                              .padding(horizontal = 12.dp, vertical = 8.dp),
                          verticalAlignment = Alignment.CenterVertically,
                        ) {
                          CategoryIcon3D(iconKey = sub.iconKey, size = 22.dp)
                          Spacer(modifier = Modifier.width(6.dp))
                          Column {
                            Text(
                              text = sub.localizedName(language),
                              color = colors.textPrimary,
                              style = MaterialTheme.typography.labelMedium,
                              fontWeight = FontWeight.Bold,
                            )
                            Text(
                              text = if (parentName.isNotBlank()) "$parentName · $count" else "$count",
                              color = accent,
                              style = MaterialTheme.typography.labelSmall,
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }

              // Suggest Category + Browse All row
              item(span = { GridItemSpan(2) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                  OutlinedButton(
                    onClick = { showSuggestDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("categories_suggest_cta"),
                  ) {
                    Icon(Icons.Rounded.AddCircleOutline, null, tint = PurpleAccentEnd, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.suggestCategoryButton, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                  }

                  val shape = RoundedCornerShape(18.dp)
                  Box(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(shape)
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.cardBorder, shape)
                        .clickable(onClick = onBrowseAll)
                        .padding(horizontal = 16.dp)
                        .testTag("categories_browse_all_button"),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxSize(),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      StarIcon3D(size = 28.dp)
                      Spacer(modifier = Modifier.width(12.dp))
                      Text(
                        text = strings.browseAllCategories,
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textSecondary,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showSuggestDialog) {
    val availableParents =
      (categoriesState as? AsyncState.Success)?.data?.filter { it.parentId.isBlank() }.orEmpty()
    SuggestCategoryDialog(
      parents = availableParents,
      language = language,
      strings = strings,
      onDismiss = { showSuggestDialog = false },
      onSubmit = { nameAr, nameEn, nameFr, parentId, iconKey, colorHex ->
        scope.launch {
          onSuggestCategory(nameAr, nameEn, nameFr, parentId, iconKey, colorHex)
            .onSuccess {
              showSuggestDialog = false
              onShowMessage(strings.suggestCategorySuccessToast)
            }
            .onFailure { onShowMessage(it.localizedMessage ?: strings.errorTitle) }
        }
      },
    )
  }
}

@Composable
fun SuggestCategoryDialog(
  parents: List<CategoryItem>,
  language: AppLanguage,
  strings: AppStrings,
  onDismiss: () -> Unit,
  onSubmit: (
    nameAr: String,
    nameEn: String,
    nameFr: String,
    parentId: String,
    iconKey: String,
    colorHex: String,
  ) -> Unit,
) {
  val colors = LocalGroupHubColors.current
  var nameAr by remember { mutableStateOf("") }
  var nameEn by remember { mutableStateOf("") }
  var parentId by remember { mutableStateOf("") }
  var iconKey by remember { mutableStateOf("general") }
  var colorHex by remember { mutableStateOf("#3B82F6") }
  val colorPalette = remember {
    listOf("#3B82F6", "#8B5CF6", "#10B981", "#F59E0B", "#EF4444", "#06B6D4", "#EC4899")
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = colors.surfaceElevated,
    titleContentColor = colors.textPrimary,
    textContentColor = colors.textPrimary,
    title = { Text(strings.suggestCategoryTitle, fontWeight = FontWeight.Bold) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        CategoryDialogInput(value = nameAr, onValueChange = { nameAr = it }, placeholder = strings.categoryNameArLabel)
        CategoryDialogInput(value = nameEn, onValueChange = { nameEn = it }, placeholder = strings.categoryNameEnLabel)

        Text(strings.parentCategoryLabel, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          item {
            Box(
              modifier =
                Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (parentId.isBlank()) NeonBlueStart else colors.chipInactiveBg)
                  .clickable { parentId = "" }
                  .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Text(strings.noParentCategoryLabel, color = if (parentId.isBlank()) Color.White else colors.textPrimary, style = MaterialTheme.typography.labelSmall)
            }
          }
          items(parents, key = { it.id }) { p ->
            val selected = parentId == p.id
            Box(
              modifier =
                Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (selected) NeonBlueStart else colors.chipInactiveBg)
                  .clickable { parentId = p.id }
                  .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Text(p.localizedName(language), color = if (selected) Color.White else colors.textPrimary, style = MaterialTheme.typography.labelSmall)
            }
          }
        }

        Text(strings.categoryColorLabel, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          colorPalette.forEach { hex ->
            val swatch = parseCategoryColor(hex, NeonBlueStart)
            Box(
              modifier =
                Modifier
                  .size(28.dp)
                  .clip(CircleShape)
                  .background(swatch)
                  .border(
                    width = if (colorHex == hex) 2.5.dp else 1.dp,
                    color = if (colorHex == hex) Color.White else Color.Transparent,
                    shape = CircleShape,
                  )
                  .clickable { colorHex = hex },
            )
          }
        }

        Text(strings.categoryIconLabel, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(ALL_CURATED_ICON_KEYS.take(12)) { key ->
            val selected = iconKey == key
            Box(
              modifier =
                Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (selected) NeonBlueStart.copy(alpha = 0.25f) else colors.chipInactiveBg)
                  .border(1.dp, if (selected) NeonBlueEnd else colors.cardBorder, RoundedCornerShape(10.dp))
                  .clickable { iconKey = key },
              contentAlignment = Alignment.Center,
            ) {
              CategoryIcon3D(iconKey = key, size = 28.dp)
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (nameAr.isNotBlank() || nameEn.isNotBlank()) {
            val ar = nameAr.ifBlank { nameEn }.trim()
            val en = nameEn.ifBlank { nameAr }.trim()
            onSubmit(ar, en, en, parentId, iconKey, colorHex)
          }
        },
        enabled = nameAr.isNotBlank() || nameEn.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
      ) {
        Text(strings.submitReviewButton, color = Color.White, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancelLabel) }
    },
  )
}

@Composable
private fun CategoryDialogInput(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
) {
  val colors = LocalGroupHubColors.current
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(46.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(colors.inputBg)
        .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp),
    contentAlignment = Alignment.CenterStart,
  ) {
    if (value.isEmpty()) {
      Text(placeholder, color = colors.textMuted, style = MaterialTheme.typography.bodyMedium)
    }
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      singleLine = true,
      textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
      cursorBrush = SolidColor(NeonBlueEnd),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

fun parseCategoryColor(hex: String?, fallback: Color): Color =
  runCatching {
    if (hex.isNullOrBlank()) fallback
    else Color(android.graphics.Color.parseColor(hex))
  }.getOrDefault(fallback)
