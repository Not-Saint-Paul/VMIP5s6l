package lab1.infrastructure

import lab1.infrastructure.security.SaltGenerator
import lab1.infrastructure.security.Sha256PasswordHasher
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class Sha256PasswordHasherTest {
    private val passwords = Sha256PasswordHasher(SaltGenerator { byteArrayOf(0x01, 0x2a, 0x3f) })

    @Test
    fun `creates a user whose stored password can be verified`() {
        val user = passwords.createUser("alice", "тестовый пароль")

        assertEquals("alice", user.login)
        assertEquals("012a3f", user.saltHex)
        assertTrue(passwords.verify("тестовый пароль", user))
    }

    @Test
    fun `rejects a password different from the one used to create the user`() {
        val user = passwords.createUser("alice", "sample")

        assertFalse(passwords.verify("different", user))
    }
}
