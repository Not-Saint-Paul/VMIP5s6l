package lab1.domain.model

class Resource(
    val maxVolume: Int,
    private val permissions: Map<String, Permission> = emptyMap()
) {
    fun permissionFor(login: String): Permission = permissions[login] ?: Permission()
}
