package ec.edu.uteq.noticiasuteq.revistas

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import ec.edu.uteq.noticiasuteq.R

/**
 * Paso 17. Adaptador de artículos.
 * PDF -> DownloadManager, HTML -> HtmlActivity, tocar la tarjeta -> resumen.
 * Los botones solo se activan si el artículo tiene ese formato.
 */
class PublicacionAdapter(private val datos: List<Publicacion>) :
    RecyclerView.Adapter<PublicacionAdapter.Holder>() {

    class Holder(p: View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val seccion: TextView = p.findViewById(R.id.seccion)
        val autores: TextView = p.findViewById(R.id.autores)
        val fecha: TextView = p.findViewById(R.id.fecha)
        val doi: TextView = p.findViewById(R.id.doi)
        val pdf: MaterialButton = p.findViewById(R.id.pdf)
        val html: MaterialButton = p.findViewById(R.id.html)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int) = Holder(
        LayoutInflater.from(p.context).inflate(R.layout.item_pub, p, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val x = datos[pos]
        h.titulo.text = HtmlCompat.fromHtml(x.titulo, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim()
        h.seccion.text = x.seccion
        h.seccion.visibility = if (x.seccion.isBlank()) View.GONE else View.VISIBLE
        h.autores.text = x.autores.ifBlank { "Autor no registrado" }
        h.fecha.text = "Publicado el: ${x.fecha}"
        h.doi.text = x.doi
        h.doi.visibility = if (x.doi.isBlank()) View.GONE else View.VISIBLE

        h.pdf.isEnabled = x.pdf.isNotBlank()
        h.html.isEnabled = x.html.isNotBlank()
        h.pdf.setOnClickListener { Enlaces.descargar(it.context, x.pdf) }
        h.html.setOnClickListener {
            val i = Intent(it.context, HtmlActivity::class.java)
            i.putExtra("url", x.html)
            i.putExtra("titulo", h.titulo.text.toString())
            it.context.startActivity(i)
        }
        h.itemView.setOnClickListener {
            val resumen = if (x.resumen.isBlank()) "Este artículo no tiene resumen."
            else HtmlCompat.fromHtml(x.resumen, HtmlCompat.FROM_HTML_MODE_LEGACY)
            AlertDialog.Builder(it.context)
                .setTitle(h.titulo.text)
                .setMessage(resumen)
                .setPositiveButton("Cerrar", null)
                .show()
        }
    }
}
