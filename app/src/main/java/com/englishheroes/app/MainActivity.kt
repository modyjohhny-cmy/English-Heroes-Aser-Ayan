package com.englishheroes.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.Context

class MainActivity : Activity() {

    private val prefs by lazy { getSharedPreferences("english_heroes_progress", Context.MODE_PRIVATE) }
    private val navy = Color.rgb(35, 48, 100)
    private val blue = Color.rgb(65, 135, 235)
    private val orange = Color.rgb(245, 155, 55)
    private val pageColor = Color.rgb(242, 247, 255)

    private var currentChild = ""
    private var currentSubject: Subject? = null
    private var wordIndex = 0
    private var quizIndex = 0
    private var quizCorrect = 0
    private var quizWords: List<Word> = emptyList()

    data class Word(
        val english: String,
        val arabic: String,
        val emoji: String,
        val example: String
    )

    data class Subject(
        val id: String,
        val title: String,
        val subtitle: String,
        val emoji: String,
        val words: List<Word>
    )

    private val subjects = listOf(
        Subject("english", "English World", "First words and everyday English", "🔤", listOf(
            Word("Apple", "تفاحة", "🍎", "I eat an apple."),
            Word("Book", "كتاب", "📘", "This is my book."),
            Word("House", "منزل", "🏠", "My house is big."),
            Word("Water", "ماء", "💧", "I drink water."),
            Word("Friend", "صديق", "🧑‍🤝‍🧑", "You are my friend."),
            Word("School", "مدرسة", "🏫", "I go to school.")
        )),
        Subject("numbers", "Math & Numbers", "Counting and simple maths", "🔢", listOf(
            Word("One", "واحد", "1️⃣", "I have one ball."),
            Word("Two", "اثنان", "2️⃣", "I see two cats."),
            Word("Three", "ثلاثة", "3️⃣", "Three little birds."),
            Word("Four", "أربعة", "4️⃣", "Four wheels on a car."),
            Word("Five", "خمسة", "5️⃣", "Give me five."),
            Word("Ten", "عشرة", "🔟", "I can count to ten.")
        )),
        Subject("animals", "Animals & Nature", "Discover the living world", "🐾", listOf(
            Word("Cat", "قطة", "🐱", "The cat says meow."),
            Word("Dog", "كلب", "🐶", "The dog can run."),
            Word("Elephant", "فيل", "🐘", "An elephant is big."),
            Word("Bird", "طائر", "🐦", "A bird can fly."),
            Word("Fish", "سمكة", "🐟", "A fish can swim."),
            Word("Tree", "شجرة", "🌳", "The tree is green.")
        )),
        Subject("colors", "Colors & Shapes", "Learn colors and shapes", "🎨", listOf(
            Word("Red", "أحمر", "🟥", "The apple is red."),
            Word("Blue", "أزرق", "🟦", "The sky is blue."),
            Word("Yellow", "أصفر", "🟨", "The sun is yellow."),
            Word("Green", "أخضر", "🟩", "The leaf is green."),
            Word("Circle", "دائرة", "⚪", "A ball is like a circle."),
            Word("Star", "نجمة", "⭐", "I can draw a star.")
        )),
        Subject("science", "Little Scientists", "Explore our amazing world", "🔬", listOf(
            Word("Sun", "الشمس", "☀️", "The sun gives us light."),
            Word("Moon", "القمر", "🌙", "The moon shines at night."),
            Word("Heart", "قلب", "❤️", "The heart pumps blood."),
            Word("Eyes", "عيون", "👀", "We see with our eyes."),
            Word("Rain", "مطر", "🌧️", "Rain comes from clouds."),
            Word("Plant", "نبات", "🌱", "A plant needs water.")
        )),
        Subject("daily", "My Daily World", "Useful words for everyday life", "🏡", listOf(
            Word("Morning", "الصباح", "🌅", "Good morning!"),
            Word("Family", "عائلة", "👨‍👩‍👦", "I love my family."),
            Word("Food", "طعام", "🍽️", "Food gives us energy."),
            Word("Shoes", "حذاء", "👟", "I wear my shoes."),
            Word(" please", "من فضلك", "🙏", "Please help me."),
            Word("Thank you", "شكراً", "💛", "Thank you, teacher.")
        ))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showWelcome()
    }

