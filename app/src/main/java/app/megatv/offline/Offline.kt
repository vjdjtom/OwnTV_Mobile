package app.megatv.offline

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.io.File

// Só autorizado local, licença simples sem DRM, 7 dias apagar automático. Lite parado.
data class OfflineLicense(
    val id: String, val userId: String, val profileId: String, val deviceId: String,
    val itemId: String, val itemType: String, val quality: String, val issuedAt: Long,
    val expiresAt: Long = issuedAt + LICENSE_MS, val revoked: Boolean = false,
    val downloadAllowed: Boolean = false, val localAuthorized: Boolean = false,
) {
    fun canDownload(): Boolean = downloadAllowed && localAuthorized && !revoked
    fun isExpired(now: Long = System.currentTimeMillis()): Boolean = now >= expiresAt
    fun daysRemaining(now: Long = System.currentTimeMillis()): Long =
        maxOf(0L, (expiresAt - now + DAY_MS - 1) / DAY_MS)
    companion object {
        const val DAY_MS: Long = 24L * 60L * 60L * 1000L
        const val LICENSE_MS: Long = 7L * DAY_MS
    }
}

object OfflineExpiry {
    fun expired(licenses: List<OfflineLicense>, now: Long = System.currentTimeMillis()): List<OfflineLicense> =
        licenses.filter { it.isExpired(now) || it.revoked || !it.canDownload() }
}

class OfflineManager(private val root: File) {
    fun fileFor(license: OfflineLicense): File = File(root, license.itemId + ".offline")
    fun canStart(license: OfflineLicense, wifiOnly: Boolean, onWifi: Boolean): Boolean =
        license.canDownload() && !license.isExpired() && (!wifiOnly || onWifi)
    fun purgeExpired(licenses: List<OfflineLicense>, now: Long = System.currentTimeMillis()): Int {
        var removed = 0
        for (license in OfflineExpiry.expired(licenses, now)) {
            val file = fileFor(license)
            if (!file.exists() || file.delete()) removed++
        }
        return removed
    }
    fun usedBytes(): Long = root.walkTopDown().filter { it.isFile }.sumOf { it.length() }
}

// Rótulos vêm do chamador já localizados (i18n do app).
@Composable
fun DownloadsScreen(
    licenses: List<OfflineLicense>,
    title: String,
    subtitle: String,
    emptyLabel: String,
    deleteLabel: String,
    daysLabel: (Long) -> String,
    onDelete: (OfflineLicense) -> Unit,
) {
    Column(Modifier.padding(16.dp)) {
        Text(title)
        Text(subtitle)
        if (licenses.isEmpty()) Text(emptyLabel)
        for (license in licenses) {
            Text(license.itemId)
            Text(license.quality)
            Text(daysLabel(license.daysRemaining()))
            Button(onClick = { onDelete(license) }) { Text(deleteLabel) }
        }
    }
}
