package ec.edu.uteq.noticiasuteq.revistas.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import ec.edu.uteq.noticiasuteq.databinding.ActivityContenidoHtmlBinding

/** Muestra el contenido HTML de un artículo dentro de la app con un WebView. */
class ContenidoHtmlActivity : AppCompatActivity() {

    private lateinit var binding: ActivityContenidoHtmlBinding

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContenidoHtmlBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val url = intent.getStringExtra(EXTRA_URL)
        if (url.isNullOrBlank()) {
            Toast.makeText(this, "Contenido no disponible", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.toolbar.title = htmlATexto(intent.getStringExtra(EXTRA_TITULO).orEmpty())
        binding.toolbar.setNavigationOnClickListener { finish() }

        with(binding.webView.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            builtInZoomControls = true
            displayZoomControls = false
            loadWithOverviewMode = true
            useWideViewPort = true
        }
        binding.webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                binding.progreso.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                binding.progreso.visibility = View.GONE
            }

            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                if (request?.isForMainFrame == true) {
                    binding.progreso.visibility = View.GONE
                    Toast.makeText(this@ContenidoHtmlActivity, "No se pudo cargar el contenido", Toast.LENGTH_LONG).show()
                }
            }
        }

        // El botón atrás navega dentro del WebView antes de cerrar la pantalla
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.webView.canGoBack()) binding.webView.goBack() else finish()
            }
        })

        binding.webView.loadUrl(url)
    }

    override fun onDestroy() {
        if (::binding.isInitialized) binding.webView.destroy()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_URL = "url"
        private const val EXTRA_TITULO = "titulo"

        fun crearIntent(context: Context, url: String, titulo: String) =
            Intent(context, ContenidoHtmlActivity::class.java)
                .putExtra(EXTRA_URL, url)
                .putExtra(EXTRA_TITULO, titulo)
    }
}
