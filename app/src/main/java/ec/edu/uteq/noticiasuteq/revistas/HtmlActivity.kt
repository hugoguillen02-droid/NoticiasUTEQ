package ec.edu.uteq.noticiasuteq.revistas

import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import ec.edu.uteq.noticiasuteq.R

/**
 * Paso 20. Visor HTML independiente.
 * Carga la galerada HTML del artículo (no el campo abstract) en un WebView,
 * con JavaScript y acceso a archivos deshabilitados, y sin salir del dominio permitido.
 */
class HtmlActivity : AppCompatActivity() {

    private lateinit var web: WebView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val url = intent.getStringExtra("url").orEmpty()
        if (!Enlaces.seguro(url)) { finish(); return }

        setContentView(R.layout.activity_html)
        findViewById<TextView>(R.id.tituloHtml).text = intent.getStringExtra("titulo").orEmpty()
        findViewById<View>(R.id.regresarHtml).setOnClickListener { finish() }
        val progreso = findViewById<ProgressBar>(R.id.progresoHtml)

        web = findViewById(R.id.web)
        web.settings.javaScriptEnabled = false
        web.settings.allowFileAccess = false
        web.settings.allowContentAccess = false
        web.settings.builtInZoomControls = true
        web.settings.displayZoomControls = false
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) =
                !Enlaces.seguro(request.url.toString())

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                progreso.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                progreso.visibility = View.GONE
            }
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (web.canGoBack()) web.goBack() else finish()
            }
        })
        web.loadUrl(url)
    }

    override fun onDestroy() {
        if (::web.isInitialized) {
            web.stopLoading()
            web.destroy()
        }
        super.onDestroy()
    }
}
