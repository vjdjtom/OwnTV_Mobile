package app.megatv.offline

// Offline aprovado: só conteúdo autorizado local, licença simples sem DRM,
// expiração de 7 dias com apagar automático. Lite parado.
data class OfflineLicense(
    val id: String,
    val userId: String,
    val profileId: String,
    val deviceId: String,
    val itemId: String,
    val itemType: String,
    val quality: String,
    val issuedAt: Long,
    val expiresAt: Long = issuedAt + LICENSE_MS,
    val revoked: Boolean = false,
    val downloadAllowed: Boolean = false,
    val localAuthorized: Boolean = false,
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
