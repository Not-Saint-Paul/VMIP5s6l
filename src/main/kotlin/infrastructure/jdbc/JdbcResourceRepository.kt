package lab1.infrastructure.jdbc

import java.sql.PreparedStatement
import java.sql.SQLException
import lab1.application.port.ResourceRepository
import lab1.domain.model.Action
import lab1.domain.model.Permission
import lab1.domain.model.Resource
import lab1.domain.model.ResourcePath

class JdbcResourceRepository(private val session: JdbcReadSession) : ResourceRepository {
    override fun findChain(path: ResourcePath): List<Resource>? = session.read { connection ->
        connection.prepareStatement(
            """
            SELECT r.parent_path, r.max_volume, p.user_login, p.action_name
            FROM access_resource r
            LEFT JOIN resource_permission p ON p.resource_path = r.resource_path
            WHERE r.resource_path = ?
            """.trimIndent()
        ).use { statement ->
            val chain = mutableListOf<Resource>()
            var parent: String? = null
            for (prefix in path.prefixes()) {
                val resource = loadResource(statement, prefix.value, parent) ?: return@read null
                chain.add(resource)
                parent = prefix.value
            }
            chain
        }
    }

    private fun loadResource(statement: PreparedStatement, path: String, expectedParent: String?): Resource? {
        statement.setString(1, path)
        return statement.executeQuery().use { rows ->
            if (!rows.next() || rows.getString("parent_path") != expectedParent) return null

            val maxVolume = rows.getInt("max_volume")
            val grants = mutableMapOf<String, MutableList<Action>>()
            do {
                val login = rows.getString("user_login") ?: continue
                val name = rows.getString("action_name")
                val action = Action.entries.firstOrNull { it.name == name }
                    ?: throw SQLException("Invalid action in resource_permission")
                grants.getOrPut(login) { mutableListOf() }.add(action)
            } while (rows.next())
            Resource(maxVolume, grants.mapValues { (_, actions) -> Permission(*actions.toTypedArray()) })
        }
    }
}
