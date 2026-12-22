package nz.co.trademe.konfigure.extensions

import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.BeforeClass
import org.junit.Test
import java.util.Date
import java.util.TimeZone

class DateExtensionsTest {

    @Test
    fun `configDateFormat is pinned to UTC`() {
        assertEquals(TimeZone.getTimeZone("UTC"), configDateFormat.timeZone)
    }

    @Test
    fun `parsing an ISO 8601 date gives the same instant regardless of the default time zone`() {
        val expected = Date(1767225600000L) // 2026-01-01T00:00:00.000Z

        listOf("UTC", "Pacific/Auckland", "America/New_York").forEach { zoneId ->
            TimeZone.setDefault(TimeZone.getTimeZone(zoneId))
            assertEquals(expected, configDateFormat.parse("2026-01-01T00:00:00.000Z"))
        }
    }

    @Test
    fun `formatting a date gives the UTC string regardless of the default time zone`() {
        val date = Date(1767225600000L) // 2026-01-01T00:00:00.000Z

        listOf("UTC", "Pacific/Auckland", "America/New_York").forEach { zoneId ->
            TimeZone.setDefault(TimeZone.getTimeZone(zoneId))
            assertEquals("2026-01-01T00:00:00.000Z", configDateFormat.format(date))
        }
    }

    companion object {

        private lateinit var originalTimeZone: TimeZone

        @BeforeClass
        @JvmStatic
        fun setUpClass() {
            originalTimeZone = TimeZone.getDefault()

            // Recreate the conditions from issue #26: the shared formatter is
            // first initialised on a device whose default zone is not UTC
            // (a phone in New Zealand), before any value is parsed.
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Auckland"))
            configDateFormat.timeZone // force initialisation under that default zone
        }

        @AfterClass
        @JvmStatic
        fun tearDownClass() {
            TimeZone.setDefault(originalTimeZone)
        }
    }
}
