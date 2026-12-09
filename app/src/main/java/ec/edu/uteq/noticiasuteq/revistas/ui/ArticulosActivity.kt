package ec.edu.uteq.noticiasuteq.revistas.ui

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.databinding.ActivityListaRevistaBinding
import ec.edu.uteq.noticiasuteq.databinding.CabeceraDetalleBinding
import ec.edu.uteq.noticiasuteq.revistas.data.ApiRevistas
import ec.edu.uteq.noticiasuteq.revistas.data.Articulo
import ec.edu.uteq.noticiasuteq.revistas.data.Edicion
import ec.edu.uteq.noticiasuteq.revistas.data.VolleyService
import ec.edu.uteq.noticiasuteq.revistas.data.objetos
import ec.edu.uteq.noticiasuteq.ui.abrirEnlace

/**
 * Pantalla 3: artículos científicos de una edición (servicio pubs.php?i_id=...).
 * Recibe el issue_id por Intent. Permite leer el resumen, ver el HTML dentro
 * de la app y descargar el PDF.
 */
class ArticulosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListaRevistaBinding
    private lateinit var cabecera: CabeceraDetalleBinding
    private lateinit var adapter: ArticuloAdapter
    private lateinit var estado: EstadoPantalla
    private lateinit var issueId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListaRevistaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        issueId = intent.getStringExtra(EXTRA_ISSUE_ID).orEmpty()
        if (issueId.isBlank()) {
            Toast.makeText(this, "No se recibió el identificador de la edición", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        binding.toolbar.setTitle(R.string.regresar_ediciones)
        binding.toolbar.setNavigationOnClickListener { finish() }

        cabecera = CabeceraDetalleBinding.inflate(layoutInflater, binding.recycler, false)
        cabecera.txtNombreCabecera.text = intent.getStringExtra(EXTRA_NOMBRE_REVISTA)
        cabecera.txtSubtituloCabecera.text = listOfNotNull(
            intent.getStringExtra(EXTRA_SIGLA)?.uppercase()?.takeIf { it.isNotBlank() },
            intent.getStringExtra(EXTRA_VOLUMEN)?.takeIf { it.isNotBlank() }
        ).joinToString(" · ")
        cabecera.imgCabecera.cargarDesde(intent.getStringExtra(EXTRA_PORTADA))
        cabecera.txtContador.setOnClickListener { cargar() }
        estado = EstadoPantalla(cabecera.estado) { cargar() }

        adapter = ArticuloAdapter(
            alVerHtml = { articulo ->
                val html = articulo.html
                if (html == null) aviso(R.string.sin_archivo)
                else startActivity(ContenidoHtmlActivity.crearIntent(this, html.urlVista, articulo.titulo))
            },
            alDescargarPdf = { articulo -> descargarPdf(articulo) },
            alAbrirDoi = { doi -> abrirEnlace(this, doi) }
        )
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = ConcatAdapter(CabeceraAdapter(cabecera.root), adapter)

        cargar()
    }

    private fun cargar() {
        estado.cargando()
        cabecera.txtContador.setText(R.string.cargando)
        VolleyService.get(this).obtenerLista(
            url = ApiRevistas.articulos(issueId),
            etiqueta = this,
            convertir = { arreglo -> arreglo.objetos().map(Articulo::desdeJson) },
            alTerminar = { articulos ->
                adapter.actualizar(articulos)
                cabecera.txtContador.text = getString(R.string.articulos_encontrados, articulos.size)
                if (articulos.isEmpty()) estado.vacio(getString(R.string.sin_articulos)) else estado.contenido()
            },
            alFallar = { mensaje ->
                cabecera.txtContador.text = getString(R.string.articulos_encontrados, adapter.itemCount)
                estado.error(mensaje)
            }
        )
    }

    /** Descarga el PDF del artículo con el DownloadManager del sistema. */
    private fun descargarPdf(articulo: Articulo) {
        val pdf = articulo.pdf ?: return aviso(R.string.sin_archivo)
        try {
            val nombreArchivo = "UTEQ_articulo_${articulo.id}.pdf"
            val peticion = DownloadManager.Request(Uri.parse(pdf.urlDescarga))
                .setTitle(htmlATexto(articulo.titulo))
                .setDescription(getString(R.string.revistas_cientificas))
                .setMimeType("application/pdf")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                peticion.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, nombreArchivo)
            } else {
                peticion.setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, nombreArchivo)
            }
            (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(peticion)
            aviso(R.string.descarga_iniciada)
        } catch (e: Exception) {
            aviso(R.string.descarga_fallida)
        }
    }

    private fun aviso(texto: Int) = Toast.makeText(this, texto, Toast.LENGTH_SHORT).show()

    override fun onDestroy() {
        super.onDestroy()
        VolleyService.get(this).cancelar(this)
    }

    companion object {
        const val EXTRA_ISSUE_ID = "issue_id"
        const val EXTRA_NOMBRE_REVISTA = "nombre_revista"
        const val EXTRA_SIGLA = "sigla_revista"
        const val EXTRA_VOLUMEN = "volumen_numero"
        const val EXTRA_PORTADA = "portada_edicion"

        fun crearIntent(context: Context, edicion: Edicion, nombreRevista: String, sigla: String) =
            Intent(context, ArticulosActivity::class.java).apply {
                putExtra(EXTRA_ISSUE_ID, edicion.id)
                putExtra(EXTRA_NOMBRE_REVISTA, edicion.titulo.ifBlank { nombreRevista })
                putExtra(EXTRA_SIGLA, sigla)
                putExtra(EXTRA_VOLUMEN, edicion.volumenNumero)
                putExtra(EXTRA_PORTADA, edicion.portada)
            }
    }
}
