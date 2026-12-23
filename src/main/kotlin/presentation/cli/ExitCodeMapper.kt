package lab1.presentation.cli

import lab1.application.AccessResult
import lab1.application.DenyReason

object ExitCodeMapper {
    const val HELP = 1
    const val DATABASE_CONNECTION_ERROR = 9
    const val DATABASE_QUERY_ERROR = 10
    const val INVALID_ARGUMENTS = 127

    fun toCode(result: AccessResult): Int = when (result) {
        AccessResult.Granted -> 0
        is AccessResult.Denied -> when (result.reason) {
            DenyReason.BAD_PASSWORD -> 2
            DenyReason.BAD_LOGIN -> 3
            DenyReason.UNKNOWN_ACTION -> 4
            DenyReason.NO_ACCESS -> 5
            DenyReason.NO_RESOURCE -> 6
            DenyReason.BAD_FORMAT -> 7
            DenyReason.VOLUME_EXCEEDED -> 8
        }
    }
}
