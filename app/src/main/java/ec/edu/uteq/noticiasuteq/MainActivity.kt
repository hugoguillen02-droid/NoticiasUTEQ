package ec.edu.uteq.noticiasuteq

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.google.android.material.navigation.NavigationView
import ec.edu.uteq.noticiasuteq.databinding.ActivityMainBinding
import ec.edu.uteq.noticiasuteq.menu.ClientesFragment
import ec.edu.uteq.noticiasuteq.menu.DetalleFragment
import ec.edu.uteq.noticiasuteq.menu.HomeFragment
import ec.edu.uteq.noticiasuteq.menu.ProductosFragment
import ec.edu.uteq.noticiasuteq.menu.TiktokFragment
import ec.edu.uteq.noticiasuteq.revistas.RevistasActivity
import ec.edu.uteq.noticiasuteq.ui.NoticiasFragment
import ec.edu.uteq.noticiasuteq.ui.RevistasFragment
import ec.edu.uteq.noticiasuteq.ui.VideosFragment

/**
 * Actividad principal con menú lateral.
 * DrawerLayout contiene la Toolbar y el contenedor de fragments (content_frame)
 * y el NavigationView con la cabecera y las opciones de res/menu/drawer_menu.xml.
 * Al elegir una opción se reemplaza el fragment con FragmentManager y
 * FragmentTransaction, sin abrir otra Activity.
 */
class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var toggle: ActionBarDrawerToggle

    /** Título de la sección activa; se guarda para conservarlo al rotar la pantalla. */
    private var tituloSeccion: CharSequence = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsets()

        // Toolbar como barra de la app
        setSupportActionBar(binding.toolbar)

        // Botón ☰ que abre y cierra el menú lateral
        toggle = ActionBarDrawerToggle(
            this, binding.drawerLayout, binding.toolbar,
            R.string.abrir_menu, R.string.cerrar_menu
        )
        toggle.drawerArrowDrawable.color = ContextCompat.getColor(this, R.color.blanco)
        toggle.setHomeAsUpIndicator(R.drawable.ic_flecha_atras_blanca)
        toggle.toolbarNavigationClickListener = View.OnClickListener { supportFragmentManager.popBackStack() }
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Evento de selección de las opciones del menú
        binding.navView.setNavigationItemSelectedListener(this)

        // Cuando se abre o se cierra el Detalle, cambia ☰ por ← y viceversa
        supportFragmentManager.addOnBackStackChangedListener { actualizarIndicador() }

        configurarBotonAtras()

        if (savedInstanceState == null) {
            // Primera vez: se muestra Inicio, o la sección pedida por otra pantalla
            abrirSeccion(intent.getIntExtra(EXTRA_SECCION, R.id.nav_inicio))
        } else {
            // Al rotar, el FragmentManager ya restauró el fragment; solo se recupera el título
            tituloSeccion = savedInstanceState.getCharSequence(ESTADO_TITULO, getString(R.string.menu_inicio))
            actualizarIndicador()
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.nav_cientificas) {
            // Las revistas científicas tienen sus propias pantallas (Activities con Intent)
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            startActivity(Intent(this, RevistasActivity::class.java))
            return false
        }
        abrirSeccion(item.itemId)
        return true
    }

    /** Reemplaza el contenido principal por el fragment de la opción elegida. */
    private fun abrirSeccion(idOpcion: Int) {
        val fragment: Fragment = when (idOpcion) {
            R.id.nav_clientes -> ClientesFragment()
            R.id.nav_productos -> ProductosFragment()
            R.id.nav_noticias -> NoticiasFragment()
            R.id.nav_revistas -> RevistasFragment()
            R.id.nav_videos -> VideosFragment()
            R.id.nav_tiktok -> TiktokFragment()
            else -> HomeFragment()
        }
        val id = if (fragment is HomeFragment) R.id.nav_inicio else idOpcion

        // Si había un Detalle abierto, se descarta antes de cambiar de sección
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.beginTransaction()
            .replace(R.id.content_frame, fragment)
            .commit()

        // Opción marcada, título de la Toolbar y cierre automático del menú
        binding.navView.setCheckedItem(id)
        tituloSeccion = binding.navView.menu.findItem(id).title ?: getString(R.string.app_name)
        supportActionBar?.title = tituloSeccion
        binding.drawerLayout.closeDrawer(GravityCompat.START)
    }

    /** Lo llaman los accesos rápidos de Inicio. */
    fun irASeccion(idOpcion: Int) {
        if (idOpcion == R.id.nav_cientificas) {
            startActivity(Intent(this, RevistasActivity::class.java))
        } else {
            abrirSeccion(idOpcion)
        }
    }

    /** Abre el detalle de un cliente encima de Clientes, guardándolo en la pila de retroceso. */
    fun abrirDetalle(detalle: DetalleFragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.content_frame, detalle)
            .addToBackStack("detalle")
            .commit()
    }

    /** En Detalle se muestra la flecha ← y se bloquea el menú; en las secciones, el botón ☰. */
    private fun actualizarIndicador() {
        val enDetalle = supportFragmentManager.backStackEntryCount > 0
        toggle.isDrawerIndicatorEnabled = !enDetalle
        supportActionBar?.setDisplayHomeAsUpEnabled(enDetalle)
        binding.drawerLayout.setDrawerLockMode(
            if (enDetalle) DrawerLayout.LOCK_MODE_LOCKED_CLOSED else DrawerLayout.LOCK_MODE_UNLOCKED
        )
        supportActionBar?.title = if (enDetalle) getString(R.string.menu_detalle) else tituloSeccion
        if (!enDetalle) toggle.syncState()
    }

    /** Atrás: primero cierra el menú, luego vuelve de Detalle a Clientes y al final sale. */
    private fun configurarBotonAtras() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    binding.drawerLayout.isDrawerOpen(GravityCompat.START) ->
                        binding.drawerLayout.closeDrawer(GravityCompat.START)
                    supportFragmentManager.backStackEntryCount > 0 ->
                        supportFragmentManager.popBackStack()
                    else -> {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        })
    }

    /** Evita que la barra de estado y la de navegación tapen la Toolbar o el contenido. */
    private fun aplicarInsets() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
        ViewCompat.setOnApplyWindowInsetsListener(binding.mainContent) { v, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.updatePadding(left = barras.left, top = barras.top, right = barras.right)
            binding.contentFrame.updatePadding(bottom = barras.bottom)
            insets
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putCharSequence(ESTADO_TITULO, tituloSeccion)
    }

    companion object {
        const val EXTRA_SECCION = "seccion"
        private const val ESTADO_TITULO = "titulo_seccion"
    }
}
