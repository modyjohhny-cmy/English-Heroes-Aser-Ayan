package com.englishheroes.app

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import java.util.Locale
import kotlin.random.Random

data class Word(val word:String,val arabic:String,val category:String,val emoji:String,val example:String)

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private val prefs by lazy { getSharedPreferences("heroes_progress", MODE_PRIVATE) }
    private val words = mutableListOf<Word>()
    private var child = "Aser"
    private var age = 7
    private var selectedCategory = "Animals"
    private var current = 0
    private var score = 0
    private var quizItems = listOf<Word>()
    private var quizIndex = 0
    private var quizScore = 0
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        loadWords()
        showHome()
    }
    override fun onInit(status:Int) { if(status == TextToSpeech.SUCCESS) tts.language = Locale.US }
    override fun onDestroy() { if (::tts.isInitialized) tts.shutdown(); super.onDestroy() }

    private fun loadWords() {
        val json = assets.open("word_bank.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(json)
        for(i in 0 until arr.length()) {
            val o=arr.getJSONObject(i)
            words.add(Word(o.getString("word"),o.getString("arabic"),o.getString("category"),o.getString("emoji"),o.getString("example")))
        }
    }
    private fun setup(title:String, subtitle:String="") {
        root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(22,18,22,22); setBackgroundColor(0xFFFFF7E8.toInt()) }
        val scroll=ScrollView(this)
        val content=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER_HORIZONTAL }
        val top=TextView(this).apply { text="🦸 ENGLISH HEROES"; textSize=24f; setTextColor(0xFF26345D.toInt()); gravity=Gravity.CENTER; setPadding(4,8,4,12); typeface=android.graphics.Typeface.DEFAULT_BOLD }
        content.addView(top)
        if(title.isNotEmpty()) content.addView(label(title,23f,0xFF26345D.toInt()))
        if(subtitle.isNotEmpty()) content.addView(label(subtitle,14f,0xFF65708B.toInt()))
        scroll.addView(content); root.addView(scroll); setContentView(root)
        root.tag=content
    }
    private fun panel(): LinearLayout = root.tag as LinearLayout
    private fun label(s:String,size:Float,color:Int=0xFF26345D.toInt())=TextView(this).apply { text=s; textSize=size; setTextColor(color); gravity=Gravity.CENTER; setPadding(8,8,8,8) }
    private fun button(s:String, action:()->Unit) {
        val b=Button(this).apply { text=s; textSize=16f; isAllCaps=false; setTextColor(0xFFFFFFFF.toInt()); backgroundTintList=android.content.res.ColorStateList.valueOf(0xFF5268C8.toInt()); setPadding(10,8,10,8); setOnClickListener { animate().scaleX(0.96f).scaleY(0.96f).setDuration(70).withEndAction { animate().scaleX(1f).scaleY(1f).setDuration(100).start(); action() }.start() } }
        panel().addView(b, LinearLayout.LayoutParams(-1,-2).apply { setMargins(4,6,4,6) })
    }
    private fun card(s:String) {
        val t=label(s,18f,0xFF28365D.toInt()).apply { setBackgroundColor(0xFFFFFFFF.toInt()); elevation=4f }
        panel().addView(t,LinearLayout.LayoutParams(-1,-2).apply { setMargins(4,8,4,8) })
    }
    private fun showHome() {
        setup("Choose your hero","Learn • Play • Earn stars")
        card("Welcome to your learning adventure!")
        button("🦁 Aser • Age 7") { child="Aser"; age=7; showDashboard() }
        button("🐯 Ayan • Age 5") { child="Ayan"; age=5; showDashboard() }
        button("👨‍👩‍👦 Parent dashboard") { showParent() }
        card("More than ${words.size} English words with Arabic meanings and examples")
    }
    private fun showDashboard() {
        val stars=prefs.getInt("${child}_stars",0)
        setup("Hello, $child! 🌟","Age $age • Your own learning world")
        card("⭐ $stars stars     🏆 ${prefs.getInt("${child}_lessons",0)} lessons completed")
        button("🗺️ My adventure map") { showSubjects() }
        button("🎮 Quick challenge") { startQuiz(words.shuffled().take(if(age==5)5 else 8)) }
        button("🎁 My rewards") { showRewards() }
        button("👨‍👩‍👦 Parent dashboard") { showParent() }
        button("Switch hero") { showHome() }
    }
    private fun showSubjects() {
        setup("Choose a learning world","Complete a lesson, then pass a quiz to earn stars")
        val categories=words.map{it.category}.distinct()
        categories.forEachIndexed { i,c ->
            val count=words.count{it.category==c}
            button("${listOf("🐾","🍎","🔬","🏠","🔢","🎯","🚗")[i%7]} $c  •  $count words") { selectedCategory=c; showLessonList() }
        }
        button("⬅ Back") { showDashboard() }
    }
    private fun showLessonList() {
        val list=words.filter{it.category==selectedCategory}
        setup(selectedCategory,"Pick a word lesson • ${list.size} words")
        val batch=list.chunked(10)
        batch.forEachIndexed { i, group ->
            button("Lesson ${i+1} • ${group.first().word} to ${group.last().word}") { current=i*10; showFlashcard() }
        }
        button("⬅ Worlds") { showSubjects() }
    }
    private fun showFlashcard() {
        val list=words.filter{it.category==selectedCategory}
        if(current>=list.size) current=0
        val w=list[current]
        setup("Word ${current+1} of ${list.size}",selectedCategory)
        card("${w.emoji}\n${w.word}\n${w.arabic}")
        card(w.example)
        button("🔊 Listen") { tts.speak(w.word,TextToSpeech.QUEUE_FLUSH,null,"word") }
        button("Next word ➜") { current++; if(current%10==0 || current>=list.size) showLessonFinish() else showFlashcard() }
        button("⬅ Back to lessons") { showLessonList() }
    }
    private fun showLessonFinish() {
        setup("Amazing work, $child! 🎉","You explored this lesson. Now try the quiz.")
        button("🧠 Take lesson quiz") {
            val list=words.filter{it.category==selectedCategory}
            val start=((current-10).coerceAtLeast(0))
            startQuiz(list.drop(start).take(10).ifEmpty { list.take(10) })
        }
        button("Review words") { showLessonList() }
    }
    private fun startQuiz(items:List<Word>) {
        quizItems=items.shuffled().take(if(age==5)5 else 8); quizIndex=0; quizScore=0; showQuestion()
    }
    private fun showQuestion() {
        if(quizIndex>=quizItems.size) { finishQuiz(); return }
        val w=quizItems[quizIndex]
        setup("Challenge ${quizIndex+1} / ${quizItems.size}","Choose the correct English word for: ${w.arabic}")
        card("❓  ${w.emoji}")
        val choices=(listOf(w)+words.filter{it.category==w.category && it.word!=w.word}.shuffled().take(2)).shuffled()
        choices.forEach { option -> button(option.word) { if(option.word==w.word) quizScore++; quizIndex++; showQuestion() } }
        button("🔊 Hear the word") { tts.speak(w.word,TextToSpeech.QUEUE_FLUSH,null,"quiz") }
    }
    private fun finishQuiz() {
        val passed=quizScore >= (quizItems.size*0.7).toInt().coerceAtLeast(1)
        if(passed) {
            val old=prefs.getInt("${child}_stars",0)
            prefs.edit().putInt("${child}_stars",old+3).putInt("${child}_lessons",prefs.getInt("${child}_lessons",0)+1).putInt("${child}_best",maxOf(prefs.getInt("${child}_best",0),quizScore)).apply()
        }
        setup(if(passed)"LEVEL CLEARED! 🏆" else "Good try! 💪","You got $quizScore out of ${quizItems.size}")
        card(if(passed)"🌟 +3 stars earned! Keep going!" else "Practice again and you can earn 3 stars.")
        button("Try again") { startQuiz(quizItems) }
        button("Back to worlds") { showSubjects() }
        button("Home") { showDashboard() }
    }
    private fun showRewards() {
        setup("My treasure chest 🎁","Stars are saved on this device")
        val n=prefs.getInt("${child}_stars",0)
        card("⭐ $n stars")
        card(if(n>=30)"🏆 English Hero Champion!" else if(n>=15)"🥇 Super Learner!" else if(n>=5)"🥈 Rising Star!" else "🌱 Your adventure is just beginning!")
        button("Earn more stars") { showSubjects() }
        button("Back") { showDashboard() }
    }
    private fun showParent() {
        setup("Parent dashboard 👨‍👩‍👦","Progress is stored locally on this device")
        listOf("Aser","Ayan").forEach { name ->
            card("$name • ⭐ ${prefs.getInt("${name}_stars",0)} stars • ${prefs.getInt("${name}_lessons",0)} lessons • Best quiz ${prefs.getInt("${name}_best",0)}")
        }
        card("Learning library: ${words.size} vocabulary entries across ${words.map{it.category}.distinct().size} worlds.")
        card("Tip: ask your child to say each word aloud, then use the lesson quiz to check recall.")
        button("Home") { showHome() }
    }
}
