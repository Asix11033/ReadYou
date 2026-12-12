package me.ash.reader.ui.motion

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.IntOffset
import me.ash.reader.infrastructure.preference.PageTransitionPreference

/**
 * One page-motion setting shared by navigation, article-list filter changes, list/detail panes and
 * article-to-article switches. [PageMotionDirection.Forward] and [PageMotionDirection.Backward]
 * refer to stack direction; [PageMotionDirection.Upward] and [PageMotionDirection.Downward]
 * preserve the reader's article order.
 */
enum class PageMotionDirection { Forward, Backward, Upward, Downward }

private const val SHARED_AXIS_OFFSET = 0.10f
private const val EXPRESSIVE_OFFSET = 0.20f

private const val SHARED_AXIS_DURATION = 300
private const val EXPRESSIVE_EXIT = 150
private const val FADE_THROUGH_EXIT = 90
private const val FADE_DURATION = 180

private fun PageMotionDirection.signedOffset(): Int =
    when (this) {
        PageMotionDirection.Forward, PageMotionDirection.Upward -> 1
        PageMotionDirection.Backward, PageMotionDirection.Downward -> -1
    }

fun PageTransitionPreference.horizontalPageMotion(): Boolean =
    this == PageTransitionPreference.SharedAxis || this == PageTransitionPreference.Expressive

private fun sharedAxis(
    direction: PageMotionDirection,
    horizontal: Boolean,
): ContentTransform {
    val sign = direction.signedOffset()
    return if (horizontal) {
        materialSharedAxisXIn(
            initialOffsetX = { (it * SHARED_AXIS_OFFSET * sign).toInt() }
        ) togetherWith
            materialSharedAxisXOut(
                targetOffsetX = { -(it * SHARED_AXIS_OFFSET * sign).toInt() }
            )
    } else {
        materialSharedAxisYIn(
            initialOffsetY = { (it * SHARED_AXIS_OFFSET * sign).toInt() }
        ) togetherWith
            materialSharedAxisYOut(
                targetOffsetY = { -(it * SHARED_AXIS_OFFSET * sign).toInt() }
            )
    }
}

private fun expressive(
    direction: PageMotionDirection,
    horizontal: Boolean,
): ContentTransform {
    val sign = direction.signedOffset()
    val enter: EnterTransition =
        if (horizontal) {
            slideInHorizontally(
                initialOffsetX = { (it * EXPRESSIVE_OFFSET * sign).toInt() },
                animationSpec = tween(SHARED_AXIS_DURATION, easing = EmphasizedDecelerate),
            )
        } else {
            slideInVertically(
                initialOffsetY = { (it * EXPRESSIVE_OFFSET * sign).toInt() },
                animationSpec = tween(SHARED_AXIS_DURATION, easing = EmphasizedDecelerate),
            )
        }
    val exit: ExitTransition =
        if (horizontal) {
            slideOutHorizontally(
                targetOffsetX = { -(it * EXPRESSIVE_OFFSET * sign).toInt() },
                animationSpec = tween(EXPRESSIVE_EXIT, easing = EmphasizedAccelerate),
            )
        } else {
            slideOutVertically(
                targetOffsetY = { -(it * EXPRESSIVE_OFFSET * sign).toInt() },
                animationSpec = tween(EXPRESSIVE_EXIT, easing = EmphasizedAccelerate),
            )
        }
    return (enter +
        fadeIn(
            tween(
                delayMillis = EXPRESSIVE_EXIT,
                durationMillis = EXPRESSIVE_EXIT * 2,
                easing = LinearOutSlowInEasing,
            )
        )) togetherWith
        (exit + fadeOut(tween(EXPRESSIVE_EXIT, easing = FastOutLinearInEasing)))
}

private fun fadeThrough(): ContentTransform =
    (fadeIn(
        tween(
            delayMillis = FADE_THROUGH_EXIT,
            durationMillis = FADE_THROUGH_EXIT * 2,
            easing = LinearOutSlowInEasing,
        )
    ) + scaleIn(initialScale = 0.92f, animationSpec = tween(SHARED_AXIS_DURATION))) togetherWith
        (fadeOut(tween(FADE_THROUGH_EXIT, easing = FastOutLinearInEasing)) +
            scaleOut(targetScale = 1.02f, animationSpec = tween(SHARED_AXIS_DURATION)))

private fun fade(): ContentTransform =
    fadeIn(tween(FADE_DURATION)) togetherWith fadeOut(tween(FADE_DURATION))

private fun none(): ContentTransform = EnterTransition.None togetherWith ExitTransition.None

/** The original, soft spring motion used when switching articles in the reader. */
private fun originalReaderSpring(direction: PageMotionDirection): ContentTransform {
    val sign = direction.signedOffset()
    val exit = 100
    val enter = exit * 2
    return (slideInVertically(
        initialOffsetY = { (it * EXPRESSIVE_OFFSET * sign).toInt() },
        animationSpec =
            spring(
                dampingRatio = .9f,
                stiffness = Spring.StiffnessLow,
                visibilityThreshold = IntOffset.VisibilityThreshold,
            ),
    ) +
        fadeIn(
            tween(
                delayMillis = exit,
                durationMillis = enter,
                easing = LinearOutSlowInEasing,
            )
        )) togetherWith
        (slideOutVertically(
            targetOffsetY = { (it * -EXPRESSIVE_OFFSET * sign).toInt() },
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow,
                    visibilityThreshold = IntOffset.VisibilityThreshold,
                ),
        ) + fadeOut(tween(durationMillis = exit, easing = FastOutLinearInEasing)))
}

/** Returns the configured page switch motion for the given navigation direction. */
fun PageTransitionPreference.pageMotion(
    direction: PageMotionDirection,
): ContentTransform = pageMotion(direction, horizontalPageMotion(), false)

/** Returns the configured motion with an explicit axis and reader-spring compatibility. */
fun PageTransitionPreference.pageMotion(
    direction: PageMotionDirection,
    horizontal: Boolean,
    preserveReaderSpring: Boolean = false,
): ContentTransform =
    when (this) {
        PageTransitionPreference.SharedAxis ->
            if (preserveReaderSpring) originalReaderSpring(direction)
            else sharedAxis(direction, horizontal)
        PageTransitionPreference.Expressive -> expressive(direction, horizontal)
        PageTransitionPreference.Vertical -> sharedAxis(direction, horizontal = false)
        PageTransitionPreference.FadeThrough -> fadeThrough()
        PageTransitionPreference.Fade -> fade()
        PageTransitionPreference.None -> none()
    }

/**
 * Article-list filter changes originally used the Material 3 expressive helpers, while feed/group
 * changes used the Y-axis helper. Keep that default exactly; other styles use [pageMotion].
 */
@Composable
fun PageTransitionPreference.flowPageMotion(
    direction: PageMotionDirection,
): ContentTransform =
    if (this == PageTransitionPreference.SharedAxis) {
        when (direction) {
            PageMotionDirection.Forward -> sharedXAxisTransitionSlow(Direction.Forward)
            PageMotionDirection.Backward -> sharedXAxisTransitionSlow(Direction.Backward)
            PageMotionDirection.Upward -> sharedYAxisTransitionExpressive(Direction.Forward)
            PageMotionDirection.Downward -> sharedYAxisTransitionExpressive(Direction.Backward)
        }
    } else {
        pageMotion(
            direction = direction,
            horizontal =
                direction != PageMotionDirection.Upward &&
                    direction != PageMotionDirection.Downward &&
                    horizontalPageMotion(),
        )
    }

