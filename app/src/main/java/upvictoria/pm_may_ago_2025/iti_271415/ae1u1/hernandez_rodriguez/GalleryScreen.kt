package upvictoria.pm_may_ago_2025.iti_271415.ae1u1.hernandez_rodriguez

import android.net.Uri
import android.os.SystemClock
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mediapipe.tasks.vision.core.RunningMode
import kotlinx.coroutines.delay

/**
 * Pantalla de Galería para seleccionar y mostrar imágenes o videos con detección de pose.
 *
 * @param viewModel El ViewModel que contiene la lógica de la aplicación y el estado.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val state by viewModel.galleryState.collectAsStateWithLifecycle()

    val getContent = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri: Uri? ->
            uri?.let { viewModel.onMediaSelected(it, context) }
        }
    )

    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearGallery()
        }
    }

    BottomSheetScaffold(
        sheetContent = { InfoBottomSheet().InfoBottomSheetContent(viewModel = viewModel, inferenceTime = state.resultBundle?.inferenceTime ?: 0L) },
        sheetPeekHeight = 50.dp
    ) { paddingValues ->
        Scaffold(
            modifier = Modifier.padding(paddingValues),
            floatingActionButton = {
                FloatingActionButton(onClick = { getContent.launch(arrayOf("image/*", "video/*")) }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_baseline_add_24),
                        contentDescription = "Select Media"
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator()
                } else {
                    when (state.mediaType) {
                        MediaType.IMAGE -> {
                            state.bitmap?.let {
                                Image(
                                    bitmap = it.asImageBitmap(),
                                    contentDescription = "Selected Image",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        MediaType.VIDEO -> {
                            state.mediaUri?.let { uri ->
                                state.resultBundle?.let { result ->
                                    VideoOverlay(resultBundle = result, uri = uri)
                                }
                            }
                        }
                        MediaType.UNKNOWN -> {
                            Text("Select an image or video to begin")
                        }
                    }

                    state.resultBundle?.let { result ->
                        if (state.mediaType == MediaType.IMAGE && state.bitmap != null) {
                            OverlayCanvas(
                                results = result.results.first(),
                                imageWidth = state.bitmap!!.width,
                                imageHeight = state.bitmap!!.height,
                                runningMode = RunningMode.IMAGE
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reproduce un video en la pantalla utilizando VideoView.
 *
 * @param uri La URI del video a reproducir.
 * @param videoWidth Ancho del video.
 * @param videoHeight Alto del video.
 */
@Composable
private fun VideoPlayer(uri: Uri, videoWidth: Int, videoHeight: Int) {
    val context = LocalContext.current
    val videoView = remember {
        VideoView(context).apply {
            setOnPreparedListener { mediaPlayer ->
                mediaPlayer.isLooping = false
                mediaPlayer.setVolume(0f, 0f)
            }
        }
    }

    LaunchedEffect(uri) {
        videoView.setVideoURI(uri)
        videoView.start()
    }

    AndroidView(
        factory = { videoView },
        modifier = Modifier
            .fillMaxSize()
            .aspectRatio(videoWidth.toFloat() / videoHeight.toFloat())
    )
}

/**
 * Muestra una superposición de los resultados de detección de pose sobre un video.
 *
 * @param resultBundle El conjunto de resultados de detección de pose.
 * @param uri La URI del video que se está reproduciendo.
 */
@Composable
private fun VideoOverlay(resultBundle: PoseLandmarkerHelper.ResultBundle, uri: Uri) {
    if (resultBundle.results.isEmpty()) return

    var currentResultIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(resultBundle) {
        val videoStartTimeMs = SystemClock.uptimeMillis()
        while (true) {
            val elapsedTimeMs = SystemClock.uptimeMillis() - videoStartTimeMs
            val newIndex = (elapsedTimeMs / 300L).toInt()

            if (newIndex < resultBundle.results.size) {
                currentResultIndex = newIndex
            }
            delay(100L)
        }
    }

    Box(contentAlignment = Alignment.Center) {
        VideoPlayer(
            uri = uri,
            videoWidth = resultBundle.inputImageWidth,
            videoHeight = resultBundle.inputImageHeight
        )

        if (currentResultIndex < resultBundle.results.size) {
            OverlayCanvas(
                results = resultBundle.results[currentResultIndex],
                imageWidth = resultBundle.inputImageWidth,
                imageHeight = resultBundle.inputImageHeight,
                runningMode = RunningMode.VIDEO
            )
        }
    }
}
