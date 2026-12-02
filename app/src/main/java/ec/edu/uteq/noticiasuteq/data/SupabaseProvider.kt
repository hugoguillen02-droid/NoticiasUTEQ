package ec.edu.uteq.noticiasuteq.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Datos de conexión del proyecto de Supabase.
 * Se obtienen en Supabase: Project Settings > API (o Data API).
 *  - SUPABASE_URL: "Project URL"
 *  - SUPABASE_KEY: clave "anon public" (o "publishable")
 */
object SupabaseProvider {

    private const val SUPABASE_URL = "https://kmecijtwbnidsjmfkvlw.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImttZWNpanR3Ym5pZHNqbWZrdmx3Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzkzNzM1ODgsImV4cCI6MjA5NDk0OTU4OH0.eEsSgW7rTbDtq7XPlxpmMudFIBw9vDn0RkyP6aAdObs"

    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_KEY
        ) {
            install(Postgrest)
        }
    }
}
