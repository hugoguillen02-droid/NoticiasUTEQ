package ec.edu.uteq.noticiasuteq.revistas.ui

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.databinding.ItemEdicionBinding
import ec.edu.uteq.noticiasuteq.revistas.data.Edicion

/** Adaptador de la lista de ediciones (volúmenes y números) de una revista. */
class EdicionAdapter(
    private val nombreRevista: String,
    private val alSeleccionar: (Edicion) -> Unit
) : RecyclerView.Adapter<EdicionAdapter.EdicionViewHolder>() {

    private val ediciones = mutableListOf<Edicion>()

    @SuppressLint("NotifyDataSetChanged")
    fun actualizar(nuevas: List<Edicion>) {
        ediciones.clear()
        ediciones.addAll(nuevas)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EdicionViewHolder {
        val binding = ItemEdicionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EdicionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EdicionViewHolder, position: Int) =
        holder.enlazar(ediciones[position])

    override fun getItemCount() = ediciones.size

    inner class EdicionViewHolder(private val b: ItemEdicionBinding) : RecyclerView.ViewHolder(b.root) {
        fun enlazar(edicion: Edicion) {
            val ctx = b.root.context
            b.txtTitulo.text = edicion.titulo.ifBlank { nombreRevista }
            b.txtVolumen.text = edicion.volumenNumero
            b.txtFecha.text = ctx.getString(R.string.publicado_el, edicion.fechaPublicacion.ifBlank { "-" })
            b.txtDoi.visibility = if (edicion.doi.isBlank()) View.GONE else View.VISIBLE
            b.txtDoi.text = ctx.getString(R.string.doi, edicion.doi)
            b.imgPortada.cargarDesde(edicion.portada)
            b.btnVer.setOnClickListener { alSeleccionar(edicion) }
            b.root.setOnClickListener { alSeleccionar(edicion) }
        }
    }
}
