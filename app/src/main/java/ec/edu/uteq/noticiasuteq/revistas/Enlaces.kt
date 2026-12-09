package ec.edu.uteq.noticiasuteq.revistas

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.widget.Toast

/** Paso 19. Validación de enlaces y descarga controlada del PDF. */
object Enlaces {

    /** Solo se aceptan enlaces HTTPS del dominio de revistas de la UTEQ. */
    fun seguro(url: String): Boolean = runCatching {
        val u = Uri.parse(url)
        u.scheme.equals("https", true) && u.host.equals("revistas.uteq.edu.ec", true)
    }.getOrDefault(false)

    fun descargar(c: Context, vista: String) {
        if (!seguro(vista)) {
            Toast.makeText(c, "Enlace PDF no válido", Toast.LENGTH_SHORT).show()
            return
        }
        // OJS muestra el PDF con /article/view/ y entrega el archivo con /article/download/
        val url = vista.replace("/article/view/", "/article/download/")
        val nombre = "articulo_uteq_${System.currentTimeMillis()}.pdf"
        try {
            val solicitud = DownloadManager.Request(Uri.parse(url))
                .setTitle("Artículo UTEQ")
                .setDescription("Revistas científicas UTEQ")
                .setMimeType("application/pdf")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            // Desde Android 10 se guarda en la carpeta Descargas pública sin pedir permisos
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                solicitud.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, nombre)
            } else {
                solicitud.setDestinationInExternalFilesDir(c, Environment.DIRECTORY_DOWNLOADS, nombre)
            }
            val dm = c.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(solicitud)
            Toast.makeText(c, "Descarga iniciada. Revisa la carpeta Descargas.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(c, "No se pudo descargar", Toast.LENGTH_LONG).show()
        }
    }
}
