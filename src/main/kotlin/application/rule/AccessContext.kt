package lab1.application.rule

import lab1.application.AccessRequest
import lab1.domain.model.Action
import lab1.domain.model.Resource
import lab1.domain.model.ResourcePath

internal class AccessContext(val request: AccessRequest) {
    lateinit var path: ResourcePath
    lateinit var action: Action
    lateinit var resources: List<Resource>
}
