package com.base.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.base.feature.home.api.HomeDestination
import com.base.feature.home.ui.HomeRoute
import com.base.feature.insights.api.InsightsDestination
import com.base.feature.insights.ui.InsightsRoute
import com.base.feature.reflect.api.ReflectDestination
import com.base.feature.reflect.ui.ReflectRoute
import com.base.feature.stories.api.StoriesDestination
import com.base.feature.stories.ui.StoriesRoute
import com.base.navigation.Navigator
import com.base.navigation.ObserveNavigation
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var navigator: Navigator

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        setContent {
            MaterialTheme {
                val rootNavController = rememberNavController()
                
                ObserveNavigation(
                    navigator = navigator,
                    navController = rootNavController,
                    onExit = { finish() },
                    // Only the host builds the Intent, with its own Context; the seam carried a
                    // pure action String (e.g. Settings.ACTION_USAGE_ACCESS_SETTINGS).
                    onLaunchIntent = { action -> startActivity(Intent(action)) },
                )

                Surface(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = rootNavController,
                        startDestination = ReflectDestination,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        // Riverbloom onboarding + daily reflection (Welcome → Analyzing → Insights).
                        composable<ReflectDestination> {
                            ReflectRoute()
                        }
                        composable<HomeDestination> {
                            HomeRoute()
                        }
                        composable<InsightsDestination> {
                            InsightsRoute()
                        }
                        composable<StoriesDestination> {
                            StoriesRoute()
                        }
                    }
                }
            }
        }
    }
}
