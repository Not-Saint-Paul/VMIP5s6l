package lab1.infrastructure.persistence

import lab1.application.port.UserRepository
import lab1.domain.model.User

class InMemoryUserRepository(users: List<User>) : UserRepository {
    private val byLogin = users.associateBy(User::login)

    override fun findByLogin(login: String): User? = byLogin[login]
}
