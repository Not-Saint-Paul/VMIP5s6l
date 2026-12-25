package lab1.domain

import lab1.domain.model.Action
import lab1.domain.model.Permission
import lab1.domain.model.Resource
import lab1.domain.model.ResourcePath
import lab1.domain.service.PermissionResolver
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class AccessModelTest {
    @ParameterizedTest
    @ValueSource(strings = ["", ".A", "A.", "A..B", "A.B-C", "А", "ABCDEFGHIJKLMNOPQRSTU"])
    fun `rejects invalid paths`(value: String) {
        assertNull(ResourcePath.parse(value))
    }

    @Test
    fun `accepts legal characters and includes the path itself in prefixes`() {
        val path = requireNotNull(ResourcePath.parse("ABCDEFGHIJKLMNOPQRST.b_2.C"))
        assertEquals(
            listOf("ABCDEFGHIJKLMNOPQRST", "ABCDEFGHIJKLMNOPQRST.b_2", "ABCDEFGHIJKLMNOPQRST.b_2.C"),
            path.prefixes().map(ResourcePath::value)
        )
    }

    @Test
    fun `keeps the case of each path segment`() {
        val path = requireNotNull(ResourcePath.parse("Root.B_2.child"))

        assertEquals(listOf("Root", "Root.B_2", "Root.B_2.child"), path.prefixes().map(ResourcePath::value))
    }

    @Test
    fun `combines permissions without modifying either input`() {
        val parent = Permission(Action.READ)
        val child = Permission(Action.EXECUTE)
        val combined = parent.mergeWith(child)

        assertTrue(combined.allows(Action.READ))
        assertTrue(combined.allows(Action.EXECUTE))
        assertFalse(combined.allows(Action.WRITE))
        assertFalse(parent.allows(Action.EXECUTE))
        assertFalse(child.allows(Action.READ))
    }

    @Test
    fun `resolves inherited permissions only for the requested login`() {
        val root = Resource(100, mapOf("alice" to Permission(Action.READ)))
        val leaf = Resource(10, mapOf("bob" to Permission(Action.WRITE)))
        val permission = PermissionResolver.resolve("alice", listOf(root, leaf))

        assertTrue(permission.allows(Action.READ))
        assertFalse(permission.allows(Action.WRITE))
        assertFalse(PermissionResolver.resolve("carol", listOf(root, leaf)).allows(Action.READ))
    }
}
