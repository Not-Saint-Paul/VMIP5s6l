package lab1.infrastructure.jdbc

import lab1.application.port.UserRepository
import lab1.domain.model.User

class JdbcUserRepository(private val session: JdbcReadSession) : UserRepository {
    override fun findByLogin(login: String): User? = session.read { connection ->
        connection.prepareStatement(
            "SELECT login, salt_hex, password_hash_hex FROM app_user WHERE login = ?"
        ).use { statement ->
            statement.setString(1, login)
            statement.executeQuery().use { rows ->
                if (rows.next()) {
                    User(rows.getString("login"), rows.getString("salt_hex"), rows.getString("password_hash_hex"))
                } else {
                    null
                }
            }
        }
    }
}
