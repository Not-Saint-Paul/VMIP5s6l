package lab1.presentation

import lab1.application.AccessResult
import lab1.application.DenyReason
import lab1.presentation.cli.ExitCodeMapper
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class ExitCodeMapperTest {
    @Test
    fun `keeps success and help exit codes`() {
        assertEquals(0, ExitCodeMapper.toCode(AccessResult.Granted))
        assertEquals(1, ExitCodeMapper.HELP)
    }

    @ParameterizedTest
    @CsvSource(
        "BAD_PASSWORD, 2", "BAD_LOGIN, 3", "UNKNOWN_ACTION, 4", "NO_ACCESS, 5",
        "NO_RESOURCE, 6", "BAD_FORMAT, 7", "VOLUME_EXCEEDED, 8"
    )
    fun `keeps denial exit codes`(reason: DenyReason, code: Int) {
        assertEquals(code, ExitCodeMapper.toCode(AccessResult.Denied(reason)))
    }
}
