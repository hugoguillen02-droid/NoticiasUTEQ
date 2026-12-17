package ec.edu.uteq.noticiasuteq.menu

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.databinding.FragmentTiktokBinding
import ec.edu.uteq.noticiasuteq.ui.abrirEnlace

/** Sección TikTok: presentación de la cuenta de la UTEQ y botón para abrirla. */
class TiktokFragment : Fragment(R.layout.fragment_tiktok) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val b = FragmentTiktokBinding.bind(view)
        b.btnAbrirTiktok.setOnClickListener { abrirEnlace(requireContext(), getString(R.string.tiktok_url)) }
    }
}
