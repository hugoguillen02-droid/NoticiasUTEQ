package ec.edu.uteq.noticiasuteq.video

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import ec.edu.uteq.noticiasuteq.R
import ec.edu.uteq.noticiasuteq.databinding.ActivityVideoBinding
import ec.edu.uteq.noticiasuteq.ui.abrirEnlace

/**
 * Reproduce un video de YouTube dentro de la app usando el reproductor
 * oficial embebido de YouTube (iframe) en un WebView, sin salir a la app de YouTube.
 * Permite pantalla completa en horizontal.
 */
class VideoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVideoBinding
    private var vistaPantallaCompleta: View? = null
    private var callbackPantallaCompleta: WebChromeClient.CustomViewCallback? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val url = intent.getStringExtra(EXTRA_URL).orEmpty()
        val titulo = intent.getStringExtra(EXTRA_TITULO).orEmpty()

        binding.toolbar.title = getString(R.string.menu_videos)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.txtTituloVideo.text = titulo
        binding.txtFechaVideo.text = getString(R.string.publicado_el, intent.getStringExtra(EXTRA_FECHA) ?: "-")
        binding.btnAbrirYoutube.setOnClickListener { abrirEnlace(this, url) }

        val videoId = extraerIdVideo(url)
        if (videoId == null) {
            Toast.makeText(this, R.string.video_no_valido, Toast.LENGTH_LONG).show()
            binding.progresoVideo.visibility = View.GONE
            return
        }

        configurarWebView()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (vistaPantallaCompleta != null) salirDePantallaCompleta() else finish()
            }
        })

        // El encabezado Referer identifica a la app ante YouTube; sin él algunos videos no se reproducen.
        val embed = "https://www.youtube.com/embed/$videoId?autoplay=1&playsinline=1&rel=0&modestbranding=1"
        binding.webVideo.loadUrl(embed, mapOf("Referer" to "https://$packageName/"))
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configurarWebView() {
        with(binding.webVideo.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            loadWithOverviewMode = true
            useWideViewPort = true
        }

        binding.webVideo.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                binding.progresoVideo.visibility = View.GONE
            }

            // Si el usuario toca el logo de YouTube dentro del reproductor, se abre afuera
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val destino = request?.url?.toString() ?: return false
                if (destino.contains("/embed/")) return false
                abrirEnlace(this@VideoActivity, destino)
                return true
            }
        }

        binding.webVideo.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (view == null) return
                if (vistaPantallaCompleta != null) {
                    callback?.onCustomViewHidden()
                    return
                }
                vistaPantallaCompleta = view
                callbackPantallaCompleta = callback
                binding.contenedorPantallaCompleta.addView(view)
                binding.contenedorPantallaCompleta.visibility = View.VISIBLE
                binding.contenidoNormal.visibility = View.GONE
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                ocultarBarrasDelSistema(true)
            }

            override fun onHideCustomView() = salirDePantallaCompleta()
        }
    }

    private fun salirDePantallaCompleta() {
        val vista = vistaPantallaCompleta ?: return
        binding.contenedorPantallaCompleta.removeView(vista)
        binding.contenedorPantallaCompleta.visibility = View.GONE
        binding.contenidoNormal.visibility = View.VISIBLE
        callbackPantallaCompleta?.onCustomViewHidden()
        vistaPantallaCompleta = null
        callbackPantallaCompleta = null
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        ocultarBarrasDelSistema(false)
    }

    private fun ocultarBarrasDelSistema(ocultar: Boolean) {
        val controlador = WindowCompat.getInsetsController(window, window.decorView)
        if (ocultar) {
            controlador.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controlador.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controlador.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onPause() {
        super.onPause()
        binding.webVideo.onPause()
    }

    override fun onResume() {
        super.onResume()
        binding.webVideo.onResume()
    }

    override fun onDestroy() {
        binding.webVideo.destroy()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_URL = "url_video"
        private const val EXTRA_TITULO = "titulo_video"
        private const val EXTRA_FECHA = "fecha_video"

        private val PATRON_ID = Regex(
            "(?:youtu\\.be/(?:shorts/)?|youtube\\.com/(?:watch\\?(?:.*&)?v=|shorts/|embed/|live/|v/))([A-Za-z0-9_-]{11})"
        )

        /** Saca el id de 11 caracteres de cualquier enlace de YouTube (normal, corto o Shorts). */
        fun extraerIdVideo(url: String?): String? =
            url?.let { PATRON_ID.find(it)?.groupValues?.get(1) }

        fun abrir(context: Context, url: String?, titulo: String?, fecha: String?) {
            context.startActivity(
                Intent(context, VideoActivity::class.java)
                    .putExtra(EXTRA_URL, url)
                    .putExtra(EXTRA_TITULO, titulo)
                    .putExtra(EXTRA_FECHA, fecha)
            )
        }
    }
}