    private fun showWelcome() {
        val page = page()
        addSpace(page, 34)
        addCentered(page, "🌟 ENGLISH HEROES 🌟", 28f, navy, true)
        addCentered(page, "THE LEARNING ADVENTURE", 15f, orange, true)
        addSpace(page, 22)
        addCentered(page, "Who is ready to learn and play?", 19f, navy, true)
        addSpace(page, 20)
        addPlayerButton(page, "🦸", "أسر  |  ASER", "Age 7", blue) {
            currentChild = "Aser"
            showDashboard()
        }
        addPlayerButton(page, "👮", "أيان  |  AYAN", "Age 5", orange) {
            currentChild = "Ayan"
            showDashboard()
        }
        addSpace(page, 18)
        addCentered(page, "LEARN  •  PLAY  •  GROW! 🚀", 16f, navy, true)
        setContentView(wrap(page))
    }

    private fun showDashboard() {
        val page = page()
        topBar(page, "🌟 ENGLISH HEROES", "Switch child") { showWelcome() }
        addCentered(page, "Welcome, $currentChild! 🎉", 24f, navy, true)
        addCentered(page, if (currentChild == "Aser") "Your learning level: Explorer" else "Your learning level: Little Star", 15f, Color.DKGRAY, false)
        addSpace(page, 14)

        val stars = getStars()
        val completed = getCompleted()
        val total = subjects.size
        val progress = (completed.size * 100 / total)
        val summary = card()
        addCentered(summary, "⭐ $stars STARS", 23f, orange, true)
        addCentered(summary, "🏅 $progress% SCHOOL PROGRESS", 16f, navy, true)
        page.addView(summary)
        addSpace(page, 12)
        addText(page, "CHOOSE A CLASS", 20f, navy, true)
        subjects.forEach { subject ->
            val done = completed.contains(subject.id)
            val button = bigButton("${subject.emoji}  ${subject.title}\n${if (done) "✅ Completed • Play again" else subject.subtitle}")
            button.setOnClickListener {
                currentSubject = subject
                wordIndex = 0
                showLesson()
            }
            page.addView(button)
        }
        val rewards = bigButton("🏆 MY REWARDS\nSee your stars and achievements")
        rewards.setOnClickListener { showRewards() }
        page.addView(rewards)
        setContentView(wrap(page))
    }

    private fun showLesson() {
        val subject = currentSubject ?: return
        if (wordIndex >= subject.words.size) {
            startQuiz()
            return
        }
        val word = subject.words[wordIndex]
        val page = page()
        topBar(page, subject.title, "Back to classes") { showDashboard() }
        addCentered(page, "LESSON ${wordIndex + 1} OF ${subject.words.size}", 15f, orange, true)
        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        progress.max = subject.words.size
        progress.progress = wordIndex + 1
        page.addView(progress, LinearLayout.LayoutParams(-1, dp(12)))
        addSpace(page, 22)

        val lessonCard = card()
        addCentered(lessonCard, word.emoji, 68f, navy, false)
        addCentered(lessonCard, word.english.trim(), 32f, blue, true)
        addCentered(lessonCard, word.arabic, 25f, orange, true)
        addCentered(lessonCard, word.example, 18f, navy, false)
        page.addView(lessonCard)
        addSpace(page, 18)

        val speak = bigButton("🔊 HEAR THE WORD")
        speak.setOnClickListener { speakWord(word.english.trim()) }
        page.addView(speak)

        val next = bigButton(if (wordIndex == subject.words.lastIndex) "START THE CHALLENGE 🎯" else "NEXT WORD ➜")
        next.setOnClickListener {
            wordIndex++
            showLesson()
        }
        page.addView(next)
        setContentView(wrap(page))
    }

    private fun startQuiz() {
        val subject = currentSubject ?: return
        quizWords = subject.words.shuffled().take(5)
        quizIndex = 0
        quizCorrect = 0
        showQuizQuestion()
    }

