package ec.edu.uteq.noticiasuteq.revistas

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ec.edu.uteq.noticiasuteq.R

/**
 * Paso 14. Pantalla 1: listado de revistas científicas.
 * GET journals.php -> JSONObject -> Revista -> RevistaAdapter -> RecyclerView
 */
class RevistasActivity : AppCompatActivity() {

    private val datos = mutableListOf<Revista>()
    private val adaptador = RevistaAdapter(datos)

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        // Se abre desde la opción "Revistas científicas" del menú lateral
        configurarLista(
            titulo = getString(R.string.revistas_cientificas),
            adaptador = adaptador
        ) { cargar() }
        cargar()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun cargar() {
        estadoCargando("Cargando revistas…")
        Api.cancelar(this, this)
        Api.get(this, this, "journals.php", { arr ->
            datos.clear()
            for (i in 0 until arr.length())
                arr.optJSONObject(i)?.let { datos.add(Revista.desde(it)) }
            adaptador.notifyDataSetChanged()
            estadoListo(
                if (datos.isEmpty()) "Sin revistas · Tocar para actualizar"
                else "${datos.size} revistas disponibles · Tocar para actualizar"
            )
        }, { estadoListo("$it · Tocar para reintentar") })
    }

    override fun onDestroy() {
        Api.cancelar(this, this)
        super.onDestroy()
    }
}
