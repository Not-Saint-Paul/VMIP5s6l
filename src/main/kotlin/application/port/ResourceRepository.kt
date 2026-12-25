package lab1.application.port

import lab1.domain.model.Resource
import lab1.domain.model.ResourcePath

fun interface ResourceRepository {
    /** Возвращает непустую цепочку от корня до ресурса или null, если отсутствует любое звено. */
    fun findChain(path: ResourcePath): List<Resource>?
}
