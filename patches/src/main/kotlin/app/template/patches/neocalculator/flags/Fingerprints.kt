package app.template.patches.neocalculator.flags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal

/**
 * The number of the feature flag for the button that clears the history.
 */
internal const val CLEAR_HISTORY_FEATURE_FLAG = 45410207L

/**
 * Creates the history screen, and adds the clear button if its feature flag is on.
 *
 * Technique: feature flags. Large apps have unfinished or slowly released features that are turned on by a server.
 * The code usually looks like this, where the number belongs to one feature:
 *
 *     const-wide/32 v0, 0x2b4e79f
 *     const/4 v2, 0x0
 *     invoke-virtual { p2, v0, v1, v2 }, Ld2;->a(JI)Z
 *     move-result p2
 *     if-eqz p2, :disabled
 *
 * The number usually stays the same for as long as the feature exists. To find out what a flag does, turn it on or
 * off and look at what changes in the app.
 */
internal object ClearHistoryFeatureFlagFingerprint : Fingerprint(
    filters = listOf(
        literal(CLEAR_HISTORY_FEATURE_FLAG)
    )
)
