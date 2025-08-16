package upvictoria.pm_may_ago_2025.iti_271415.ae1u1.hernandez_rodriguez

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import upvictoria.pm_may_ago_2025.iti_271415.ae1u1.hernandez_rodriguez.ui.theme.AE1_PoseLandmarker_JetpackTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AE1_PoseLandmarker_JetpackTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {
                    AppNavigator().Navigator(viewModel = viewModel)
                }
            }
        }
    }
}