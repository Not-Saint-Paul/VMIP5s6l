package lab1.application.port

import lab1.domain.model.User

fun interface PasswordHasher {
    fun createUser(login: String, password: String): User
}
