package ec.edu.uteq.noticiasuteq.menu

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import ec.edu.uteq.noticiasuteq.MainActivity
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.databinding.FragmentHomeBinding

/** Sección Inicio: bienvenida y accesos rápidos a otras secciones. */
class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val b = FragmentHomeBinding.bind(view)
        val actividad = requireActivity() as MainActivity
        b.btnIrNoticias.setOnClickListener { actividad.irASeccion(R.id.nav_noticias) }
        b.btnIrVideos.setOnClickListener { actividad.irASeccion(R.id.nav_videos) }
        b.btnIrCientificas.setOnClickListener { actividad.irASeccion(R.id.nav_cientificas) }
    }
}
