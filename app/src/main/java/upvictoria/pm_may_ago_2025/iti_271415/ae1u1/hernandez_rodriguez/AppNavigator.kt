package upvictoria.pm_may_ago_2025.iti_271415.ae1u1.hernandez_rodriguez

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.compose.*

class AppNavigator {
    sealed class Screen(val route: String, val label: String, @DrawableRes val icon: Int) {
        data object Camera : Screen(
            "camera",
            "Camera",
            R.drawable.ic_baseline_photo_camera_24
        )

        data object Gallery : Screen(
            "gallery",
            "Gallery",
            R.drawable.ic_baseline_photo_library_24
        )
    }

    private val items = listOf(
        Screen.Camera,
        Screen.Gallery,
    )


    /**
     * Configura la navegación de la aplicación con un NavController.
     *
     * @param viewModel El ViewModel principal de la aplicación.
     */
    @Composable
    fun Navigator(viewModel: MainViewModel) {
        val navController = rememberNavController()

        Scaffold(
            bottomBar = {
                NavigationBar {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(
                                painter = painterResource(id = screen.icon),
                                contentDescription = screen.label
                            ) },
                            label = { Text(screen.label) },
                            selected = currentDestination?.route == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId)
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Camera.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Camera.route) { CameraScreen().CameraScreenContent(viewModel = viewModel) }
                composable(Screen.Gallery.route) { GalleryScreen(viewModel = viewModel) }
            }
        }
    }
}