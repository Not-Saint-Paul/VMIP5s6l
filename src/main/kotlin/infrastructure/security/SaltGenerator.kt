package lab1.infrastructure.security

fun interface SaltGenerator {
    fun generate(): ByteArray
}
