
package com.englishheroes.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private var aserStars = 0
    private var ayanStars = 0
    private val navy = Color.rgb(35, 48, 100)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun showHome() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Color.rgb(242, 247, 255))

        val page = LinearLayout(this)
        page.orientation = LinearLayout.VERTICAL
        page.setPadding(dp(18), dp(25), dp(18), dp(25))
        scroll.addView(page)

        val logo = text("🌟 ENGLISH HEROES 🌟", 27f, navy, true)
        logo.gravity = Gravity.CENTER
        page.addView(logo)

        val subtitle = text("ASER & AYAN", 21f, Color.rgb(230, 105, 45), true)
        subtitle.gravity = Gravity.CENTER
        subtitle.setPadding(0, dp(8), 0, dp(22))
        page.addView(subtitle)

        val battle = LinearLayout(this)
        battle.orientation = LinearLayout.HORIZONTAL
        battle.gravity = Gravity.CENTER
        battle.background = rounded(Color.WHITE, 24)
        battle.setPadding(dp(8), dp(18), dp(8), dp(18))

        val aser = playerCard("🦸", "ASER", aserStars, Color.rgb(55, 125, 235))
        val versus = text("VS", 25f, Color.rgb(230, 90, 55), true)
        versus.gravity = Gravity.CENTER
        val ayan = playerCard("👮", "AYAN", ayanStars, Color.rgb(240, 145, 35))

        battle.addView(aser, LinearLayout.LayoutParams(0, -2, 1f))
        battle.addView(versus, LinearLayout.LayoutParams(dp(42), -2))
        battle.addView(ayan, LinearLayout.LayoutParams(0, -2, 1f))
        page.addView(battle)

        val leader = when {
            aserStars > ayanStars -> "🏆 ASER IS WINNING!"
            ayanStars > aserStars -> "🏆 AYAN IS WINNING!"
            else -> "🤝 IT'S A DRAW!"
        }

        val status = text(leader, 21f, navy, true)
        status.gravity = Gravity.CENTER
        status.setPadding(0, dp(20), 0, dp(20))
        page.addView(status)

        val heading = text("CHOOSE YOUR ADVENTURE 🎯", 20f, navy, true)
        heading.setPadding(0, dp(10), 0, dp(15))
        page.addView(heading)

        addGame(page, "🔤 ABC WORLD", "Learn English Letters")
        addGame(page, "🔢 NUMBERS", "Count and Learn")
        addGame(page, "🎨 COLORS & SHAPES", "Discover New Colors")
        addGame(page, "🐶 ANIMALS", "Meet the Animals")
        addGame(page, "🎮 FUN GAMES", "Play and Earn Stars")
        addGame(page, "🏆 MY REWARDS", "Collect Your Medals")

        val footer = text("LEARN • PLAY • WIN! 🚀", 18f, navy, true)
        footer.gravity = Gravity.CENTER
        footer.setPadding(0, dp(22), 0, 0)
        page.addView(footer)

        setContentView(scroll)
    }

    private fun playerCard(
        emoji: String,
        name: String,
        stars: Int,
        color: Int
    ): LinearLayout {
        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.gravity = Gravity.CENTER
        card.setPadding(dp(5), dp(12), dp(5), dp(12))
        card.background = rounded(color, 20)

        addText(card, emoji, 43f, Color.WHITE, true)
        addText(card, name, 19f, Color.WHITE, true)
        addText(card, "⭐ $stars", 17f, Color.WHITE, true)
        addText(card, "HERO", 12f, Color.WHITE, true)

        return card
    }

    private fun addGame(parent: LinearLayout, title: String, desc: String) {
        val button = Button(this)
        button.text = "$title\n$desc"
        button.textSize = 17f
        button.isAllCaps = false
        button.setTextColor(navy)
        button.background = rounded(Color.rgb(220, 235, 255), 20)

        val params = LinearLayout.LayoutParams(-1, dp(82))
        params.setMargins(0, 0, 0, dp(12))
        parent.addView(button, params)

        button.setOnClickListener {
            Toast.makeText(this, "$title - Coming Soon!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun addText(
        parent: LinearLayout,
        value: String,
        size: Float,
        color: Int,
        bold: Boolean
    ) {
        val view = text(value, size, color, bold)
        view.gravity = Gravity.CENTER
        view.setPadding(0, dp(4), 0, dp(4))
        parent.addView(view)
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
