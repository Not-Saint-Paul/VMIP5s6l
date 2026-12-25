package lab1.application

class AccessRequest(
    val login: String,
    val password: String,
    val action: String,
    val resource: String,
    val volume: Int
)
