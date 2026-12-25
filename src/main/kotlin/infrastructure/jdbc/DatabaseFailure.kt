package lab1.infrastructure.jdbc

import java.sql.SQLException

sealed class DatabaseFailure(cause: SQLException) : RuntimeException(cause) {
    class Connection(cause: SQLException) : DatabaseFailure(cause)
    class Query(cause: SQLException) : DatabaseFailure(cause)
}
