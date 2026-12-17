package ec.edu.uteq.noticiasuteq.menu

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.databinding.FragmentDetalleBinding

/** Detalle de un cliente. Los datos llegan como argumentos del fragment. */
class DetalleFragment : Fragment(R.layout.fragment_detalle) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val b = FragmentDetalleBinding.bind(view)
        val args = requireArguments()
        val nombre = args.getString(ARG_NOMBRE).orEmpty()
        b.txtInicialDetalle.text = nombre.take(1).uppercase()
        b.txtNombreDetalle.text = nombre
        b.txtTipoDetalle.text = args.getString(ARG_TIPO)
        b.txtCorreoDetalle.text = args.getString(ARG_CORREO)
        b.txtTelefonoDetalle.text = args.getString(ARG_TELEFONO)
        b.txtCiudadDetalle.text = args.getString(ARG_CIUDAD)
    }

    companion object {
        private const val ARG_NOMBRE = "nombre"
        private const val ARG_TIPO = "tipo"
        private const val ARG_CORREO = "correo"
        private const val ARG_TELEFONO = "telefono"
        private const val ARG_CIUDAD = "ciudad"

        fun nuevo(c: Cliente) = DetalleFragment().apply {
            arguments = bundleOf(
                ARG_NOMBRE to c.nombre,
                ARG_TIPO to c.tipo,
                ARG_CORREO to c.correo,
                ARG_TELEFONO to c.telefono,
                ARG_CIUDAD to c.ciudad
            )
        }
    }
}
