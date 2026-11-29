package app.rork.h04xk59ettzrqz7c6l4wp.data

/**
 * Turns a failure into a localisation key that names the cause and the recovery.
 * Pure Kotlin so it can be unit-tested on the JVM.
 */
object ErrorKeys {
    private const val GENERIC = "error_generic"

    /** Connectivity failures, recognised by exception type anywhere in the cause chain. */
    fun transport(error: Throwable): String? {
        var e: Throwable? = error
        var depth = 0
        while (e != null && depth < 8) {
            // Timeouts first: some HTTP clients derive their connect timeout from ConnectException.
            if (e is java.net.SocketTimeoutException || e.javaClass.simpleName.contains("Timeout")) return "err_timeout"
            if (e is java.net.UnknownHostException || e is java.net.SocketException || e is javax.net.ssl.SSLException) return "err_network"
            e = e.cause
            depth++
        }
        return null
    }

    /**
     * @param status HTTP status when the server answered, else null.
     * @param businessKey key matched from the server message; wins over the status unless generic.
     */
    fun classify(error: Throwable, status: Int?, businessKey: String): String {
        transport(error)?.let { return it }
        if (status == 401 || error.message?.contains("jwt expired", ignoreCase = true) == true) return "err_session"
        if (businessKey != GENERIC) return businessKey
        return when {
            status == 413 -> "err_upload_too_large"
            status == 429 -> "err_too_many"
            status != null && status >= 500 -> "err_server"
            else -> GENERIC
        }
    }
}
