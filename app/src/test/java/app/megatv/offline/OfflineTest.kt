package app.megatv.offline

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineTest {
    private fun license(issuedAt: Long = 0L, allowed: Boolean = true, local: Boolean = true, revoked: Boolean = false) =
        OfflineLicense("1", "u", "p", "d", "item", "movie", "hd", issuedAt, revoked = revoked, downloadAllowed = allowed, localAuthorized = local)

    @Test fun expiresAfterSevenDays() {
        val l = license()
        assertFalse(l.isExpired(OfflineLicense.LICENSE_MS - 1))
        assertTrue(l.isExpired(OfflineLicense.LICENSE_MS))
        assertEquals(7L, l.daysRemaining(0L))
    }
    @Test fun onlyLocalAuthorized() {
        assertTrue(license().canDownload())
        assertFalse(license(allowed = false).canDownload())
        assertFalse(license(local = false).canDownload())
        assertFalse(license(revoked = true).canDownload())
    }
    @Test fun purgeList() {
        val expired = license(issuedAt = -OfflineLicense.LICENSE_MS)
        assertEquals(listOf(expired), OfflineExpiry.expired(listOf(license(), expired), 0L))
    }
}
