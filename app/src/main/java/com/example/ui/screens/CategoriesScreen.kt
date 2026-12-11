package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.ui.components.CategoryIcon3D
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.PressableScaleBox
import com.example.ui.components.StarIcon3D
import com.example.ui.components.categoryVisualTheme
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd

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
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  var searchQuery by remember { mutableStateOf("") }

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

      Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.align(Alignment.CenterStart).size(48.dp).testTag("categories_back_button"),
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
          modifier = Modifier.align(Alignment.Center),
        )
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
          val q = searchQuery.trim().lowercase()
          val categories =
            remember(categoriesState.data, q) {
              if (q.isEmpty()) {
                categoriesState.data
              } else {
                categoriesState.data.filter { cat ->
                  cat.nameAr.lowercase().contains(q) ||
                    cat.nameEn.lowercase().contains(q) ||
                    cat.nameFr.lowercase().contains(q) ||
                    cat.id.lowercase().contains(q)
                }
              }
            }

          if (categories.isEmpty()) {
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
              items(items = categories, key = { it.id }) { category ->
                val theme = categoryVisualTheme(category.iconKey)
                val bgList = if (colors.isDark) theme.darkBg else theme.lightBg
                val shape = RoundedCornerShape(20.dp)
                val groupCount = categoryCounts[category.id] ?: 0
                PressableScaleBox(
                  onClick = { onCategorySelected(category) },
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .height(140.dp)
                      .testTag("category_card_${category.id}")
                      .shadow(
                        elevation = 10.dp,
                        shape = shape,
                        ambientColor = theme.accent.copy(alpha = 0.45f),
                        spotColor = theme.accent.copy(alpha = 0.45f),
                      )
                      .clip(shape)
                      .background(Brush.verticalGradient(bgList))
                      .border(1.dp, theme.accent.copy(alpha = 0.45f), shape),
                ) {
                  Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                  ) {
                    CategoryIcon3D(iconKey = category.iconKey, size = 54.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                      text = category.localizedName(language),
                      color = colors.textPrimary,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      textAlign = TextAlign.Center,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                      modifier =
                        Modifier
                          .clip(RoundedCornerShape(50))
                          .background(
                            if (colors.isDark) Color.Black.copy(alpha = 0.28f)
                            else Color.White.copy(alpha = 0.72f)
                          )
                          .padding(horizontal = 10.dp, vertical = 2.dp),
                    ) {
                      Text(
                        text = "$groupCount ${strings.groupsCountSuffix}",
                        color = theme.accent,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                      )
                    }
                  }
                }
              }

              item(span = { GridItemSpan(2) }) {
                val shape = RoundedCornerShape(18.dp)
                Box(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .padding(top = 4.dp)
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
