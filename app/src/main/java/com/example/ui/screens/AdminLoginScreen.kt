package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.remote.NotAdminException
import com.example.i18n.AppStrings
import com.example.ui.components.CrownIcon3D
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart
import kotlinx.coroutines.launch

@Composable
fun AdminLoginScreen(
  strings: AppStrings,
  onBack: () -> Unit,
  onSignIn: suspend (email: String, password: String) -> Result<Unit>,
  onResetPassword: suspend (email: String) -> Result<Unit>,
  onSuccess: () -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val scope = rememberCoroutineScope()

  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var showPassword by remember { mutableStateOf(false) }
  var isLoading by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 520.dp)
          .statusBarsPadding()
          .navigationBarsPadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(8.dp))

      Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.align(Alignment.CenterStart).size(48.dp).testTag("admin_login_back"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = strings.backContentDesc,
            tint = colors.textPrimary,
          )
        }
        Text(
          text = strings.adminLoginTitle,
          color = colors.textPrimary,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.align(Alignment.Center),
        )
      }

      Spacer(modifier = Modifier.height(22.dp))

      GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          CrownIcon3D(size = 52.dp)
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = strings.adminLoginTitle,
            color = colors.textPrimary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = strings.adminLoginSubtitle,
            color = colors.textSecondary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
          )

          Spacer(modifier = Modifier.height(20.dp))

          // Email Field
          Text(
            text = strings.emailLabel,
            color = colors.textPrimary,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(modifier = Modifier.height(6.dp))
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.inputBg)
                .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
              Icon(
                imageVector = Icons.Outlined.Email,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Box(modifier = Modifier.weight(1f)) {
                if (email.isEmpty()) {
                  Text(
                    text = strings.emailPlaceholder,
                    color = colors.textMuted,
                    style = MaterialTheme.typography.bodyLarge,
                  )
                }
                BasicTextField(
                  value = email,
                  onValueChange = {
                    email = it
                    errorText = null
                  },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                  textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                  cursorBrush = SolidColor(NeonBlueEnd),
                  modifier = Modifier.fillMaxWidth().testTag("admin_email_input"),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Password Field
          Text(
            text = strings.passwordLabel,
            color = colors.textPrimary,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(modifier = Modifier.height(6.dp))
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.inputBg)
                .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
              Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Box(modifier = Modifier.weight(1f)) {
                if (password.isEmpty()) {
                  Text(
                    text = strings.passwordPlaceholder,
                    color = colors.textMuted,
                    style = MaterialTheme.typography.bodyLarge,
                  )
                }
                BasicTextField(
                  value = password,
                  onValueChange = {
                    password = it
                    errorText = null
                  },
                  singleLine = true,
                  visualTransformation =
                    if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                  textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                  cursorBrush = SolidColor(NeonBlueEnd),
                  modifier = Modifier.fillMaxWidth().testTag("admin_password_input"),
                )
              }
              IconButton(
                onClick = { showPassword = !showPassword },
                modifier = Modifier.size(40.dp),
              ) {
                Icon(
                  imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                  contentDescription = null,
                  tint = colors.textSecondary,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }

          if (errorText != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = errorText!!,
              color = BadgeRed,
              style = MaterialTheme.typography.bodyMedium,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          Spacer(modifier = Modifier.height(18.dp))

          if (isLoading) {
            CircularProgressIndicator(color = NeonBlueEnd, modifier = Modifier.size(36.dp))
          } else {
            NeonGradientButton(
              text = strings.signInButton,
              gradientColors = listOf(NeonBlueStart, PurpleAccentStart, PurpleAccentEnd),
              onClick = {
                val e = email.trim()
                if (e.isEmpty()) {
                  errorText = strings.errorEmailRequired
                  return@NeonGradientButton
                }
                if (password.isEmpty()) {
                  errorText = strings.errorPasswordRequired
                  return@NeonGradientButton
                }
                isLoading = true
                errorText = null
                scope.launch {
                  val res = onSignIn(e, password)
                  isLoading = false
                  res.onSuccess { onSuccess() }.onFailure { err ->
                    errorText =
                      if (err is NotAdminException) {
                        strings.errorNotAdmin
                      } else {
                        err.localizedMessage ?: strings.errorNotAdmin
                      }
                  }
                }
              },
              modifier = Modifier.testTag("admin_sign_in_button"),
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          TextButton(
            onClick = {
              val e = email.trim()
              if (e.isEmpty()) {
                errorText = strings.errorEmailRequired
                return@TextButton
              }
              isLoading = true
              scope.launch {
                val res = onResetPassword(e)
                isLoading = false
                res.onSuccess { onShowMessage(strings.resetPasswordSentToast) }.onFailure { err ->
                  errorText = err.localizedMessage ?: strings.errorTitle
                }
              }
            },
            modifier = Modifier.testTag("admin_reset_password_button"),
          ) {
            Text(
              text = strings.resetPasswordButton,
              color = NeonBlueEnd,
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
