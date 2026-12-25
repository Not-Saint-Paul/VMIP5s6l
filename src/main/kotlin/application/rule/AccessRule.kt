package lab1.application.rule

import lab1.application.DenyReason

internal fun interface AccessRule {
    /** Возвращает причину отказа или null, если проверка пройдена. */
    fun check(context: AccessContext): DenyReason?
}
