package lab1.domain.service

import lab1.domain.model.Permission
import lab1.domain.model.Resource

object PermissionResolver {
    fun resolve(login: String, resources: List<Resource>): Permission =
        resources.fold(Permission()) { inherited, resource ->
            inherited.mergeWith(resource.permissionFor(login))
        }
}
