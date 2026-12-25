package lab1.infrastructure

import lab1.domain.model.Resource
import lab1.domain.model.ResourcePath
import lab1.infrastructure.persistence.InMemoryResourceRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class InMemoryResourceRepositoryTest {
    @Test
    fun `returns the root, intermediate parent and leaf in traversal order`() {
        val root = requireNotNull(ResourcePath.parse("A"))
        val parent = requireNotNull(ResourcePath.parse("A.B"))
        val leaf = requireNotNull(ResourcePath.parse("A.B.C"))
        val rootResource = Resource(100)
        val parentResource = Resource(50)
        val leafResource = Resource(10)
        val repository = InMemoryResourceRepository(
            mapOf(leaf to leafResource, root to rootResource, parent to parentResource)
        )

        assertEquals(listOf(rootResource, parentResource, leafResource), repository.findChain(leaf))
    }

    @Test
    fun `returns no chain when only the parent exists`() {
        val root = requireNotNull(ResourcePath.parse("A"))
        val leaf = requireNotNull(ResourcePath.parse("A.B"))
        val repository = InMemoryResourceRepository(mapOf(root to Resource(100)))

        assertNull(repository.findChain(leaf))
    }

    @Test
    fun `a stored leaf is inaccessible if a parent is missing`() {
        val root = requireNotNull(ResourcePath.parse("A"))
        val leaf = requireNotNull(ResourcePath.parse("A.B.C"))
        val resource = Resource(100)
        val repository = InMemoryResourceRepository(mapOf(root to resource, leaf to Resource(10)))

        assertEquals(listOf(resource), repository.findChain(root))
        assertNull(repository.findChain(leaf))
    }
}
