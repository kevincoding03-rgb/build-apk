package com.cyberkit.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.navigation.NavBackStackEntry

private val CyberEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val TabEase = FastOutSlowInEasing

private const val TabDuration = 260
private const val DetailDuration = 340
private const val PopDuration = 300

private val tabRoutes = setOf(
    Screen.Home.route,
    Screen.Tools.route,
    Screen.SystemProbe.route,
    Screen.Profile.route
)

private fun isTab(route: String?): Boolean = route != null && route in tabRoutes

/** Bottom-tab: soft fade + micro scale */
private fun tabEnter(): EnterTransition =
    fadeIn(animationSpec = tween(TabDuration, easing = TabEase)) +
        scaleIn(
            animationSpec = tween(TabDuration, easing = TabEase),
            initialScale = 0.97f
        )

private fun tabExit(): ExitTransition =
    fadeOut(animationSpec = tween(TabDuration, easing = TabEase)) +
        scaleOut(
            animationSpec = tween(TabDuration, easing = TabEase),
            targetScale = 1.02f
        )

/** Tool detail: slide + fade + slight scale (cyber feel) */
private fun detailEnter(): EnterTransition =
    slideInHorizontally(
        animationSpec = tween(DetailDuration, easing = CyberEase),
        initialOffsetX = { full -> (full * 0.18f).toInt() }
    ) +
        fadeIn(animationSpec = tween(DetailDuration, easing = CyberEase)) +
        scaleIn(
            animationSpec = tween(DetailDuration, easing = CyberEase),
            initialScale = 0.94f
        )

private fun detailExit(): ExitTransition =
    slideOutHorizontally(
        animationSpec = tween(DetailDuration, easing = CyberEase),
        targetOffsetX = { full -> -(full * 0.08f).toInt() }
    ) +
        fadeOut(animationSpec = tween(DetailDuration / 2, easing = TabEase)) +
        scaleOut(
            animationSpec = tween(DetailDuration, easing = CyberEase),
            targetScale = 0.98f
        )

private fun detailPopEnter(): EnterTransition =
    slideInHorizontally(
        animationSpec = tween(PopDuration, easing = CyberEase),
        initialOffsetX = { full -> -(full * 0.08f).toInt() }
    ) +
        fadeIn(animationSpec = tween(PopDuration, easing = CyberEase)) +
        scaleIn(
            animationSpec = tween(PopDuration, easing = CyberEase),
            initialScale = 0.98f
        )

private fun detailPopExit(): ExitTransition =
    slideOutHorizontally(
        animationSpec = tween(PopDuration, easing = CyberEase),
        targetOffsetX = { full -> (full * 0.22f).toInt() }
    ) +
        fadeOut(animationSpec = tween(PopDuration, easing = TabEase)) +
        scaleOut(
            animationSpec = tween(PopDuration, easing = CyberEase),
            targetScale = 0.94f
        )

/** System probe special: rise from below slightly */
private fun probeEnter(): EnterTransition =
    slideInVertically(
        animationSpec = tween(DetailDuration, easing = CyberEase),
        initialOffsetY = { full -> (full * 0.06f).toInt() }
    ) +
        fadeIn(animationSpec = tween(DetailDuration, easing = CyberEase)) +
        scaleIn(
            animationSpec = tween(DetailDuration, easing = CyberEase),
            initialScale = 0.96f
        )

private fun probeExit(): ExitTransition =
    slideOutVertically(
        animationSpec = tween(TabDuration, easing = TabEase),
        targetOffsetY = { full -> -(full * 0.04f).toInt() }
    ) +
        fadeOut(animationSpec = tween(TabDuration, easing = TabEase))

fun AnimatedContentTransitionScope<NavBackStackEntry>.cyberEnterTransition(): EnterTransition {
    val from = initialState.destination.route
    val to = targetState.destination.route
    return when {
        isTab(from) && isTab(to) -> {
            if (to == Screen.SystemProbe.route) probeEnter() else tabEnter()
        }
        isTab(to) -> tabEnter()
        else -> detailEnter()
    }
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.cyberExitTransition(): ExitTransition {
    val from = initialState.destination.route
    val to = targetState.destination.route
    return when {
        isTab(from) && isTab(to) -> {
            if (from == Screen.SystemProbe.route) probeExit() else tabExit()
        }
        isTab(from) && !isTab(to) -> detailExit()
        else -> detailExit()
    }
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.cyberPopEnterTransition(): EnterTransition {
    val to = targetState.destination.route
    return if (isTab(to)) tabEnter() else detailPopEnter()
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.cyberPopExitTransition(): ExitTransition {
    val from = initialState.destination.route
    return if (isTab(from)) tabExit() else detailPopExit()
}
