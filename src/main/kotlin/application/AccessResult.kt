package lab1.application

sealed class AccessResult {
    object Granted : AccessResult()
    data class Denied(val reason: DenyReason) : AccessResult()
}
