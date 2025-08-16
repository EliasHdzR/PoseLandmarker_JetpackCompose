package upvictoria.pm_may_ago_2025.iti_271415.ae1u1.hernandez_rodriguez

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.mediapipe.tasks.vision.core.RunningMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class GalleryScreenState(
    val isLoading: Boolean = false,
    val mediaUri: Uri? = null,
    val mediaType: MediaType = MediaType.UNKNOWN,
    val resultBundle: PoseLandmarkerHelper.ResultBundle? = null,
    val bitmap: Bitmap? = null
)

enum class MediaType { IMAGE, VIDEO, UNKNOWN }

/**
 * ViewModel para manejar la lógica de la aplicación, incluyendo la configuración del PoseLandmarker
 * y el estado de la pantalla de galería.
 */
class MainViewModel : ViewModel() {
    var currentModel by mutableIntStateOf(PoseLandmarkerHelper.MODEL_POSE_LANDMARKER_FULL)
        private set

    var currentDelegate by mutableIntStateOf(PoseLandmarkerHelper.DELEGATE_CPU)
        private set

    var currentMinPoseDetectionConfidence by mutableFloatStateOf(PoseLandmarkerHelper.DEFAULT_POSE_DETECTION_CONFIDENCE)
        private set

    var currentMinPoseTrackingConfidence by mutableFloatStateOf(PoseLandmarkerHelper.DEFAULT_POSE_TRACKING_CONFIDENCE)
        private set

    var currentMinPosePresenceConfidence by mutableFloatStateOf(PoseLandmarkerHelper.DEFAULT_POSE_PRESENCE_CONFIDENCE)
        private set

    fun setDelegate(delegate: Int) {
        currentDelegate = delegate
    }

    fun setMinPoseDetectionConfidence(confidence: Float) {
        currentMinPoseDetectionConfidence = confidence.coerceIn(0.1f, 0.9f)
    }

    fun setMinPoseTrackingConfidence(confidence: Float) {
        currentMinPoseTrackingConfidence = confidence.coerceIn(0.1f, 0.9f)
    }

    fun setMinPosePresenceConfidence(confidence: Float) {
        currentMinPosePresenceConfidence = confidence.coerceIn(0.1f, 0.9f)
    }

    fun setModel(model: Int) {
        currentModel = model
    }

    // --- Lógica para GalleryScreen ---
    private val _galleryState = MutableStateFlow(GalleryScreenState())
    val galleryState: StateFlow<GalleryScreenState> = _galleryState

    fun onMediaSelected(uri: Uri, context: Context) {
        val mimeType = context.contentResolver.getType(uri)
        when {
            mimeType?.startsWith("image/") == true -> {
                _galleryState.value = GalleryScreenState(isLoading = true, mediaUri = uri, mediaType = MediaType.IMAGE)
                runDetectionOnImage(uri, context)
            }
            mimeType?.startsWith("video/") == true -> {
                _galleryState.value = GalleryScreenState(isLoading = true, mediaUri = uri, mediaType = MediaType.VIDEO)
                runDetectionOnVideo(uri, context)
            }
            else -> {
                _galleryState.value = GalleryScreenState(mediaType = MediaType.UNKNOWN)
            }
        }
    }

    private fun runDetectionOnImage(uri: Uri, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val helper = createPoseLandmarkerHelper(RunningMode.IMAGE, context)

            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source)
            } else {
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }.copy(Bitmap.Config.ARGB_8888, true)

            val result = helper.detectImage(bitmap)

            _galleryState.value = _galleryState.value.copy(
                isLoading = false,
                resultBundle = result,
                bitmap = bitmap
            )
            helper.clearPoseLandmarker()
        }
    }

    private fun runDetectionOnVideo(uri: Uri, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val helper = createPoseLandmarkerHelper(RunningMode.VIDEO, context)

            val result = helper.detectVideoFile(uri, 300L) // VIDEO_INTERVAL_MS

            _galleryState.value = _galleryState.value.copy(
                isLoading = false,
                resultBundle = result
            )
            helper.clearPoseLandmarker()
        }
    }

    fun clearGallery() {
        _galleryState.value = GalleryScreenState()
    }

    private fun createPoseLandmarkerHelper(runningMode: RunningMode, context: Context): PoseLandmarkerHelper {
        return PoseLandmarkerHelper(
            context = context,
            runningMode = runningMode,
            minPoseDetectionConfidence = currentMinPoseDetectionConfidence,
            minPoseTrackingConfidence = currentMinPoseTrackingConfidence,
            minPosePresenceConfidence = currentMinPosePresenceConfidence,
            currentDelegate = currentDelegate,
            currentModel = currentModel
        )
    }
}