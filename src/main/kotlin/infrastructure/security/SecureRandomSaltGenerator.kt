package lab1.infrastructure.security

import java.security.SecureRandom

class SecureRandomSaltGenerator : SaltGenerator {
    private val random = SecureRandom()

    override fun generate(): ByteArray = ByteArray(16).also(random::nextBytes)
}
