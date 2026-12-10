package io.github.tekuroha.hungrypeople.data.booking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SupabaseConfigTest {

    @Test
    fun `configured requires both values`() {
        assertTrue(SupabaseConfig("https://project.supabase.co", "public-anon-key").isConfigured)
        assertFalse(SupabaseConfig("", "key").isConfigured)
        assertFalse(SupabaseConfig("https://project.supabase.co", "").isConfigured)
        assertFalse(SupabaseConfig("not a url", "public-anon-key").isConfigured)
    }

    @Test
    fun `host extraction rejects unsafe or invalid urls`() {
        assertEquals("project.supabase.co", SupabaseConfig.parseHost("https://project.supabase.co/rest/v1"))
        assertNull(SupabaseConfig.parseHost("ftp://project.supabase.co"))
        assertNull(SupabaseConfig.parseHost("not a url"))
        assertNull(SupabaseConfig.parseHost(""))
    }
}
