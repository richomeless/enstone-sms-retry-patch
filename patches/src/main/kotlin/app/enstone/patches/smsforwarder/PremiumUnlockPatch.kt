package app.enstone.patches.smsforwarder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

object ProCheckFingerprint : Fingerprint(
    definingClass = "Lz/cg1;",
    name = "f",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("I"),
    filters = listOf(
        // Match: const/4 v0, 0x1
        opcode(Opcode.CONST_4),
        // Match: if-eqz p0, :cond_0
        opcode(Opcode.IF_EQZ, MatchAfterImmediately())
    )
)

@Suppress("unused")
val proCheckAlwaysTruePatch = patch(
    name = "Pro Check Always True",
    description = "Makes the pro version check always return true.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ENSTONE_SMS_FORWARDER)

    execute {
        // Replace the entire method to always return true (1)
        ProCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
    }
}
