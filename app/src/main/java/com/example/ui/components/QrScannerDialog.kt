package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.i18n.AppStrings
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.util.MediaAndQrUtils
import java.util.concurrent.Executors
import kotlinx.coroutines.launch

@Composable
fun QrScannerDialog(
  strings: AppStrings,
  onDismiss: () -> Unit,
  onCodeDetected: (String) -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val colors = LocalGroupHubColors.current
  val scope = rememberCoroutineScope()

  var hasCameraPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    )
  }
  var scanError by remember { mutableStateOf<String?>(null) }
  var detectedOnce by remember { mutableStateOf(false) }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasCameraPermission = granted
    }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        scope.launch {
          val decoded = MediaAndQrUtils.decodeQrFromUri(context, uri)
          if (decoded != null) {
            onCodeDetected(decoded)
          } else {
            scanError = strings.scanQrNotFoundError
          }
        }
      }
    }

  val legacyImageLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
      if (uri != null) {
        scope.launch {
          val decoded = MediaAndQrUtils.decodeQrFromUri(context, uri)
          if (decoded != null) {
            onCodeDetected(decoded)
          } else {
            scanError = strings.scanQrNotFoundError
          }
        }
      }
    }

  Dialog(onDismissRequest = onDismiss) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.QrCodeScanner,
              contentDescription = null,
              tint = NeonBlueEnd,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = strings.scanQrTitle,
              color = colors.textPrimary,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = strings.closeLabel,
              tint = colors.textSecondary,
            )
          }
        }

        Text(
          text = strings.scanQrSubtitle,
          color = colors.textSecondary,
          style = MaterialTheme.typography.bodySmall,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))

        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(250.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(Color.Black.copy(alpha = 0.65f))
              .border(1.5.dp, NeonBlueEnd.copy(alpha = 0.6f), RoundedCornerShape(18.dp)),
          contentAlignment = Alignment.Center,
        ) {
          if (hasCameraPermission) {
            val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
            DisposableEffect(Unit) {
              onDispose { analyzerExecutor.shutdown() }
            }
            AndroidView(
              factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener(
                  {
                    runCatching {
                      val cameraProvider = cameraProviderFuture.get()
                      val preview =
                        Preview.Builder().build().also {
                          it.surfaceProvider = previewView.surfaceProvider
                        }
                      val imageAnalysis =
                        ImageAnalysis.Builder()
                          .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                          .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                          .build()
                          .also { analysis ->
                            analysis.setAnalyzer(analyzerExecutor) { proxy ->
                              if (!detectedOnce) {
                                val text = MediaAndQrUtils.decodeQrFromRgbaImageProxy(proxy)
                                if (!text.isNullOrBlank()) {
                                  detectedOnce = true
                                  previewView.post { onCodeDetected(text) }
                                }
                              }
                              proxy.close()
                            }
                          }
                      cameraProvider.unbindAll()
                      cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis,
                      )
                    }
                  },
                  ContextCompat.getMainExecutor(ctx),
                )
                previewView
              },
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier
                  .size(160.dp)
                  .border(2.dp, NeonBlueEnd, RoundedCornerShape(16.dp))
            )
          } else {
            Column(
              modifier = Modifier.padding(18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = null,
                tint = NeonBlueEnd,
                modifier = Modifier.size(42.dp),
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = strings.scanQrCameraPermissionHint,
                color = Color.White,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(12.dp))
              Button(
                onClick = { runCatching { permissionLauncher.launch(Manifest.permission.CAMERA) } },
                colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
              ) {
                Text(strings.scanQrGrantPermission, color = Color.White)
              }
            }
          }
        }

        if (scanError != null) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = scanError!!,
            color = BadgeRed,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
          )
        }

        Spacer(modifier = Modifier.height(14.dp))
        OutlinedButton(
          onClick = {
            scanError = null
            runCatching {
              photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
              )
            }.onFailure {
              runCatching {
                legacyImageLauncher.launch("image/*")
              }.onFailure {
                scanError = strings.errorTitle
              }
            }
          },
          modifier = Modifier.fillMaxWidth().height(48.dp),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.PhotoLibrary,
            contentDescription = null,
            tint = NeonBlueEnd,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = strings.scanQrPickImage,
            color = NeonBlueEnd,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}
