package lab1.application

import lab1.application.port.PasswordVerifier
import lab1.application.port.ResourceRepository
import lab1.application.port.UserRepository
import lab1.domain.model.Action
import lab1.domain.model.Permission
import lab1.domain.model.Resource
import lab1.domain.model.User
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CheckAccessUseCaseTest {
    private val useCase = CheckAccessUseCase(
        UserRepository { login -> if (login == "alice") User(login, "", "") else null },
        ResourceRepository { path ->
            if (path.value == "A.B") {
                listOf(Resource(100, mapOf("alice" to Permission(Action.READ))), Resource(10))
            } else {
                null
            }
        },
        PasswordVerifier { password, _ -> password == "demo" }
    )

    @Test
    fun `grants access at the exact leaf limit`() {
        assertEquals(AccessResult.Granted, useCase.execute(request(action = "READ", volume = 10)))
    }

    @Test
    fun `rejects invalid format before interpreting the action`() {
        assertDenied(DenyReason.BAD_FORMAT, request(action = "fly", resource = "A..B"))
        assertDenied(DenyReason.BAD_FORMAT, request(action = "fly", volume = -1))
    }

    @Test
    fun `rejects unknown action before looking up the user`() {
        assertDenied(DenyReason.UNKNOWN_ACTION, request(login = "unknown", action = "fly"))
    }

    @Test
    fun `checks the login before the password`() {
        assertDenied(DenyReason.BAD_LOGIN, request(login = "unknown", password = "wrong"))
    }

    @Test
    fun `checks the password before looking up the resource`() {
        assertDenied(DenyReason.BAD_PASSWORD, request(password = "wrong", resource = "X"))
    }

    @Test
    fun `rejects a missing resource`() {
        assertDenied(DenyReason.NO_RESOURCE, request(resource = "X"))
    }

    @Test
    fun `checks permission before the volume limit`() {
        assertDenied(DenyReason.NO_ACCESS, request(action = "write", volume = 11))
    }

    @Test
    fun `uses the leaf volume limit`() {
        assertDenied(DenyReason.VOLUME_EXCEEDED, request(volume = 11))
    }

    @Test
    fun `grants access when the requested volume is zero`() {
        assertEquals(AccessResult.Granted, useCase.execute(request(volume = 0)))
    }

    @Test
    fun `stops before using ports when the resource path is invalid`() {
        val isolatedUseCase = CheckAccessUseCase(
            UserRepository { error("A malformed request must not query users") },
            ResourceRepository { error("A malformed request must not query resources") },
            PasswordVerifier { _, _ -> error("A malformed request must not verify credentials") }
        )

        val result = isolatedUseCase.execute(request(resource = ".A"))

        assertEquals(AccessResult.Denied(DenyReason.BAD_FORMAT), result)
    }

    @Test
    fun `stops before looking up resources when password verification fails`() {
        val isolatedUseCase = CheckAccessUseCase(
            UserRepository { login -> User(login, "", "") },
            ResourceRepository { error("A denied request must not query resources") },
            PasswordVerifier { _, _ -> false }
        )

        val result = isolatedUseCase.execute(request())

        assertEquals(AccessResult.Denied(DenyReason.BAD_PASSWORD), result)
    }

    private fun assertDenied(reason: DenyReason, request: AccessRequest) {
        assertEquals(AccessResult.Denied(reason), useCase.execute(request))
    }

    private fun request(
        login: String = "alice",
        password: String = "demo",
        action: String = "read",
        resource: String = "A.B",
        volume: Int = 1
    ): AccessRequest = AccessRequest(login, password, action, resource, volume)
}
