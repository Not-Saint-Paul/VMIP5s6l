package lab1.domain.model

class Permission private constructor(private val allowedActions: Set<Action>) {
    constructor(vararg actions: Action) : this(actions.toSet())

    fun allows(action: Action): Boolean = action in allowedActions

    fun mergeWith(other: Permission): Permission =
        Permission(allowedActions + other.allowedActions)
}
