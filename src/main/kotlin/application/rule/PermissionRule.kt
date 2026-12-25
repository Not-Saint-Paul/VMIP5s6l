package lab1.application.rule

import lab1.application.DenyReason
import lab1.domain.service.PermissionResolver

internal object PermissionRule : AccessRule {
    override fun check(context: AccessContext): DenyReason? {
        val permissions = PermissionResolver.resolve(context.request.login, context.resources)
        return if (permissions.allows(context.action)) null else DenyReason.NO_ACCESS
    }
}
