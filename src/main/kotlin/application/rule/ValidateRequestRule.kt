package lab1.application.rule

import lab1.application.DenyReason
import lab1.domain.model.ResourcePath

internal object ValidateRequestRule : AccessRule {
    override fun check(context: AccessContext): DenyReason? {
        val request = context.request
        val path = ResourcePath.parse(request.resource) ?: return DenyReason.BAD_FORMAT
        if (request.volume < 0) return DenyReason.BAD_FORMAT
        context.path = path
        return null
    }
}
