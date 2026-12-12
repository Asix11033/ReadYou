package me.ash.reader.ui.page.adaptive

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.PaneMotion
import androidx.compose.material3.adaptive.layout.PaneScaffoldMotionDataProvider
import androidx.compose.material3.adaptive.layout.PaneScaffoldRole
import androidx.compose.material3.adaptive.layout.calculateDefaultEnterTransition
import androidx.compose.material3.adaptive.layout.calculateDefaultExitTransition
import me.ash.reader.infrastructure.preference.PageTransitionPreference
import me.ash.reader.ui.motion.PageMotionDirection
import me.ash.reader.ui.motion.pageMotion

@ExperimentalMaterial3AdaptiveApi
internal fun <Role : PaneScaffoldRole> PaneScaffoldMotionDataProvider<Role>
    .calculateEnterTransition(role: Role, pageTransition: PageTransitionPreference): EnterTransition =
    when (this[role].motion) {
        PaneMotion.EnterFromRight ->
            pageTransition.pageMotion(PageMotionDirection.Forward).targetContentEnter
        PaneMotion.EnterFromLeft ->
            pageTransition.pageMotion(PageMotionDirection.Backward).targetContentEnter
        else -> calculateDefaultEnterTransition(role)
    }

@ExperimentalMaterial3AdaptiveApi
internal fun <Role : PaneScaffoldRole> PaneScaffoldMotionDataProvider<Role>.calculateExitTransition(
    role: Role,
    pageTransition: PageTransitionPreference,
): ExitTransition =
    when (this[role].motion) {
        PaneMotion.ExitToLeft ->
            pageTransition.pageMotion(PageMotionDirection.Forward).initialContentExit
        PaneMotion.ExitToRight ->
            pageTransition.pageMotion(PageMotionDirection.Backward).initialContentExit
        else -> calculateDefaultExitTransition(role)
    }
