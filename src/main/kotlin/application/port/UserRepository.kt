package lab1.application.port

import lab1.domain.model.User

fun interface UserRepository {
    /** Ищет пользователя по точному совпадению логина. */
    fun findByLogin(login: String): User?
}
