package com.example.meira_3tie_mobile.Home.pertemuan_14

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.meira_3tie_mobile.databinding.ActivityFourteenthBinding
import com.google.android.material.tabs.TabLayoutMediator

class FourteenthActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFourteenthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFourteenthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Pertemuan 14"
            setDisplayHomeAsUpEnabled(true)
        }

        binding.viewPager.adapter = FourteenthTabsAdapter(this)
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Capture"
                1 -> "QR Code"
                else -> "Scan"
            }
        }.attach()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
