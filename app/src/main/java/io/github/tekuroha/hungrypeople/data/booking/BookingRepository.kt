package io.github.tekuroha.hungrypeople.data.booking

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.tekuroha.hungrypeople.core.model.Booking
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

sealed interface BookingResult {
    data object Sent : BookingResult
    data object DemoNotSent : BookingResult
    data class Failed(val reason: String) : BookingResult
}

interface BookingRepository {
    suspend fun addBooking(booking: Booking): BookingResult
}

class SupabaseBookingRepository(private val config: SupabaseConfig) : BookingRepository {

    private val client by lazy {
        createSupabaseClient(
            supabaseUrl = config.url,
            supabaseKey = config.key
        ) {
            install(Postgrest)
        }
    }

    override suspend fun addBooking(booking: Booking): BookingResult = try {
        client.postgrest["booking"].insert(booking)
        BookingResult.Sent
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        BookingResult.Failed("network")
    }
}

class DemoBookingRepository(private val simulatedLatencyMillis: Long = 450L) : BookingRepository {
    override suspend fun addBooking(booking: Booking): BookingResult {
        delay(simulatedLatencyMillis)
        return BookingResult.DemoNotSent
    }
}

object BookingRepositoryProvider {
    fun create(config: SupabaseConfig = SupabaseConfig.fromBuildConfig()): BookingRepository =
        if (config.isConfigured) SupabaseBookingRepository(config) else DemoBookingRepository()
}
