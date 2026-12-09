package ec.edu.uteq.noticiasuteq.revistas.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.databinding.CabeceraRevistasBinding
import ec.edu.uteq.noticiasuteq.databinding.FragmentRevistasCientificasBinding
import ec.edu.uteq.noticiasuteq.revistas.data.ApiRevistas
import ec.edu.uteq.noticiasuteq.revistas.data.Journal
import ec.edu.uteq.noticiasuteq.revistas.data.VolleyService
import ec.edu.uteq.noticiasuteq.revistas.data.objetos

/**
 * Pantalla 1: listado de revistas científicas (servicio journals.php).
 * Al tocar una revista se abre EdicionesActivity enviando su journal_id por Intent.
 */
class RevistasCientificasFragment : Fragment() {

    private var _binding: FragmentRevistasCientificasBinding? = null
    private val binding get() = _binding!!
    private var cabecera: CabeceraRevistasBinding? = null

    private lateinit var adapter: JournalAdapter
    private lateinit var estado: EstadoPantalla

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRevistasCientificasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val cab = CabeceraRevistasBinding.inflate(layoutInflater, binding.recycler, false)
        cabecera = cab
        estado = EstadoPantalla(cab.estado) { cargar() }
        cab.txtContador.setOnClickListener { cargar() }

        adapter = JournalAdapter { revista ->
            startActivity(EdicionesActivity.crearIntent(requireContext(), revista))
        }
        binding.recycler.layoutManager = LinearLayoutManager(requireContext())
        binding.recycler.adapter = ConcatAdapter(CabeceraAdapter(cab.root), adapter)

        cargar()
    }

    private fun cargar() {
        estado.cargando()
        cabecera?.txtContador?.setText(R.string.cargando)
        VolleyService.get(requireContext()).obtenerLista(
            url = ApiRevistas.revistas(),
            etiqueta = this,
            convertir = { arreglo -> arreglo.objetos().map(Journal::desdeJson) },
            alTerminar = { revistas ->
                if (_binding == null) return@obtenerLista
                adapter.actualizar(revistas)
                cabecera?.txtContador?.text = getString(R.string.revistas_encontradas, revistas.size)
                if (revistas.isEmpty()) estado.vacio(getString(R.string.sin_revistas)) else estado.contenido()
            },
            alFallar = { mensaje ->
                if (_binding == null) return@obtenerLista
                cabecera?.txtContador?.text = getString(R.string.revistas_encontradas, adapter.itemCount)
                estado.error(mensaje)
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        VolleyService.get(requireContext()).cancelar(this)
        cabecera = null
        _binding = null
    }
}
