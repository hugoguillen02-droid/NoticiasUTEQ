package ec.edu.uteq.noticiasuteq.revistas.ui

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.databinding.ItemJournalBinding
import ec.edu.uteq.noticiasuteq.revistas.data.Journal

/** Adaptador de la lista de revistas científicas. */
class JournalAdapter(
    private val alSeleccionar: (Journal) -> Unit
) : RecyclerView.Adapter<JournalAdapter.JournalViewHolder>() {

    private val revistas = mutableListOf<Journal>()

    @SuppressLint("NotifyDataSetChanged")
    fun actualizar(nuevas: List<Journal>) {
        revistas.clear()
        revistas.addAll(nuevas)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JournalViewHolder {
        val binding = ItemJournalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return JournalViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JournalViewHolder, position: Int) =
        holder.enlazar(revistas[position])

    override fun getItemCount() = revistas.size

    inner class JournalViewHolder(private val b: ItemJournalBinding) : RecyclerView.ViewHolder(b.root) {
        fun enlazar(revista: Journal) {
            val ctx = b.root.context
            b.txtNombre.text = revista.nombre
            b.txtSigla.text = ctx.getString(R.string.revista_uteq_sigla, revista.sigla.uppercase())
            b.txtDescripcion.text = htmlATexto(revista.descripcion)
            b.imgPortada.cargarDesde(revista.portada)
            b.btnVer.setOnClickListener { alSeleccionar(revista) }
            b.root.setOnClickListener { alSeleccionar(revista) }
        }
    }
}
