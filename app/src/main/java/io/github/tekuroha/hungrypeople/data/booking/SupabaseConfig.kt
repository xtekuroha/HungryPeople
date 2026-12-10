package io.github.tekuroha.hungrypeople.data.booking

import io.github.tekuroha.hungrypeople.BuildConfig
import java.net.URI

data class SupabaseConfig(
    val url: String,
    val key: String
) {
    val isConfigured: Boolean
        get() = url.isNotBlank() && key.isNotBlank() && host != null

    val host: String?
        get() = parseHost(url)

    companion object {
        fun fromBuildConfig(): SupabaseConfig = SupabaseConfig(
            url = BuildConfig.SUPABASE_URL,
            key = BuildConfig.SUPABASE_KEY
        )

        fun parseHost(url: String): String? {
            val trimmed = url.trim()
            if (trimmed.isEmpty()) return null
            return try {
                val uri = URI(trimmed)
                val scheme = uri.scheme?.lowercase()
                if (scheme != "http" && scheme != "https") return null
                uri.host?.takeIf { it.isNotBlank() }
            } catch (_: Exception) {
                null
            }
        }
    }
}
