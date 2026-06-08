package com.moneybunny.app.ui

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.moneybunny.app.MoneyBunnyApp
import com.moneybunny.app.R
import com.moneybunny.app.databinding.ActivityMainBinding
import com.moneybunny.app.util.BirthdayDialog
import com.moneybunny.app.util.BudgetCheckWorker
import com.moneybunny.app.viewmodel.MainViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    val viewModel: MainViewModel by viewModels {
        MainViewModel.Factory((application as MoneyBunnyApp).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Navigation
        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        binding.bottomNav.setupWithNavController(navHost.navController)

        // Schedule daily budget check
        BudgetCheckWorker.schedule(this)

        // 💖 Show birthday surprise on very first launch
        BirthdayDialog.showIfNeeded(this, supportFragmentManager)
    }
}
