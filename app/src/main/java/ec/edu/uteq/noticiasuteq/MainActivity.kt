package ec.edu.uteq.noticiasuteq

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import ec.edu.uteq.noticiasuteq.databinding.ActivityMainBinding
import ec.edu.uteq.noticiasuteq.revistas.ui.RevistasCientificasFragment
import ec.edu.uteq.noticiasuteq.ui.NoticiasFragment
import ec.edu.uteq.noticiasuteq.ui.RevistasFragment
import ec.edu.uteq.noticiasuteq.ui.VideosFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.navegacion.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_noticias -> mostrar(NoticiasFragment())
                R.id.nav_videos -> mostrar(VideosFragment())
                R.id.nav_revistas -> mostrar(RevistasFragment())
                R.id.nav_cientificas -> mostrar(RevistasCientificasFragment())
                else -> return@setOnItemSelectedListener false
            }
            true
        }

        if (savedInstanceState == null) {
            binding.navegacion.selectedItemId = R.id.nav_noticias
        }
    }

    private fun mostrar(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.contenedor, fragment)
            .commit()
    }
}
