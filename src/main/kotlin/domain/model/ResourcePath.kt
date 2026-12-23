package lab1.domain.model

@ConsistentCopyVisibility
data class ResourcePath private constructor(val value: String) {
    fun prefixes(): List<ResourcePath> {
        val ancestors = value.indices
            .filter { value[it] == '.' }
            .map { ResourcePath(value.substring(0, it)) }
        return ancestors + this
    }

    companion object {
        private val segment = Regex("[A-Za-z0-9_]{1,20}")

        fun parse(value: String): ResourcePath? =
            if (value.split('.').all(segment::matches)) ResourcePath(value) else null
    }
}
