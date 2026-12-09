package ec.edu.uteq.noticiasuteq.revistas.ui

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.databinding.ItemArticuloBinding
import ec.edu.uteq.noticiasuteq.revistas.data.Articulo

/**
 * Adaptador de la lista de artículos científicos de una edición.
 * Cada tarjeta muestra autores, DOI, resumen desplegable y botones de HTML y PDF.
 */
class ArticuloAdapter(
    private val alVerHtml: (Articulo) -> Unit,
    private val alDescargarPdf: (Articulo) -> Unit,
    private val alAbrirDoi: (String) -> Unit
) : RecyclerView.Adapter<ArticuloAdapter.ArticuloViewHolder>() {

    private val articulos = mutableListOf<Articulo>()
    private val resumenesAbiertos = mutableSetOf<String>()

    @SuppressLint("NotifyDataSetChanged")
    fun actualizar(nuevos: List<Articulo>) {
        articulos.clear()
        articulos.addAll(nuevos)
        resumenesAbiertos.clear()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArticuloViewHolder {
        val binding = ItemArticuloBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ArticuloViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ArticuloViewHolder, position: Int) =
        holder.enlazar(articulos[position])

    override fun getItemCount() = articulos.size

    inner class ArticuloViewHolder(private val b: ItemArticuloBinding) : RecyclerView.ViewHolder(b.root) {

        fun enlazar(articulo: Articulo) {
            val ctx = b.root.context

            b.txtSeccion.visibility = if (articulo.seccion.isBlank()) View.GONE else View.VISIBLE
            b.txtSeccion.text = articulo.seccion
            b.txtTitulo.text = htmlATexto(articulo.titulo)
            b.txtAutores.text = articulo.nombresAutores.ifBlank { ctx.getString(R.string.sin_autores) }
            b.txtFecha.text = ctx.getString(R.string.publicado_el, soloFecha(articulo.fechaPublicacion))

            b.txtDoi.visibility = if (articulo.doi.isBlank()) View.GONE else View.VISIBLE
            b.txtDoi.text = ctx.getString(R.string.doi, articulo.doi)
            b.txtDoi.setOnClickListener { alAbrirDoi(articulo.doi) }

            // Resumen desplegable
            val tieneResumen = articulo.resumenHtml.isNotBlank()
            val abierto = tieneResumen && articulo.id in resumenesAbiertos
            b.btnResumen.visibility = if (tieneResumen) View.VISIBLE else View.GONE
            b.txtResumen.text = htmlATexto(articulo.resumenHtml)
            b.txtResumen.visibility = if (abierto) View.VISIBLE else View.GONE
            b.txtPalabras.text = ctx.getString(R.string.palabras_clave, articulo.palabrasClave.joinToString(", "))
            b.txtPalabras.visibility =
                if (abierto && articulo.palabrasClave.isNotEmpty()) View.VISIBLE else View.GONE
            b.btnResumen.setText(if (abierto) R.string.ocultar_resumen else R.string.ver_resumen)
            b.btnResumen.setOnClickListener {
                if (!resumenesAbiertos.remove(articulo.id)) resumenesAbiertos.add(articulo.id)
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) bindingAdapter?.notifyItemChanged(pos)
            }

            // Botones de formatos disponibles
            configurarBoton(b.btnHtml, articulo.html != null) { alVerHtml(articulo) }
            configurarBoton(b.btnPdf, articulo.pdf != null) { alDescargarPdf(articulo) }
        }

        private fun configurarBoton(boton: View, disponible: Boolean, accion: () -> Unit) {
            boton.isEnabled = disponible
            boton.alpha = if (disponible) 1f else 0.4f
            boton.setOnClickListener { accion() }
        }
    }
}
