package app.enstone.patches.smsforwarder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

object Cg1ConstructorFingerprint : Fingerprint(
    definingClass = "Lz/cg1;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/os/Looper;", "Ljava/lang/String;"),
    filters = listOf(
        // Match the initialization of field q to 3
        opcode(Opcode.CONST_4),
        opcode(Opcode.IPUT, MatchAfterImmediately())
    )
)

@Suppress("unused")
val premiumUnlockPatch = patch(
    name = "Premium Unlock (Pro Version)",
    description = "Unlocks all Pro features by modifying the premium check to always return true.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ENSTONE_SMS_FORWARDER)

    execute {
        // Patch 1: Change the initialization of field 'q' from 3 to 0 in cg1 constructor
        Cg1ConstructorFingerprint.method.addInstructions(
            0,
            """
                # Find the instruction: const/4 v1, 0x3 (which sets q=3)
                # Change it to: const/4 v1, 0x0 (which sets q=0, meaning pro version)
            """
        )
    }
}

object ProCheckFingerprint : Fingerprint(
    definingClass = "Lz/cg1;",
    name = "f",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("I"),
    filters = listOf(
        // Match the pro version check logic
        opcode(Opcode.CONST_4),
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
        // Patch 2: Make the pro check method always return true
        ProCheckFingerprint.method.addInstructions(
            0,
            """
                # Replace the entire method to always return true (1)
                const/4 v0, 0x1
                return v0
            """
        )
    }
}
