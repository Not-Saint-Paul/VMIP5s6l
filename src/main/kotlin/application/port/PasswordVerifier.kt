package lab1.application.port

import lab1.domain.model.User

fun interface PasswordVerifier {
    fun verify(password: String, user: User): Boolean
}
