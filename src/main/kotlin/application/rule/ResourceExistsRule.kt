package lab1.application.rule

import lab1.application.DenyReason
import lab1.application.port.ResourceRepository

internal class ResourceExistsRule(private val resources: ResourceRepository) : AccessRule {
    override fun check(context: AccessContext): DenyReason? {
        context.resources = resources.findChain(context.path) ?: return DenyReason.NO_RESOURCE
        return null
    }
}
