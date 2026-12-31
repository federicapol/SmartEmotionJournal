package com.example.smartemotionjournal.data.remote

import com.example.smartemotionjournal.data.Coordinates
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.io.IOException

@Serializable
data class OSMAddress(
    val city: String? = null,
    val town: String? = null,
    val village: String? = null
)

@Serializable
data class OSMPlace(
    @SerialName("display_name")
    val displayName: String? = null,
    val address: OSMAddress? = null
)

class OSMDataSource(private val httpClient: HttpClient) {
    companion object {
        private const val BASE_URL = "https://nominatim.openstreetmap.org"
    }

    // Null when offline or when the place has no name
    suspend fun getPlaceName(coordinates: Coordinates): String? = try {
        val place: OSMPlace = httpClient.get("$BASE_URL/reverse") {
            parameter("lat", coordinates.latitude)
            parameter("lon", coordinates.longitude)
            parameter("format", "json")
            parameter("accept-language", "it")
        }.body()
        place.address?.city ?: place.address?.town ?: place.address?.village ?: place.displayName
    } catch (_: IOException) {
        null
    } catch (_: ResponseException) {
        null
    }
}
