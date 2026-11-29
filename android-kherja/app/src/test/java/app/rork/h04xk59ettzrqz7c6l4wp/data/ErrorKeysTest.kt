package app.rork.h04xk59ettzrqz7c6l4wp.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorKeysTest {
    private val generic = "error_generic"

    @Test fun offline() = assertEquals("err_network", ErrorKeys.classify(java.net.UnknownHostException("x"), null, generic))

    @Test fun wrappedOffline() =
        assertEquals("err_network", ErrorKeys.classify(RuntimeException(java.net.ConnectException("refused")), null, generic))

    @Test fun timeout() = assertEquals("err_timeout", ErrorKeys.classify(java.net.SocketTimeoutException("t"), null, generic))

    @Test fun serverDown() = assertEquals("err_server", ErrorKeys.classify(Exception("boom"), 503, generic))

    @Test fun expiredSession() = assertEquals("err_session", ErrorKeys.classify(Exception("JWT expired"), 401, generic))

    @Test fun uploadTooLarge() = assertEquals("err_upload_too_large", ErrorKeys.classify(Exception("big"), 413, generic))

    @Test fun rateLimited() = assertEquals("err_too_many", ErrorKeys.classify(Exception("slow down"), 429, generic))

    @Test fun businessMessageWins() = assertEquals("err_active_ride", ErrorKeys.classify(Exception("active ride"), 500, "err_active_ride"))

    @Test fun unknown() = assertEquals(generic, ErrorKeys.classify(Exception("?"), 400, generic))
}
