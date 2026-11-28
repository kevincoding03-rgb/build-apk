package com.cyberkit.app.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Tools : Screen("tools")
    data object SystemProbe : Screen("system_probe")
    data object Profile : Screen("profile")

    // Tool detail screens
    data object Network : Screen("network")
    data object Codec : Screen("codec")
    data object DataWorkshop : Screen("data_workshop")
    data object RegexLab : Screen("regex_lab")
    data object ApiTester : Screen("api_tester")
    data object DesignTools : Screen("design_tools")
    data object CodeGit : Screen("code_git")
    data object QrTools : Screen("qr_tools")
}
