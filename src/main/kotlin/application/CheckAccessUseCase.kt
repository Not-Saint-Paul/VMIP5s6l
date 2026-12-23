package lab1.application

import lab1.application.port.PasswordVerifier
import lab1.application.port.ResourceRepository
import lab1.application.port.UserRepository
import lab1.application.rule.AccessContext
import lab1.application.rule.AccessRule
import lab1.application.rule.AuthenticateRule
import lab1.application.rule.ParseActionRule
import lab1.application.rule.PermissionRule
import lab1.application.rule.ResourceExistsRule
import lab1.application.rule.ValidateRequestRule
import lab1.application.rule.VolumeLimitRule

class CheckAccessUseCase private constructor(private val rules: List<AccessRule>) {
    constructor(
        users: UserRepository,
        resources: ResourceRepository,
        passwords: PasswordVerifier
    ) : this(listOf(
        ValidateRequestRule,
        ParseActionRule,
        AuthenticateRule(users, passwords),
        ResourceExistsRule(resources),
        PermissionRule,
        VolumeLimitRule
    ))

    fun execute(request: AccessRequest): AccessResult {
        val context = AccessContext(request)
        for (rule in rules) {
            val reason = rule.check(context)
            if (reason != null) return AccessResult.Denied(reason)
        }
        return AccessResult.Granted
    }
}
