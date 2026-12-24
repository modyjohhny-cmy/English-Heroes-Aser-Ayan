
package com.englishheroes.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Color.rgb(245, 249, 255))

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER_HORIZONTAL
        layout.setPadding(24, 35, 24, 30)

        scroll.addView(layout)

        val title = TextView(this)
        title.text = "🌟 ENGLISH HEROES"
        title.textSize = 29f
        title.setTextColor(Color.rgb(45, 75, 150))
        title.gravity = Gravity.CENTER
        title.setPadding(0, 20, 0, 10)
        layout.addView(title)

        val subtitle = TextView(this)
        subtitle.text = "Welcome Aser & Ayan! 🚀"
        subtitle.textSize = 23f
        subtitle.setTextColor(Color.rgb(230, 110, 60))
        subtitle.gravity = Gravity.CENTER
        subtitle.setPadding(0, 10, 0, 30)
        layout.addView(subtitle)

        addSection(layout, "🔤 Learn ABC", "Learn English Letters")
        addSection(layout, "🔢 Numbers", "Learn Numbers")
        addSection(layout, "🎨 Colors & Shapes", "Discover Colors")
        addSection(layout, "🐶 Animals", "Meet the Animals")
        addSection(layout, "🎮 Fun Games", "Play and Learn")
        addSection(layout, "🏆 My Rewards", "Collect Your Stars")

        setContentView(scroll)
    }

    private fun addSection(
        layout: LinearLayout,
        title: String,
        description: String
    ) {
        val button = Button(this)
        button.text = "$title\n$description"
        button.textSize = 18f
        button.isAllCaps = false
        button.setTextColor(Color.WHITE)
        button.setBackgroundColor(Color.rgb(75, 130, 220))

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            100
        )
        params.setMargins(0, 10, 0, 10)

        layout.addView(button, params)
    }
}
