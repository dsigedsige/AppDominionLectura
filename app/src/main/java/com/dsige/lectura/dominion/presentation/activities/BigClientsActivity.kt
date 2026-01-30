package com.dsige.lectura.dominion.presentation.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.dsige.lectura.dominion.helper.setupEdgeToEdge
import com.dsige.lectura.dominion.R
import com.dsige.lectura.dominion.databinding.ActivityBigClientsBinding
import com.dsige.lectura.dominion.helper.Util
import com.dsige.lectura.dominion.presentation.adapters.TabLayoutAdapter
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BigClientsActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityBigClientsBinding.inflate(layoutInflater)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupEdgeToEdge()
        setContentView(binding.root)
        val b = intent.extras
        if (b != null) {
            bindUI(b.getInt("clienteId"))
        }
    }


    private fun bindUI(id: Int) {
        setSupportActionBar(binding.toolbar)
        supportActionBar!!.title = "Grandes Clientes"
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.tabLayout.addTab(binding.tabLayout.newTab().setText(R.string.tab1))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText(R.string.tab4))

        val tabLayoutAdapter =
            TabLayoutAdapter.TabLayoutClient(supportFragmentManager, binding.tabLayout.tabCount, id)
        binding.viewPager.adapter = tabLayoutAdapter
        binding.viewPager.addOnPageChangeListener(TabLayout.TabLayoutOnPageChangeListener(binding.tabLayout))
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
            override fun onTabSelected(tab: TabLayout.Tab) {
                val position = tab.position
                binding.viewPager.currentItem = position
                Util.hideKeyboard(this@BigClientsActivity)
            }
        })
    }
}