package ec.edu.uteq.noticiasuteq.revistas

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import ec.edu.uteq.noticiasuteq.R

/** Paso 15. Adaptador de ediciones. Al tocar una tarjeta envía su issue_id a PubsActivity. */
class IssueAdapter(private val datos: List<Issue>) :
    RecyclerView.Adapter<IssueAdapter.Holder>() {

    class Holder(p: View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val meta: TextView = p.findViewById(R.id.meta)
        val fecha: TextView = p.findViewById(R.id.fecha)
        val doi: TextView = p.findViewById(R.id.doi)
        val portada: ImageView = p.findViewById(R.id.portada)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int) = Holder(
        LayoutInflater.from(p.context).inflate(R.layout.item_issue, p, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val x = datos[pos]
        val meta = "Vol. ${x.volumen} · Núm. ${x.numero} (${x.anio})"
        h.titulo.text = x.titulo
        h.meta.text = meta
        h.fecha.text = "Publicado el: ${x.fecha}"
        h.doi.text = x.doi
        h.doi.visibility = if (x.doi.isBlank()) View.GONE else View.VISIBLE
        Glide.with(h.portada).load(x.portada)
            .placeholder(R.drawable.placeholder_imagen)
            .error(R.drawable.escudo_uteq)
            .into(h.portada)
        h.itemView.setOnClickListener {
            val i = Intent(it.context, PubsActivity::class.java)
            i.putExtra("issue_id", x.id)
            i.putExtra("titulo", x.titulo)
            i.putExtra("meta", meta)
            it.context.startActivity(i)
        }
    }
}
