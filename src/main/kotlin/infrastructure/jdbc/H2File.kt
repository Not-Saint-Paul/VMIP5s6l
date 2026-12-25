package lab1.infrastructure.jdbc

import java.nio.file.InvalidPathException
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException

class H2File(private val path: String) {
    fun connect(): Connection {
        if (path.isBlank()) throw SQLException("Invalid database path")
        val absolutePath = try {
            Path.of(path).toAbsolutePath().normalize()
        } catch (problem: InvalidPathException) {
            throw SQLException("Invalid database path", problem)
        }
        if (';' in absolutePath.toString()) throw SQLException("Invalid database path")
        val url = "jdbc:h2:file:$absolutePath;IFEXISTS=TRUE;ACCESS_MODE_DATA=r"
        return DriverManager.getConnection(url, "sa", "")
    }
}
