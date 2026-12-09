package ec.edu.uteq.noticiasuteq.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.data.UteqRepository
import ec.edu.uteq.noticiasuteq.databinding.FragmentListaBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Pantalla genérica: cabecera con logos + ListView con datos de Supabase.
 * Cada subclase define su cabecera, su adaptador y la consulta.
 */
abstract class ListaFragment<T> : Fragment() {

    private var _binding: FragmentListaBinding? = null
    private val binding get() = _binding!!

    protected abstract val layoutCabecera: Int
    protected abstract fun crearAdapter(): ListaAdapter<T, *>
    protected abstract suspend fun consultar(): List<T>

    private lateinit var adapter: ListaAdapter<T, *>

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentListaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        layoutInflater.inflate(layoutCabecera, binding.contenedorCabecera, true)

        adapter = crearAdapter()
        val pie = layoutInflater.inflate(R.layout.pie_lista, binding.listView, false)
        binding.listView.addFooterView(pie, null, false)
        binding.listView.adapter = adapter

        binding.btnReintentar.setOnClickListener { cargar() }
        cargar()
    }

    private fun cargar() {
        binding.progreso.visibility = View.VISIBLE
        binding.panelError.visibility = View.GONE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val datos = consultar()
                adapter.actualizar(datos)
                if (datos.isEmpty()) mostrarError(getString(R.string.sin_datos))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mostrarError(getString(R.string.error_carga, e.message ?: e.javaClass.simpleName))
            } finally {
                _binding?.progreso?.visibility = View.GONE
            }
        }
    }

    private fun mostrarError(mensaje: String) {
        _binding?.let {
            it.txtError.text = mensaje
            it.panelError.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class NoticiasFragment : ListaFragment<ec.edu.uteq.noticiasuteq.data.Noticia>() {
    override val layoutCabecera = R.layout.cabecera_uteq
    override fun crearAdapter() = NoticiaAdapter(requireContext())
    override suspend fun consultar() = UteqRepository.obtenerNoticias()
}

class VideosFragment : ListaFragment<ec.edu.uteq.noticiasuteq.data.VideoYoutube>() {
    override val layoutCabecera = R.layout.cabecera_youtube
    override fun crearAdapter() = VideoAdapter(requireContext())
    override suspend fun consultar() = UteqRepository.obtenerVideos()
}

class RevistasFragment : ListaFragment<ec.edu.uteq.noticiasuteq.data.Revista>() {
    override val layoutCabecera = R.layout.cabecera_youtube
    override fun crearAdapter() = RevistaMensualAdapter(requireContext())
    override suspend fun consultar() = UteqRepository.obtenerRevistas()
}