    private fun showQuizQuestion() {
        if (quizIndex >= quizWords.size) {
            finishQuiz()
            return
        }
        val subject = currentSubject ?: return
        val answer = quizWords[quizIndex]
        val page = page()
        topBar(page, "🎯 ${subject.title} Challenge", "Exit challenge") { showDashboard() }
        addCentered(page, "QUESTION ${quizIndex + 1} OF ${quizWords.size}", 16f, orange, true)
        addSpace(page, 16)
        addCentered(page, "Which word matches this picture?", 20f, navy, true)
        addCentered(page, answer.emoji, 76f, navy, false)
        val choices = (listOf(answer) + subject.words.filter { it != answer }.shuffled().take(2)).shuffled()
        choices.forEach { choice ->
            val b = bigButton(choice.english.trim())
            b.setOnClickListener {
                if (choice == answer) {
                    quizCorrect++
                    Toast.makeText(this, "Amazing! ⭐ Correct answer", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Good try! The answer is ${answer.english.trim()}", Toast.LENGTH_SHORT).show()
                }
                quizIndex++
                showQuizQuestion()
            }
            page.addView(b)
        }
        setContentView(wrap(page))
    }

    private fun finishQuiz() {
        val subject = currentSubject ?: return
        val page = page()
        addSpace(page, 35)
        addCentered(page, if (quizCorrect >= 3) "🎉 AMAZING WORK! 🎉" else "👏 GOOD TRY! 👏", 27f, navy, true)
        addCentered(page, "You got $quizCorrect out of ${quizWords.size} correct", 20f, blue, true)
        if (quizCorrect >= 3) {
            val completed = getCompleted().toMutableSet()
            if (!completed.contains(subject.id)) {
                completed.add(subject.id)
                prefs.edit().putStringSet(completedKey(), completed).apply()
                prefs.edit().putInt(starsKey(), getStars() + quizCorrect * 2).apply()
                addCentered(page, "⭐ ${quizCorrect * 2} stars earned!", 23f, orange, true)
            } else {
                addCentered(page, "You already earned stars for this class. Keep practising!", 16f, navy, false)
            }
            addCentered(page, "Class completed: ${subject.title}", 17f, navy, true)
        } else {
            addCentered(page, "Try again to earn your stars. You can do it!", 17f, navy, false)
        }
        addSpace(page, 20)
        val again = bigButton("TRY AGAIN 🔁")
        again.setOnClickListener { startQuiz() }
        page.addView(again)
        val home = bigButton("BACK TO MY SCHOOL 🏫")
        home.setOnClickListener { showDashboard() }
        page.addView(home)
        setContentView(wrap(page))
    }

    private fun showRewards() {
        val page = page()
        topBar(page, "🏆 MY REWARDS", "Back to school") { showDashboard() }
        addCentered(page, "⭐ ${getStars()} STARS", 30f, orange, true)
        addSpace(page, 10)
        addCentered(page, "Classes completed", 19f, navy, true)
        subjects.forEach { subject ->
            val done = getCompleted().contains(subject.id)
            addCentered(page, "${if (done) "🏅" else "🔒"} ${subject.title}", 17f, if (done) blue else Color.GRAY, true)
        }
        setContentView(wrap(page))
    }

    private fun addPlayerButton(parent: LinearLayout, emoji: String, name: String, age: String, color: Int, action: () -> Unit) {
        val b = bigButton("$emoji  $name\n$age  •  START ADVENTURE")
        b.background = rounded(color, 22)
        b.setTextColor(Color.WHITE)
        b.setOnClickListener { action() }
        parent.addView(b)
    }

    private fun topBar(parent: LinearLayout, title: String, back: String, action: () -> Unit) {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        val heading = text(title, 19f, navy, true)
        row.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        val button = Button(this)
        button.text = back
        button.textSize = 11f
        button.isAllCaps = false
        button.setOnClickListener { action() }
        row.addView(button)
        parent.addView(row)
        addSpace(parent, 12)
    }

    private fun page(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(20), dp(18), dp(24))
        setBackgroundColor(pageColor)
    }

    private fun wrap(content: View): ScrollView = ScrollView(this).apply {
        setFillViewport(true)
        addView(content)
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(dp(15), dp(18), dp(15), dp(18))
        background = rounded(Color.WHITE, 24)
    }

    private fun bigButton(label: String): Button = Button(this).apply {
        text = label
        textSize = 16f
        isAllCaps = false
        setTextColor(navy)
        background = rounded(Color.rgb(220, 235, 255), 20)
        val p = LinearLayout.LayoutParams(-1, dp(76))
        p.setMargins(0, 0, 0, dp(11))
        layoutParams = p
    }

    private fun addCentered(parent: LinearLayout, value: String, size: Float, color: Int, bold: Boolean) {
        val v = text(value, size, color, bold)
        v.gravity = Gravity.CENTER
        v.setPadding(0, dp(5), 0, dp(5))
        parent.addView(v)
    }

    private fun addText(parent: LinearLayout, value: String, size: Float, color: Int, bold: Boolean) {
        val v = text(value, size, color, bold)
        v.setPadding(0, dp(8), 0, dp(8))
        parent.addView(v)
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun getStars(): Int = prefs.getInt(starsKey(), 0)
    private fun getCompleted(): Set<String> = prefs.getStringSet(completedKey(), emptySet()) ?: emptySet()
    private fun starsKey() = "stars_$currentChild"
    private fun completedKey() = "completed_$currentChild"

    private var tts: android.speech.tts.TextToSpeech? = null

    private fun speakWord(value: String) {
        if (tts == null) {
            tts = android.speech.tts.TextToSpeech(this) { status ->
                if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                    tts?.language = java.util.Locale.US
                    tts?.speak(value, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "word")
                } else {
                    Toast.makeText(this, "Speech is not available on this device.", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            tts?.speak(value, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "word")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
