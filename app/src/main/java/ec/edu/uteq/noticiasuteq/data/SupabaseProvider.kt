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

    private const val SUPABASE_URL = "https://TU-PROYECTO.supabase.co"
    private const val SUPABASE_KEY = "TU_ANON_KEY"

    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_KEY
        ) {
            install(Postgrest)
        }
    }
}
