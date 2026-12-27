package org.revolt.restarted

internal object GameDataValidator {
    private val requiredDirectories = listOf("cars", "levels", "gfx", "sfx")

    fun missingRequiredDirectories(foundDirectories: Collection<String>): List<String> {
        val normalized = foundDirectories.mapTo(mutableSetOf()) { it.trim().lowercase() }
        return requiredDirectories.filterNot(normalized::contains)
    }
}
