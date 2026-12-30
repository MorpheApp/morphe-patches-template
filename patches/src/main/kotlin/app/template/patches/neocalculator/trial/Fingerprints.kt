package app.template.patches.neocalculator.trial

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchBeforeWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

/**
 * Creates the calculator screen, and shows the trial banner if the app is a trial version.
 *
 * Technique: finding a method by the code that calls it.
 *
 * The method to change is Edition.isTrial(), and no fingerprint can find it. The class has three methods, and
 * after obfuscation the only difference is the name of the field, which changes with each app version:
 *
 *     public final a()Z                      public final b()Z                      public final c()Z
 *         iget-boolean p0, p0, Lz3;->c:Z         iget-boolean p0, p0, Lz3;->b:Z         iget-boolean p0, p0, Lz3;->a:Z
 *         return p0                              return p0                              return p0
 *
 * A classFingerprint does not help either, because it finds the class but not which of the three methods it is.
 * Do not use the position of the method in the class. A dex file sorts methods by name, and the names change.
 *
 * But the code that calls the method is easy to find. In the source code it is:
 *
 *     if (edition.isTrial()) findViewById(R.id.trial_notice).visibility = View.VISIBLE
 *
 * Match something unique near the call, and then the call itself. The patch then uses getMethodCalled()
 * to get the method that is called.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-instruction-locations-and-matching-before
 */
internal object ShowTrialBannerFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        // Only this method uses the id.
        resourceLiteral(ResourceType.ID, "trial_notice"),
        // The call is a few instructions before the id. Do not declare the class or name, because they are obfuscated.
        //
        // Always limit the distance. This method also calls other methods that return a boolean, such as the one
        // that checks for Neo+. Without a limit, an app update that moves the call can match the wrong method,
        // and then the patch changes something else without any error.
        methodCall(
            returnType = "Z",
            parameters = listOf(),
            location = MatchBeforeWithin(5)
        )
    )
)
