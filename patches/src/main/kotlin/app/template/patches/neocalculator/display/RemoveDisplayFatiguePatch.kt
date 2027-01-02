package app.template.patches.neocalculator.display

import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findRegisterSource
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

/**
 * The display gets tired of calculating. After a few calculations it fades, shrinks and hangs crooked.
 *
 * Technique: finding what sets a value, by starting at the code that uses it.
 *
 * Three methods of the app return how faded, small and crooked the display is. They are identical after obfuscation,
 * so no fingerprint can tell them apart. Looking for a call near something unique, as RemoveTrialBannerPatch does,
 * does not help either, because all three are called in the same place:
 *
 *     if-eqz v0, :tired
 *     const/4 v0, 0x0
 *     move v1, v4
 *     goto :show
 *     :tired
 *     invoke-virtual { v2 }, Le2;->a()F
 *     move-result v4
 *     invoke-virtual { v2 }, Le2;->b()F
 *     move-result v0
 *     invoke-virtual { v2 }, Le2;->c()F
 *     move-result v1
 *     move v7, v4
 *     move v4, v0
 *     move v0, v1
 *     move v1, v7
 *     :show
 *     invoke-virtual { p0, v0 }, Landroid/view/View;->setRotation(F)V
 *     invoke-virtual { p0, v4 }, Landroid/view/View;->setScaleX(F)V
 *     invoke-virtual { p0, v4 }, Landroid/view/View;->setScaleY(F)V
 *     invoke-virtual { p0, v1 }, Landroid/view/View;->setAlpha(F)V
 *
 * What is different is how the app uses each value, and the names of Android methods are never obfuscated.
 * The method to find for setRotation() is the one that returns the value of v0.
 *
 * Do not search backwards for the last call that has its result in v0. That is b(), but the correct method is c(),
 * because the compiler moved the values to other registers after the calls. It can also do this in a different way
 * in the next app version. findRegisterSource() follows the value through all moves, jumps and branches,
 * and does not depend on the order of the instructions.
 *
 * findRegisterUse() is the opposite. It starts where a value is set, such as the number of a feature flag,
 * and finds what uses it.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md#-findregistersource-and-findregisteruse
 */
@Suppress("unused")
val removeDisplayFatiguePatch = patch(
    name = "Remove display fatigue",
    description = "Stops the display from fading, shrinking and hanging crooked after a few calculations."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    execute {
        ShowDisplayFatigueFingerprint.let {
            val (setRotation, setScale, setAlpha) = it.instructionMatches

            // Each call, and the value to use for a display that is not tired.
            listOf(
                setRotation to 0f,
                setScale to 1f,
                setAlpha to 1f
            ).forEach { (call, value) ->
                // The first register is the display, and the second is the value.
                val valueRegister = call.instruction.registersUsed[1]

                // The filter is the same as in a fingerprint, and declares what to find. Here it also ignores the
                // other branch. An error is always shown perfectly, with a fixed number instead of a method call.
                //
                // If the value can come from two different methods then this fails, instead of using one of them.
                val fatigueCall = it.method.findRegisterSource(
                    call.index,
                    valueRegister,
                    methodCall(returnType = "F")
                )

                // Change the method and not only the value here, because the converter also uses one of the methods.
                fatigueCall.getMethodCalled().returnEarly(value)
            }
        }
    }
}
