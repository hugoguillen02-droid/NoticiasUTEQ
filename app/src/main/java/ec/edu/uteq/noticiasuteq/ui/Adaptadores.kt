package ec.edu.uteq.noticiasuteq.ui

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.data.Noticia
import ec.edu.uteq.noticiasuteq.data.Revista
import ec.edu.uteq.noticiasuteq.data.VideoYoutube
import ec.edu.uteq.noticiasuteq.video.VideoActivity

/** Base común para los tres adaptadores personalizados del ListView. */
abstract class ListaAdapter<T, VH>(
    protected val context: Context,
    private val layoutId: Int
) : BaseAdapter() {

    private val items = mutableListOf<T>()

    fun actualizar(nuevos: List<T>) {
        items.clear()
        items.addAll(nuevos)
        notifyDataSetChanged()
    }

    override fun getCount() = items.size
    override fun getItem(position: Int): T = items[position]
    override fun getItemId(position: Int) = position.toLong()

    abstract fun crearHolder(vista: View): VH
    abstract fun enlazar(holder: VH, item: T)

    @Suppress("UNCHECKED_CAST")
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val vista = convertView ?: LayoutInflater.from(context).inflate(layoutId, parent, false).also {
            it.tag = crearHolder(it)
        }
        enlazar(vista.tag as VH, getItem(position))
        return vista
    }

    protected fun cargarImagen(url: String?, destino: ImageView) {
        Glide.with(context)
            .load(url)
            .placeholder(R.drawable.placeholder_imagen)
            .error(R.drawable.placeholder_imagen)
            .into(destino)
    }
}

// ---------------- Noticias ----------------

class NoticiaAdapter(context: Context) :
    ListaAdapter<Noticia, NoticiaAdapter.Holder>(context, R.layout.item_noticia) {

    class Holder(v: View) {
        val categoria: TextView = v.findViewById(R.id.txtCategoria)
        val titular: TextView = v.findViewById(R.id.txtTitular)
        val portada: ImageView = v.findViewById(R.id.imgPortada)
        val fecha: TextView = v.findViewById(R.id.txtFecha)
        val enlace: TextView = v.findViewById(R.id.txtEnlace)
    }

    override fun crearHolder(vista: View) = Holder(vista)

    override fun enlazar(holder: Holder, item: Noticia) {
        holder.categoria.text = item.categoria ?: "General"
        holder.categoria.setTextColor(colorSeguro(item.colorCategoria))
        holder.titular.text = item.titulo?.trim()
        holder.fecha.text = context.getString(R.string.publicada_el, item.fechaPublicacion ?: "-")
        holder.enlace.comoEnlace(item.url)
        cargarImagen(item.imagen, holder.portada)
    }

    private fun colorSeguro(hex: String?): Int = try {
        if (hex.isNullOrBlank()) ContextCompat.getColor(context, R.color.uteq_verde)
        else Color.parseColor(hex.trim())
    } catch (e: IllegalArgumentException) {
        ContextCompat.getColor(context, R.color.uteq_verde)
    }
}

// ---------------- Videos ----------------

class VideoAdapter(context: Context) :
    ListaAdapter<VideoYoutube, VideoAdapter.Holder>(context, R.layout.item_video) {

    class Holder(v: View) {
        val titulo: TextView = v.findViewById(R.id.txtTitulo)
        val portada: ImageView = v.findViewById(R.id.imgPortada)
        val fecha: TextView = v.findViewById(R.id.txtFecha)
        val enlace: TextView = v.findViewById(R.id.txtEnlace)
    }

    override fun crearHolder(vista: View) = Holder(vista)

    override fun enlazar(holder: Holder, item: VideoYoutube) {
        holder.titulo.text = item.titulo?.trim()
        holder.fecha.text = context.getString(R.string.publicado_el, item.fechaPublicacion ?: "-")
        // El enlace y la portada abren el video dentro de la app
        holder.enlace.comoEnlace(item.url)
        val reproducir = View.OnClickListener {
            VideoActivity.abrir(context, item.url, item.titulo?.trim(), item.fechaPublicacion)
        }
        holder.enlace.setOnClickListener(reproducir)
        holder.portada.setOnClickListener(reproducir)
        cargarImagen(item.imagen, holder.portada)
    }
}

// ---------------- Revistas ----------------

class RevistaMensualAdapter(context: Context) :
    ListaAdapter<Revista, RevistaMensualAdapter.Holder>(context, R.layout.item_revista_mensual) {

    class Holder(v: View) {
        val portada: ImageView = v.findViewById(R.id.imgPortada)
        val titulo: TextView = v.findViewById(R.id.txtTitulo)
        val fecha: TextView = v.findViewById(R.id.txtFecha)
        val enlace: TextView = v.findViewById(R.id.txtEnlace)
    }

    override fun crearHolder(vista: View) = Holder(vista)

    override fun enlazar(holder: Holder, item: Revista) {
        holder.titulo.text = item.titulo ?: "Revista Mensual UTEQ"
        holder.fecha.text = context.getString(
            R.string.anio_mes,
            item.anio?.toString() ?: "-",
            item.mes?.toString() ?: "-"
        )
        holder.enlace.comoEnlace(item.url)
        holder.portada.setOnClickListener { abrirEnlace(context, item.url) }
        cargarImagen(item.imagen, holder.portada)
    }
}
