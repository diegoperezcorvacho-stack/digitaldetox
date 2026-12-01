package com.tuusuario.digitaldetox

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity() {

    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tabLayout = findViewById(R.id.tabLayout)
        viewPager = findViewById(R.id.viewPager)

        val adapter = ViewPagerAdapter(this)
        viewPager.adapter = adapter

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = getString(R.string.tab_real)
                    tab.setIcon(R.drawable.ic_moon)
                }
                1 -> {
                    tab.text = getString(R.string.tab_demo)
                    tab.setIcon(R.drawable.ic_bolt)
                }
                2 -> {
                    tab.text = getString(R.string.tab_avatar)
                    tab.setIcon(R.drawable.ic_relax)
                }
            }
        }.attach()
    }
}
