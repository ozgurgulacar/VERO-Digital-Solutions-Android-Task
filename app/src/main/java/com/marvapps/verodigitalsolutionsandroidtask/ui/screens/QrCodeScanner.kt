package com.marvapps.verodigitalsolutionsandroidtask.ui.screens


import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.marvapps.verodigitalsolutionsandroidtask.R
import com.marvapps.verodigitalsolutionsandroidtask.navigation.ScreenNames
import com.marvapps.verodigitalsolutionsandroidtask.util.BarcodeAnalyzer


@Composable
fun QrScannerScreen(navController: NavHostController) {

    QrCodeScanner(
        onScanSuccess = { qrCodeValue ->
            println(qrCodeValue)
            navController.previousBackStackEntry?.savedStateHandle?.set(
                ScreenNames.QR_SCAN_RESULT_KEY,
                qrCodeValue
            )
            // 2. Geri dön
            navController.popBackStack()
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun QrCodeScanner(
    onScanSuccess: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted -> hasCameraPermission = isGranted }
    )

    LaunchedEffect(hasCameraPermission) {
        if (!hasCameraPermission) {
            try {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            } catch (e: Exception) {
                Log.e("QrScanner", "Permission request failed", e)
            }
        }
    }

    if (hasCameraPermission) {
        AndroidView(
            modifier = modifier.fillMaxSize(),
            factory = {
                val previewView = PreviewView(it).apply {
                    this.scaleType = PreviewView.ScaleType.FILL_CENTER
                }

                val cameraProvider = try {
                    cameraProviderFuture.get()
                } catch (e: Exception) {
                    return@AndroidView previewView
                }
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val imageAnalyzer = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(ContextCompat.getMainExecutor(context),
                            BarcodeAnalyzer(onScanSuccess)
                        )
                    }

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalyzer
                    )
                } catch (exc: Exception) {
                    Log.e("QrScanner", "Use case binding failed", exc)
                }

                previewView
            }
        )
    } else {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.camera_permission_required))
        }
    }
}