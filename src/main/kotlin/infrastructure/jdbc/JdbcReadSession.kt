package lab1.infrastructure.jdbc

import java.sql.Connection
import java.sql.SQLException

class JdbcReadSession(private val open: () -> Connection) : AutoCloseable {
    private var active: Connection? = null

    internal fun <T> read(query: (Connection) -> T): T {
        val connection = active ?: connect()
        return try {
            query(connection)
        } catch (problem: SQLException) {
            throw DatabaseFailure.Query(problem)
        }
    }

    private fun connect(): Connection {
        try {
            val connection = open()
            active = connection
            connection.transactionIsolation = Connection.TRANSACTION_REPEATABLE_READ
            connection.autoCommit = false
            return connection
        } catch (problem: SQLException) {
            throw DatabaseFailure.Connection(problem)
        }
    }

    override fun close() {
        val connection = active ?: return
        active = null
        try {
            connection.use { it.rollback() }
        } catch (problem: SQLException) {
            throw DatabaseFailure.Query(problem)
        }
    }
}
