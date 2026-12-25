package lab1.infrastructure.persistence

import lab1.application.port.ResourceRepository
import lab1.domain.model.Resource
import lab1.domain.model.ResourcePath

class InMemoryResourceRepository(resources: Map<ResourcePath, Resource>) : ResourceRepository {
    private val byPath = resources.toMap()

    override fun findChain(path: ResourcePath): List<Resource>? =
        path.prefixes().map { prefix -> byPath[prefix] ?: return null }
}
