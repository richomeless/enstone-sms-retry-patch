package app.enstone.patches.smsforwarder

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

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
