package com.example.meira_3tie_mobile.Home.pertemuan_14

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class FourteenthTabsAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment = when (position) {
        0 -> TabCaptureFragment()
        1 -> TabQrcodeFragment()
        2 -> TabScanFragment()
        else -> throw IllegalArgumentException("Tab tidak ditemukan: " + position)
    }
}
