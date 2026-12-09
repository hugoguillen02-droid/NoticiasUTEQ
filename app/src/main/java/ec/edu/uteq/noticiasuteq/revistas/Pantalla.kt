package ec.edu.uteq.noticiasuteq.revistas

import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ec.edu.uteq.noticiasuteq.R

/**
 * Paso 12. Preparador común de listas.
 * Las tres Activities usan el mismo layout (activity_lista.xml): aquí se pone
 * el título, se conecta el RecyclerView con su adaptador y el texto de estado
 * con la función recargar().
 */
fun AppCompatActivity.configurarLista(
    titulo: String,
    adaptador: RecyclerView.Adapter<*>,
    subtitulo: String? = null,
    conRegresar: Boolean = true,
    recargar: () -> Unit
) {
    setContentView(R.layout.activity_lista)

    findViewById<TextView>(R.id.encabezado).text = titulo
    findViewById<TextView>(R.id.subtitulo).apply {
        if (subtitulo != null) text = subtitulo
        visibility = if (text.isNullOrBlank()) View.GONE else View.VISIBLE
    }
    findViewById<TextView>(R.id.regresar).apply {
        visibility = if (conRegresar) View.VISIBLE else View.GONE
        setOnClickListener { finish() }
    }
    findViewById<View>(R.id.filaEstado).setOnClickListener { recargar() }
    findViewById<RecyclerView>(R.id.lista).apply {
        layoutManager = LinearLayoutManager(this@configurarLista)
        adapter = adaptador
    }

    // El encabezado verde se dibuja detrás de la barra de estado (iconos blancos)
    WindowCompat.setDecorFitsSystemWindows(window, false)
    WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
    val cabecera = findViewById<View>(R.id.cabecera)
    val lista = findViewById<View>(R.id.lista)
    val arribaOriginal = cabecera.paddingTop
    val abajoOriginal = lista.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.raiz)) { v, w ->
        val i = w.getInsets(WindowInsetsCompat.Type.systemBars())
        v.updatePadding(left = i.left, right = i.right)
        cabecera.updatePadding(top = arribaOriginal + i.top)
        lista.updatePadding(bottom = abajoOriginal + i.bottom)
        w
    }
}

/** Muestra el indicador de carga con un mensaje. */
fun AppCompatActivity.estadoCargando(texto: String) {
    findViewById<ProgressBar>(R.id.progreso).visibility = View.VISIBLE
    findViewById<TextView>(R.id.estado).text = texto
}

/** Oculta el indicador y muestra el resultado o el error. */
fun AppCompatActivity.estadoListo(texto: String) {
    findViewById<ProgressBar>(R.id.progreso).visibility = View.GONE
    findViewById<TextView>(R.id.estado).text = texto
}
