package ec.edu.uteq.noticiasuteq.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.net.Uri
import android.widget.TextView
import android.widget.Toast

/** Abre una URL con un Intent implícito (navegador, YouTube o visor de PDF). */
fun abrirEnlace(context: Context, url: String?) {
    if (url.isNullOrBlank()) {
        Toast.makeText(context, "Enlace no disponible", Toast.LENGTH_SHORT).show()
        return
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url.trim()))
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No hay una aplicación para abrir el enlace", Toast.LENGTH_SHORT).show()
    }
}

/** Muestra el texto subrayado como un hipervínculo. */
fun TextView.comoEnlace(url: String?) {
    text = url ?: ""
    paintFlags = paintFlags or Paint.UNDERLINE_TEXT_FLAG
    setOnClickListener { abrirEnlace(context, url) }
}
