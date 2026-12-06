package com.cyberkit.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.cyberkit.app.ui.screens.api.ApiTesterScreen
import com.cyberkit.app.ui.screens.code.CodeGitScreen
import com.cyberkit.app.ui.screens.codec.CodecScreen
import com.cyberkit.app.ui.screens.data.DataWorkshopScreen
import com.cyberkit.app.ui.screens.design.DesignToolsScreen
import com.cyberkit.app.ui.screens.home.HomeScreen
import com.cyberkit.app.ui.screens.home.ProfileScreen
import com.cyberkit.app.ui.screens.network.NetworkScreen
import com.cyberkit.app.ui.screens.qr.QrToolsScreen
import com.cyberkit.app.ui.screens.regex.RegexLabScreen
import com.cyberkit.app.ui.screens.system.SystemProbeScreen
import com.cyberkit.app.ui.screens.tools.ToolsScreen

@Composable
fun CyberKitNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier,
        enterTransition = { cyberEnterTransition() },
        exitTransition = { cyberExitTransition() },
        popEnterTransition = { cyberPopEnterTransition() },
        popExitTransition = { cyberPopExitTransition() }
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.Tools.route) {
            ToolsScreen(navController = navController)
        }
        composable(Screen.SystemProbe.route) {
            SystemProbeScreen(navController = navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }

        composable(Screen.Network.route) {
            NetworkScreen(navController = navController)
        }
        composable(Screen.Codec.route) {
            CodecScreen(navController = navController)
        }
        composable(Screen.DataWorkshop.route) {
            DataWorkshopScreen(navController = navController)
        }
        composable(Screen.RegexLab.route) {
            RegexLabScreen(navController = navController)
        }
        composable(Screen.ApiTester.route) {
            ApiTesterScreen(navController = navController)
        }
        composable(Screen.DesignTools.route) {
            DesignToolsScreen(navController = navController)
        }
        composable(Screen.CodeGit.route) {
            CodeGitScreen(navController = navController)
        }
        composable(Screen.QrTools.route) {
            QrToolsScreen(navController = navController)
        }
    }
}
