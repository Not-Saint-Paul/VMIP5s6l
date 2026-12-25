package lab1.presentation

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import lab1.application.CheckAccessUseCase
import lab1.application.port.PasswordVerifier
import lab1.application.port.ResourceRepository
import lab1.application.port.UserRepository
import lab1.presentation.cli.CliApplication
import lab1.presentation.cli.CliArgumentsParser
import lab1.presentation.cli.HelpPrinter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CliApplicationTest {
    @Test
    fun `prints help and returns code one before looking up users`() {
        val checkAccess = CheckAccessUseCase(
            UserRepository { error("Help must not query users") },
            ResourceRepository { error("Help must not query resources") },
            PasswordVerifier { _, _ -> error("Help must not verify credentials") }
        )
        val output = ByteArrayOutputStream()

        PrintStream(output, true, Charsets.UTF_8.name()).use { stream ->
            val cli = CliApplication(CliArgumentsParser(), HelpPrinter(stream), checkAccess)

            assertEquals(1, cli.execute(arrayOf("--help")))
        }
        assertTrue(output.toString(Charsets.UTF_8.name()).contains("--volume"))
    }
}
