package lab1.application.rule

import lab1.application.DenyReason

internal object VolumeLimitRule : AccessRule {
    override fun check(context: AccessContext): DenyReason? =
        if (context.request.volume > context.resources.last().maxVolume) {
            DenyReason.VOLUME_EXCEEDED
        } else {
            null
        }
}
