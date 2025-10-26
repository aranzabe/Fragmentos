package com.example.fragmentos

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.example.fragmentos.databinding.ActivityMainBinding
import kotlin.getValue
import kotlin.toString

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    private val mainViewModel: MainViewModel by viewModels()

    private lateinit var navController: NavController


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //setContentView(R.layout.activity_main)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager.findFragmentById(R.id.miFragContainer) as NavHostFragment
        navController = navHostFragment.navController

        binding.btnCargarF1.setOnClickListener {
            navController.navigate(R.id.fragmentoA)
        }

        binding.btCargarF2.setOnClickListener {
            navController.navigate(R.id.fragmentoB)
        }

        mainViewModel.textoCompartido.observe(this) {
            binding.txtMain.text = it
        }

        mainViewModel.myResponseUsuarioMain.observe(this) {
            binding.txtMain.text = it.toString()
        }
    }
}