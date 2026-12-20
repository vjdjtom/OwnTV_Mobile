package app.megatv.offline

import java.io.File

// Persistência local da licença para o motor de downloads.
// Sem textos fixos de UI (i18n). Só autorizado local, 7 dias.
class OfflineStore(private val root: File) {
    private fun metaFile(license: OfflineLicense): File = File(root, license.id + license.itemType)
    fun save(license: OfflineLicense): Boolean {
        if (!license.canDownload() || license.isExpired()) return false
        root.mkdirs()
        val lines = listOf(license.id, license.userId, license.profileId, license.deviceId, license.itemId, license.itemType, license.quality, license.issuedAt.toString(), license.expiresAt.toString(), license.revoked.toString())
        metaFile(license).writeText(lines.joinToString(separator = System.lineSeparator()))
        return true
    }
    fun load(file: File): OfflineLicense? {
        val parts = runCatching { file.readLines() }.getOrNull() ?: return null
        if (parts.size < 10) return null
        return OfflineLicense(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7].toLongOrNull() ?: return null, parts[8].toLongOrNull() ?: return null, parts[9].toBoolean(), downloadAllowed = true, localAuthorized = true)
    }
    fun list(): List<OfflineLicense> =
        root.listFiles()?.mapNotNull { load(it) }?.filter { !it.isExpired() && !it.revoked } ?: emptyList()
    fun purge(manager: OfflineManager): Int {
        val all = root.listFiles()?.mapNotNull { load(it) } ?: emptyList()
        val removed = manager.purgeExpired(all)
        for (license in OfflineExpiry.expired(all)) metaFile(license).delete()
        return removed
    }
}
