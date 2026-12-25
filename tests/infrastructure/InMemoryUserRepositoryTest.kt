package lab1.infrastructure

import lab1.domain.model.User
import lab1.infrastructure.persistence.InMemoryUserRepository
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class InMemoryUserRepositoryTest {
    private val user = User("alice", "", "")
    private val repository = InMemoryUserRepository(listOf(user))

    @Test
    fun `returns the stored user for an exact login`() {
        assertSame(user, repository.findByLogin("alice"))
    }

    @Test
    fun `returns no user for an unknown or differently cased login`() {
        assertNull(repository.findByLogin("missing"))
        assertNull(repository.findByLogin("Alice"))
    }
}
