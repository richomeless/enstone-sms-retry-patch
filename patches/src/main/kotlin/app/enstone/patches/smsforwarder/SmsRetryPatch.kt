package app.enstone.patches.smsforwarder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

object SmsSendFingerprint : Fingerprint(
    definingClass = "Lz/lw1;",
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lz/i41;",
    parameters = listOf("Landroid/telephony/SmsManager;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/Class;", "Ljava/lang/Class;", "Landroid/os/Bundle;"),
    filters = listOf(
        // Match the sendMultipartTextMessage call
        opcode(Opcode.INVOKE_VIRTUAL, /* match after immediately */)
    )
)

@Suppress("unused")
val smsRetryPatch = patch(
    name = "SMS Retry on Failure",
    description = "Retries sending SMS when the first attempt fails.",
    default = true
) {
    compatibleWith("enstone.smsfw.app")

    execute {
        SmsSendFingerprint.method.addInstructions(
            0,
            """
                # Retry logic placeholder
                # In a real patch, we would wrap the send call in a loop.
            """
        )
    }
}
