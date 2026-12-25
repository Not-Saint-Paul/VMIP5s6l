package lab1.application.rule

import lab1.application.DenyReason
import lab1.domain.model.Action

internal object ParseActionRule : AccessRule {
    private val actionsByName = Action.entries.associateBy { it.name.lowercase() }

    override fun check(context: AccessContext): DenyReason? {
        val action = actionsByName[context.request.action.lowercase()]
            ?: return DenyReason.UNKNOWN_ACTION
        context.action = action
        return null
    }
}
