package ec.edu.uteq.noticiasuteq.revistas

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * Paso 16. Pantalla 2: ediciones de la revista seleccionada.
 * Recibe journal_id por Intent y consulta issues.php?j_id={journal_id}.
 * No se usa ningún id fijo en el código.
 */
class IssuesActivity : AppCompatActivity() {

    private val datos = mutableListOf<Issue>()
    private val adaptador = IssueAdapter(datos)
    private lateinit var id: String

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        id = intent.getStringExtra("journal_id").orEmpty()
        if (id.isBlank()) { finish(); return }

        val revista = intent.getStringExtra("titulo").orEmpty()
        val sigla = intent.getStringExtra("sigla").orEmpty().uppercase()
        configurarLista(
            titulo = revista.ifBlank { "Ediciones de la revista" },
            adaptador = adaptador,
            subtitulo = if (sigla.isBlank()) "Ediciones publicadas" else "$sigla · Ediciones publicadas"
        ) { cargar() }
        cargar()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun cargar() {
        estadoCargando("Cargando ediciones…")
        Api.cancelar(this, this)
        Api.get(this, this, "issues.php?j_id=${Uri.encode(id)}", { arr ->
            datos.clear()
            for (i in 0 until arr.length())
                arr.optJSONObject(i)?.let { datos.add(Issue.desde(it)) }
            adaptador.notifyDataSetChanged()
            estadoListo(
                if (datos.isEmpty()) "Sin ediciones · Tocar para reintentar"
                else "${datos.size} ediciones encontradas · Tocar para actualizar"
            )
        }, { estadoListo("$it · Tocar para reintentar") })
    }

    override fun onDestroy() {
        Api.cancelar(this, this)
        super.onDestroy()
    }
}
