package me.ash.reader.infrastructure.preference

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.res.stringResource
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import me.ash.reader.R
import me.ash.reader.ui.ext.DataStoreKey
import me.ash.reader.ui.ext.DataStoreKey.Companion.pageTransition
import me.ash.reader.ui.ext.dataStore
import me.ash.reader.ui.ext.put

val LocalPageTransition = compositionLocalOf { PageTransitionPreference.default }

sealed class PageTransitionPreference(val value: Int) : Preference() {
    /** The motion currently used by each page transition. */
    object SharedAxis : PageTransitionPreference(0)
    object Expressive : PageTransitionPreference(1)
    object Vertical : PageTransitionPreference(2)
    object FadeThrough : PageTransitionPreference(3)
    object Fade : PageTransitionPreference(4)
    object None : PageTransitionPreference(5)

    override fun put(context: Context, scope: CoroutineScope) {
        scope.launch { context.dataStore.put(pageTransition, value) }
    }

    @Composable
    fun description(): String =
        when (this) {
            SharedAxis -> stringResource(R.string.page_transition_shared_axis)
            Expressive -> stringResource(R.string.page_transition_expressive)
            Vertical -> stringResource(R.string.page_transition_vertical)
            FadeThrough -> stringResource(R.string.page_transition_fade_through)
            Fade -> stringResource(R.string.page_transition_fade)
            None -> stringResource(R.string.page_transition_none)
        }

    companion object {
        val default: PageTransitionPreference = SharedAxis
        val values = listOf(SharedAxis, Expressive, Vertical, FadeThrough, Fade, None)

        fun fromPreferences(preferences: Preferences) =
            when (preferences[DataStoreKey.keys[pageTransition]?.key as Preferences.Key<Int>]) {
                0 -> SharedAxis
                1 -> Expressive
                2 -> Vertical
                3 -> FadeThrough
                4 -> Fade
                5 -> None
                else -> default
            }
    }
}
