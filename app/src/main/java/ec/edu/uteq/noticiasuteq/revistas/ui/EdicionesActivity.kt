package ec.edu.uteq.noticiasuteq.revistas.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.databinding.ActivityListaRevistaBinding
import ec.edu.uteq.noticiasuteq.databinding.CabeceraDetalleBinding
import ec.edu.uteq.noticiasuteq.revistas.data.ApiRevistas
import ec.edu.uteq.noticiasuteq.revistas.data.Edicion
import ec.edu.uteq.noticiasuteq.revistas.data.Journal
import ec.edu.uteq.noticiasuteq.revistas.data.VolleyService
import ec.edu.uteq.noticiasuteq.revistas.data.objetos

/**
 * Pantalla 2: ediciones de una revista (servicio issues.php?j_id=...).
 * Recibe el journal_id por Intent y, al tocar una edición, abre ArticulosActivity
 * enviando el issue_id.
 */
class EdicionesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListaRevistaBinding
    private lateinit var cabecera: CabeceraDetalleBinding
    private lateinit var adapter: EdicionAdapter
    private lateinit var estado: EstadoPantalla

    private lateinit var journalId: String
    private lateinit var nombreRevista: String
    private lateinit var siglaRevista: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListaRevistaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        journalId = intent.getStringExtra(EXTRA_JOURNAL_ID).orEmpty()
        nombreRevista = intent.getStringExtra(EXTRA_NOMBRE).orEmpty()
        siglaRevista = intent.getStringExtra(EXTRA_SIGLA).orEmpty()
        if (journalId.isBlank()) {
            Toast.makeText(this, "No se recibió el identificador de la revista", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        binding.toolbar.setTitle(R.string.regresar_revistas)
        binding.toolbar.setNavigationOnClickListener { finish() }

        cabecera = CabeceraDetalleBinding.inflate(layoutInflater, binding.recycler, false)
        cabecera.txtNombreCabecera.text = nombreRevista
        cabecera.txtSubtituloCabecera.text = getString(R.string.sigla_ediciones, siglaRevista.uppercase())
        cabecera.imgCabecera.cargarDesde(intent.getStringExtra(EXTRA_PORTADA))
        cabecera.txtContador.setOnClickListener { cargar() }
        estado = EstadoPantalla(cabecera.estado) { cargar() }

        adapter = EdicionAdapter(nombreRevista) { edicion ->
            startActivity(ArticulosActivity.crearIntent(this, edicion, nombreRevista, siglaRevista))
        }
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = ConcatAdapter(CabeceraAdapter(cabecera.root), adapter)

        cargar()
    }

    private fun cargar() {
        estado.cargando()
        cabecera.txtContador.setText(R.string.cargando)
        VolleyService.get(this).obtenerLista(
            url = ApiRevistas.ediciones(journalId),
            etiqueta = this,
            convertir = { arreglo -> arreglo.objetos().map(Edicion::desdeJson) },
            alTerminar = { ediciones ->
                adapter.actualizar(ediciones)
                cabecera.txtContador.text = getString(R.string.ediciones_encontradas, ediciones.size)
                if (ediciones.isEmpty()) estado.vacio(getString(R.string.sin_ediciones)) else estado.contenido()
            },
            alFallar = { mensaje ->
                cabecera.txtContador.text = getString(R.string.ediciones_encontradas, adapter.itemCount)
                estado.error(mensaje)
            }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        VolleyService.get(this).cancelar(this)
    }

    companion object {
        const val EXTRA_JOURNAL_ID = "journal_id"
        const val EXTRA_NOMBRE = "nombre_revista"
        const val EXTRA_SIGLA = "sigla_revista"
        const val EXTRA_PORTADA = "portada_revista"

        fun crearIntent(context: Context, revista: Journal) =
            Intent(context, EdicionesActivity::class.java).apply {
                putExtra(EXTRA_JOURNAL_ID, revista.id)
                putExtra(EXTRA_NOMBRE, revista.nombre)
                putExtra(EXTRA_SIGLA, revista.sigla)
                putExtra(EXTRA_PORTADA, revista.portada)
            }
    }
}
