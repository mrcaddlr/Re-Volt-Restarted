package org.revolt.restarted

internal object GameDataValidator {
    private val requiredDirectories = listOf("cars", "levels", "gfx", "sfx")

    fun isInternalRvglDocumentId(documentId: String?): Boolean {
        if (documentId == null) return false
        val volume = documentId.substringBefore(':', "")
        val path = documentId.substringAfter(':', "")
        return volume.equals("primary", ignoreCase = true) &&
            path.trimEnd('/').equals("RVGL", ignoreCase = true)
    }

    fun missingRequiredDirectories(foundDirectories: Collection<String>): List<String> {
        val normalized = foundDirectories.mapTo(mutableSetOf()) { it.trim().lowercase() }
        return requiredDirectories.filterNot(normalized::contains)
    }
}
