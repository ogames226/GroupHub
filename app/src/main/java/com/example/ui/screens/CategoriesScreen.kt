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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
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
  language: AppLanguage,
  strings: AppStrings,
  onBack: () -> Unit,
  onRetry: () -> Unit,
  onCategorySelected: (CategoryItem) -> Unit,
  onBrowseAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current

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

      Spacer(modifier = Modifier.height(10.dp))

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
          val categories = categoriesState.data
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
              contentPadding = PaddingValues(bottom = 20.dp),
            ) {
              items(items = categories, key = { it.id }) { category ->
                val theme = categoryVisualTheme(category.iconKey)
                val bgList = if (colors.isDark) theme.darkBg else theme.lightBg
                val shape = RoundedCornerShape(20.dp)
                PressableScaleBox(
                  onClick = { onCategorySelected(category) },
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .height(126.dp)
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
                    CategoryIcon3D(iconKey = category.iconKey, size = 56.dp)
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
