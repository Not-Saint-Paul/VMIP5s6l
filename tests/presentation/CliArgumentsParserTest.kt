package lab1.presentation

import lab1.presentation.cli.CliArgumentsParser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class CliArgumentsParserTest {
    private val parser = CliArgumentsParser()

    @Test
    fun `reads short and long options into an access request`() {
        val args = arrayOf("--login", "alice", "-p", "demo", "--action", "write", "-r", "A.B", "--volume", "10")

        val request = requireNotNull(parser.parse(args))

        assertEquals("alice", request.login)
        assertEquals("demo", request.password)
        assertEquals("write", request.action)
        assertEquals("A.B", request.resource)
        assertEquals(10, request.volume)
    }

    @Test
    fun `returns no request when a required option was omitted`() {
        val args = arrayOf("-l", "alice", "-p", "demo", "-a", "read", "-r", "A")

        assertNull(parser.parse(args))
    }
}
