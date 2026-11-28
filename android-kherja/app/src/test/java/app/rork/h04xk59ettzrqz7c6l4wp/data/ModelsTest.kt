package app.rork.h04xk59ettzrqz7c6l4wp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsTest {

    @Test
    fun rideActiveStateMatchesTheRideLifecycle() {
        val ride = Ride(
            id = "ride-1",
            requestId = "request-1",
            passengerId = "passenger-1",
            driverId = "driver-1",
        )

        assertTrue(ride.copy(status = "en_route").isActive)
        assertTrue(ride.copy(status = "arrived").isActive)
        assertTrue(ride.copy(status = "started").isActive)
        assertFalse(ride.copy(status = "completed").isActive)
        assertFalse(ride.copy(status = "cancelled").isActive)
    }

    @Test
    fun passengerQuoteRoundsServerNumericsForDisplay() {
        val quote = PassengerQuote(
            estimatedTotalRaw = 289.5,
            discountRaw = 10.4,
            totalRaw = 279.1,
            minRaw = 200.5,
            maxRaw = 350.4,
        )

        assertEquals(290, quote.estimatedTotal)
        assertEquals(10, quote.discount)
        assertEquals(279, quote.total)
        assertEquals(201, quote.minProposal)
        assertEquals(350, quote.maxProposal)
    }

    @Test
    fun driverOfferPreviewRoundsServerNumericsForDisplay() {
        val preview = DriverOfferPreview(
            suggestedRaw = 301.5,
            netRaw = 270.2,
            minRaw = 250.1,
            maxRaw = 400.8,
        )

        assertEquals(302, preview.suggested)
        assertEquals(270, preview.net)
        assertEquals(250, preview.minPrice)
        assertEquals(401, preview.maxPrice)
    }

    @Test
    fun notificationReadStateDependsOnReadTimestamp() {
        val unread = AppNotification(id = "n-1", title = "New ride")
        val read = unread.copy(readAt = "2026-11-29T10:00:00Z")

        assertTrue(unread.isUnread)
        assertFalse(read.isUnread)
    }

    @Test
    fun profileDecodesSupabaseSnakeCaseAndIgnoresNewColumns() {
        val json = """
            {
              "id": "driver-1",
              "role": "driver",
              "name": "Test Driver",
              "vehicle_make": "Toyota",
              "current_lat": 36.75,
              "driver_status": "approved",
              "account_status": "active",
              "future_server_field": "ignored"
            }
        """.trimIndent()

        val profile = KJson.decodeFromString<Profile>(json)

        assertEquals("driver-1", profile.id)
        assertEquals("driver", profile.role)
        assertEquals("Toyota", profile.vehicleMake)
        assertEquals(36.75, profile.currentLat!!, 0.000001)
        assertEquals("approved", profile.driverStatus)
        assertEquals("active", profile.accountStatus)
    }
}
