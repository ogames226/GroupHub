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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.model.GroupCategory
import com.example.ui.components.CategoryIcon3D
import com.example.ui.components.PressableScaleBox
import com.example.ui.components.StarIcon3D
import com.example.ui.theme.LocalGroupHubColors

private data class CategoryCardStyle(
  val category: GroupCategory,
  val darkBg: List<Color>,
  val lightBg: List<Color>,
  val borderColor: Color,
)

private val categoryCardStyles =
  listOf(
    CategoryCardStyle(
      category = GroupCategory.GAMES,
      darkBg = listOf(Color(0xFF1F164D), Color(0xFF33186B)),
      lightBg = listOf(Color(0xFFF3E8FF), Color(0xFFE9D5FF)),
      borderColor = Color(0xFF9333EA),
    ),
    CategoryCardStyle(
      category = GroupCategory.APPS,
      darkBg = listOf(Color(0xFF0B2F2B), Color(0xFF0F4D3F)),
      lightBg = listOf(Color(0xFFDCFCE7), Color(0xFFBBF7D0)),
      borderColor = Color(0xFF16A34A),
    ),
    CategoryCardStyle(
      category = GroupCategory.MOVIES,
      darkBg = listOf(Color(0xFF3F1224), Color(0xFF6B182E)),
      lightBg = listOf(Color(0xFFFEE2E2), Color(0xFFFECACA)),
      borderColor = Color(0xFFEF4444),
    ),
    CategoryCardStyle(
      category = GroupCategory.ANIME,
      darkBg = listOf(Color(0xFF42210E), Color(0xFF6E3514)),
      lightBg = listOf(Color(0xFFFFEDD5), Color(0xFFFED7AA)),
      borderColor = Color(0xFFF97316),
    ),
    CategoryCardStyle(
      category = GroupCategory.TECH,
      darkBg = listOf(Color(0xFF0A2E44), Color(0xFF0F4D6B)),
      lightBg = listOf(Color(0xFFCFFAFE), Color(0xFFA5F3FC)),
      borderColor = Color(0xFF06B6D4),
    ),
    CategoryCardStyle(
      category = GroupCategory.GENERAL,
      darkBg = listOf(Color(0xFF0C312D), Color(0xFF104F45)),
      lightBg = listOf(Color(0xFFD1FAE5), Color(0xFFA7F3D0)),
      borderColor = Color(0xFF10B981),
    ),
    CategoryCardStyle(
      category = GroupCategory.ENTERTAINMENT,
      darkBg = listOf(Color(0xFF3D133C), Color(0xFF661A5D)),
      lightBg = listOf(Color(0xFFFCE7F3), Color(0xFFFBCFE8)),
      borderColor = Color(0xFFEC4899),
    ),
    CategoryCardStyle(
      category = GroupCategory.SPORTS,
      darkBg = listOf(Color(0xFF0D2457), Color(0xFF153B8A)),
      lightBg = listOf(Color(0xFFDBEAFE), Color(0xFFBFDBFE)),
      borderColor = Color(0xFF3B82F6),
    ),
  )

@Composable
fun CategoriesScreen(
  strings: AppStrings,
  onBack: () -> Unit,
  onCategorySelected: (GroupCategory) -> Unit,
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

      // Top Header with Back Button + Centered Title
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

      LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.weight(1f).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 20.dp),
      ) {
        items(items = categoryCardStyles, key = { it.category.id }) { style ->
          val bgList = if (colors.isDark) style.darkBg else style.lightBg
          val shape = RoundedCornerShape(20.dp)
          PressableScaleBox(
            onClick = { onCategorySelected(style.category) },
            modifier =
              Modifier
                .fillMaxWidth()
                .height(126.dp)
                .testTag("category_card_${style.category.id}")
                .shadow(
                  elevation = 10.dp,
                  shape = shape,
                  ambientColor = style.borderColor.copy(alpha = 0.45f),
                  spotColor = style.borderColor.copy(alpha = 0.45f),
                )
                .clip(shape)
                .background(Brush.verticalGradient(bgList))
                .border(1.dp, style.borderColor.copy(alpha = 0.45f), shape),
          ) {
            Column(
              modifier = Modifier.fillMaxSize().padding(12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              CategoryIcon3D(category = style.category, size = 56.dp)
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = style.category.localizedLabel(strings),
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

        // Wide Bottom Button: "Or browse all categories"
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
