package app.megatv.offline

import java.io.File

// Gestor offline: só autorizado local, 7 dias, apagar automático.
class OfflineManager(private val root: File) {
    fun fileFor(license: OfflineLicense): File = File(root, license.itemId + ".offline")

    fun canStart(license: OfflineLicense, wifiOnly: Boolean, onWifi: Boolean): Boolean =
        license.canDownload() && !license.isExpired() && (!wifiOnly || onWifi)

    fun purgeExpired(licenses: List<OfflineLicense>, now: Long = System.currentTimeMillis()): Int {
        var removed = 0
        for (license in OfflineExpiry.expired(licenses, now)) {
            val file = fileFor(license)
            if (file.exists() && file.delete()) removed++
            else if (!file.exists()) removed++
        }
        return removed
    }

    fun usedBytes(): Long = root.walkTopDown().filter { it.isFile }.sumOf { it.length() }
}
