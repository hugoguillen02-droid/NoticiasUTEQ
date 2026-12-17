package ec.edu.uteq.noticiasuteq.menu

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import ec.edu.uteq.noticiasuteq.MainActivity
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.databinding.FragmentClientesBinding
import ec.edu.uteq.noticiasuteq.databinding.ItemClienteBinding

/** Sección Clientes: tarjetas con un botón que abre el detalle de cada cliente. */
class ClientesFragment : Fragment(R.layout.fragment_clientes) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val b = FragmentClientesBinding.bind(view)
        Cliente.ejemplos.forEach { cliente ->
            val item = ItemClienteBinding.inflate(layoutInflater, b.listaClientes, false)
            item.txtInicial.text = cliente.inicial
            item.txtNombreCliente.text = cliente.nombre
            item.txtTipoCliente.text = cliente.tipo
            item.btnDetalle.setOnClickListener {
                (requireActivity() as MainActivity).abrirDetalle(DetalleFragment.nuevo(cliente))
            }
            b.listaClientes.addView(item.root)
        }
    }
}
