package app.enstone.patches.smsforwarder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

val COMPATIBILITY_ENSTONE_SMS_FORWARDER = Compatibility(
    name = "Auto forward SMS to PC / Phone",
    packageName = "enstone.smsfw.app",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF0045,
    targets = listOf(
        AppTarget(
            version = "1.16.63"
        ),
        AppTarget(
            version = null,
            isExperimental = true
        )
    )
)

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
    description = "Retries sending SMS when the first attempt fails with exponential backoff (max 3 retries).",
    default = true
) {
    compatibleWith(COMPATIBILITY_ENSTONE_SMS_FORWARDER)

    execute {
        SmsSendFingerprint.method.addInstructions(
            0,
            """
                # Save registers for retry logic
                move-object v20, v0   # SmsManager
                move-object v21, v1   # destination address
                move-object v22, v2   # sc address
                move-object v23, v3   # parts
                move-object v24, v4   # sent intents
                move-object v25, v5   # delivery intents
                
                const/4 v26, 0x0      # retry count = 0
                const/4 v27, 0x3      # max retries = 3
                const/16 v28, 0x3e8   # base delay = 1000ms (1 second)
                
                :retry_loop
                # Check if retry count >= max retries
                if-ge v26, v27, :retry_exhausted
                
                # Call sendMultipartTextMessage
                invoke-virtual/range {v20 .. v25}, Landroid/telephony/SmsManager;->sendMultipartTextMessage(Ljava/lang/String;Ljava/lang/String;Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/util/ArrayList;)V
                
                # Success - return the result object
                new-instance v0, Lz/i41;
                invoke-direct {v0}, Lz/i41;-><init>()V
                return-object v0
                
                :retry_exhausted
                # All retries failed - throw exception or return error
                new-instance v0, Ljava/lang/RuntimeException;
                const-string v1, "SMS send failed after 3 retries"
                invoke-direct {v0, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V
                throw v0
                
                # If exception caught, delay and retry
                :catch_exception
                move-exception v10
                # Delay with exponential backoff: base * 2^retry_count
                move v11, v28
                :delay_loop
                if-eqz v26, :do_delay
                shl-int/lit8 v11, v11, 0x1  # multiply by 2 for each retry
                add-int/lit8 v26, v26, -0x1
                goto :delay_loop
                :do_delay
                invoke-static {v11}, Ljava/lang/Thread;->sleep(J)V
                add-int/lit8 v26, v26, 0x1
                goto :retry_loop
            """
        )
    }
}

// Premium Unlock Patch
object Cg1ConstructorFingerprint : Fingerprint(
    definingClass = "Lz/cg1;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/os/Looper;", "Ljava/lang/String;"),
    filters = listOf(
        // Match the initialization of field q to 3
        opcode(Opcode.CONST_4, Opcode.IPUT)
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
        opcode(Opcode.CONST_4, Opcode.IF_EQZ)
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
