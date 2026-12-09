package ec.edu.uteq.noticiasuteq.revistas

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * Paso 18. Pantalla 3: artículos de la edición seleccionada.
 * Recibe issue_id por Intent y consulta pubs.php?i_id={issue_id}.
 */
class PubsActivity : AppCompatActivity() {

    private val datos = mutableListOf<Publicacion>()
    private val adaptador = PublicacionAdapter(datos)
    private lateinit var id: String

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        id = intent.getStringExtra("issue_id").orEmpty()
        if (id.isBlank()) { finish(); return }

        configurarLista(
            titulo = "Artículos científicos",
            adaptador = adaptador,
            subtitulo = listOf(
                intent.getStringExtra("titulo").orEmpty(),
                intent.getStringExtra("meta").orEmpty()
            ).filter { it.isNotBlank() }.joinToString("\n")
        ) { cargar() }
        cargar()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun cargar() {
        estadoCargando("Cargando artículos…")
        Api.cancelar(this, this)
        Api.get(this, this, "pubs.php?i_id=${Uri.encode(id)}", { arr ->
            datos.clear()
            for (i in 0 until arr.length())
                arr.optJSONObject(i)?.let { datos.add(Publicacion.desde(it)) }
            adaptador.notifyDataSetChanged()
            estadoListo(
                if (datos.isEmpty()) "Sin artículos · Tocar para reintentar"
                else "${datos.size} artículos encontrados · Tocar para actualizar"
            )
        }, { estadoListo("$it · Tocar para reintentar") })
    }

    override fun onDestroy() {
        Api.cancelar(this, this)
        super.onDestroy()
    }
}
