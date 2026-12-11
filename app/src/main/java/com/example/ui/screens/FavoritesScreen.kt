package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.CategoryItem
import com.example.model.GroupItem
import com.example.model.formatMemberCount
import com.example.ui.components.GlassCard
import com.example.ui.components.GroupRowCard
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors

@Composable
fun FavoritesScreen(
  favorites: List<GroupItem>,
  categories: List<CategoryItem>,
  language: AppLanguage,
  strings: AppStrings,
  onGroupClick: (GroupItem) -> Unit,
  onToggleFavorite: (GroupItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val categoryMap = remember(categories) { categories.associateBy { it.id } }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .statusBarsPadding()
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Spacer(modifier = Modifier.size(32.dp))
        Text(
          text = strings.favoritesTitle,
          color = colors.textPrimary,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Icon(Icons.Rounded.Star, null, tint = CrownGold, modifier = Modifier.size(28.dp))
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (favorites.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(top = 40.dp), contentAlignment = Alignment.TopCenter) {
          GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(Icons.Rounded.Star, null, tint = CrownGold, modifier = Modifier.size(48.dp))
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = strings.favoritesEmptyTitle,
                color = colors.textPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = strings.favoritesEmptySubtitle,
                color = colors.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize().testTag("favorites_list"),
          contentPadding = PaddingValues(bottom = 20.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(items = favorites, key = { it.id }) { group ->
            GroupRowCard(
              group = group,
              categoryIconKey = categoryMap[group.categoryId]?.iconKey ?: group.categoryId,
              formattedMemberCount = formatMemberCount(group.memberCount, language, strings.memberUnit),
              strings = strings,
              onClick = { onGroupClick(group) },
              onToggleFavorite = { onToggleFavorite(group) },
            )
          }
        }
      }
    }
  }
}
