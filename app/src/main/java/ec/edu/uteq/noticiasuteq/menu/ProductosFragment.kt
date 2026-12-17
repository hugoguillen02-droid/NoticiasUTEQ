package ec.edu.uteq.noticiasuteq.menu

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.databinding.FragmentProductosBinding
import ec.edu.uteq.noticiasuteq.databinding.ItemProductoBinding

/** Sección Productos: cuadrícula de artículos de la tienda universitaria. */
class ProductosFragment : Fragment(R.layout.fragment_productos) {

    private data class Producto(val emoji: String, val nombre: String, val precio: String)

    private val productos = listOf(
        Producto("👕", "Camiseta UTEQ", "$12,00"),
        Producto("🧢", "Gorra bordada", "$8,50"),
        Producto("☕", "Taza institucional", "$6,00"),
        Producto("📓", "Cuaderno universitario", "$3,50"),
        Producto("🎒", "Mochila verde", "$25,00"),
        Producto("🖊️", "Kit de esferos", "$2,75")
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val b = FragmentProductosBinding.bind(view)
        productos.forEach { p ->
            val item = ItemProductoBinding.inflate(layoutInflater, b.gridProductos, false)
            item.txtEmoji.text = p.emoji
            item.txtNombreProducto.text = p.nombre
            item.txtPrecio.text = p.precio
            item.root.setOnClickListener {
                Toast.makeText(requireContext(), "${p.nombre} · ${p.precio}", Toast.LENGTH_SHORT).show()
            }
            b.gridProductos.addView(item.root)
        }
    }
}
