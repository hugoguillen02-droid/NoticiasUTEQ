package ec.edu.uteq.noticiasuteq.revistas.ui

import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.databinding.VistaEstadoBinding

/**
 * Maneja los estados que comparten las tres pantallas:
 * cargando, error de conexión (con botón Reintentar), sin resultados y contenido listo.
 */
class EstadoPantalla(
    private val vista: VistaEstadoBinding,
    alReintentar: () -> Unit
) {
    init {
        vista.btnReintentarEstado.setOnClickListener { alReintentar() }
    }

    fun cargando() {
        vista.root.visibility = View.VISIBLE
        vista.panelCargando.visibility = View.VISIBLE
        vista.panelMensaje.visibility = View.GONE
    }

    fun error(mensaje: String) = mensaje(mensaje, conBoton = true)

    fun vacio(mensaje: String) = mensaje(mensaje, conBoton = true)

    fun contenido() {
        vista.root.visibility = View.GONE
    }

    private fun mensaje(texto: String, conBoton: Boolean) {
        vista.root.visibility = View.VISIBLE
        vista.panelCargando.visibility = View.GONE
        vista.panelMensaje.visibility = View.VISIBLE
        vista.txtMensaje.text = texto
        vista.btnReintentarEstado.visibility = if (conBoton) View.VISIBLE else View.GONE
    }
}

/**
 * Adaptador de un solo elemento para poner una cabecera (logos, título, contador)
 * arriba de la lista. Se combina con el adaptador de datos usando ConcatAdapter,
 * así la cabecera se desplaza junto con las tarjetas.
 */
class CabeceraAdapter(private val vista: View) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        (vista.parent as? ViewGroup)?.removeView(vista)
        vista.layoutParams = RecyclerView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return object : RecyclerView.ViewHolder(vista) {}
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) = Unit
    override fun getItemCount() = 1
}

/** Convierte el HTML que manda la API (descripciones, resúmenes) en texto con formato. */
fun htmlATexto(html: String): CharSequence =
    HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT).toString().trim()

/** "2026-07-03 17:57:41" -> "2026-07-03" */
fun soloFecha(fecha: String): String = fecha.take(10).ifBlank { "-" }

/** Carga una imagen de Internet con Glide, con imagen de respaldo si falla. */
fun ImageView.cargarDesde(url: String?) {
    Glide.with(this)
        .load(url?.takeIf { it.isNotBlank() })
        .placeholder(R.drawable.placeholder_imagen)
        .error(R.drawable.escudo_uteq)
        .into(this)
}
