package com.example.cnnyoutubeviewer

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        // Check whether the tablet detail container exists
        val isTablet =
            findViewById<android.view.View>(
                R.id.detailContainer
            ) != null

        if (savedInstanceState == null) {

            // Display video list on both phone and tablet
            supportFragmentManager.beginTransaction()
                .replace(
                    R.id.fragmentContainer,
                    VideoListFragment()
                )
                .commit()

            // On tablets, also display the detail fragment
            if (isTablet) {
                supportFragmentManager.beginTransaction()
                    .replace(
                        R.id.detailContainer,
                        VideoDetailFragment()
                    )
                    .commit()
            }
        }
    }
}
