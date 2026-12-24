package com.englishheroes.app

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.animation.BounceInterpolator
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import java.util.Locale

 data class Word(val word:String,val arabic:String,val category:String,val emoji:String,val example:String)

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private val prefs by lazy { getSharedPreferences("heroes_progress", MODE_PRIVATE) }
    private val words = mutableListOf<Word>()
    private var child = "Aser"; private var age = 7; private var selectedCategory = "Animals"
    private var current = 0; private var quizItems = listOf<Word>(); private var quizIndex = 0; private var quizScore = 0
    private lateinit var root: LinearLayout; private lateinit var content: LinearLayout
    private val navy = Color.rgb(37,48,91); private val purple = Color.rgb(111,83,220)
    private val palettes = listOf(0xFFFFE5A8.toInt(),0xFFDDF4FF.toInt(),0xFFFFDCE8.toInt(),0xFFE4F8D9.toInt())

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); window.statusBarColor=Color.rgb(91,75,190); window.navigationBarColor=Color.rgb(91,75,190); tts=TextToSpeech(this,this); loadWords(); showHome() }
    override fun onInit(status:Int) { if(status==TextToSpeech.SUCCESS) tts.language=Locale.US }
    override fun onDestroy(){ if(::tts.isInitialized) tts.shutdown(); super.onDestroy() }
    private fun loadWords(){ val arr=JSONArray(assets.open("word_bank.json").bufferedReader().use{it.readText()}); for(i in 0 until arr.length()){ val o=arr.getJSONObject(i); words.add(Word(o.getString("word"),o.getString("arabic"),o.getString("category"),o.getString("emoji"),o.getString("example"))) } }
    private fun rounded(color:Int, radius:Float=26f): GradientDrawable=GradientDrawable().apply{setColor(color);cornerRadius=radius*resources.displayMetrics.density}
    private fun setup(title:String, subtitle:String="") {
        root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(18,12,18,16);background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xFFF5F0FF.toInt(),0xFFFFF8E8.toInt())).apply{cornerRadius=0f}}
        val scroll=ScrollView(this); content=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_HORIZONTAL}
        val brand=TextView(this).apply{text="⭐ ENGLISH HEROES ⭐";textSize=19f;setTextColor(purple);typeface=Typeface.DEFAULT_BOLD;gravity=Gravity.CENTER;setPadding(4,10,4,12)};content.addView(brand)
        if(title.isNotEmpty()) content.addView(TextView(this).apply{text=title;textSize=26f;setTextColor(navy);typeface=Typeface.create("sans-serif-rounded",Typeface.BOLD);gravity=Gravity.CENTER;setPadding(6,6,6,2)})
        if(subtitle.isNotEmpty()) content.addView(TextView(this).apply{text=subtitle;textSize=14f;setTextColor(0xFF77718E.toInt());gravity=Gravity.CENTER;setPadding(8,2,8,12)})
        scroll.addView(content);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));setContentView(root)
    }
    private fun panelView(): LinearLayout=content
    private fun text(s:String,size:Float,color:Int=navy,bold:Boolean=false):TextView=TextView(this).apply{text=s;textSize=size;setTextColor(color);gravity=Gravity.CENTER;typeface=if(bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT;setPadding(8,7,8,7)}
    private fun card(s:String, color:Int=Color.WHITE){ val v=text(s,17f,navy,true).apply{background=rounded(color,24f);elevation=5f};content.addView(v,LinearLayout.LayoutParams(-1,-2).apply{setMargins(2,7,2,7)}) }
    private fun action(s:String, color:Int=purple, onClick:()->Unit){ val b=TextView(this).apply{text=s;textSize=17f;typeface=Typeface.DEFAULT_BOLD;gravity=Gravity.CENTER;setTextColor(Color.WHITE);background=rounded(color,22f);setPadding(14,15,14,15);elevation=4f;setOnClickListener{animate().scaleX(.95f).scaleY(.95f).setDuration(80).withEndAction{animate().scaleX(1f).scaleY(1f).setDuration(100).start();onClick()}.start()}};content.addView(b,LinearLayout.LayoutParams(-1,-2).apply{setMargins(2,6,2,6)}) }
    private fun visual(w:Word):String { val x=w.word.lowercase(); return when { x.contains("elephant")->"🐘";x.contains("lion")->"🦁";x.contains("tiger")->"🐯";x.contains("monkey")->"🐵";x.contains("giraffe")->"🦒";x.contains("zebra")->"🦓";x.contains("bear")->"🐻";x.contains("rabbit")->"🐰";x.contains("cat")->"🐱";x.contains("dog")->"🐶";x.contains("cow")->"🐮";x.contains("sheep")->"🐑";x.contains("horse")->"🐴";x.contains("bird")->"🐦";x.contains("duck")->"🦆";x.contains("fish")->"🐠";x.contains("frog")->"🐸";x.contains("snake")->"🐍";x.contains("butterfly")->"🦋";x.contains("chicken")->"🐔";x.contains("apple")->"🍎";x.contains("banana")->"🍌";x.contains("orange")->"🍊";x.contains("sun")->"☀️";x.contains("moon")->"🌙";x.contains("star")->"⭐";x.contains("car")->"🚗";x.contains("bus")->"🚌";x.contains("train")->"🚆";x.contains("airplane")->"✈️";x.contains("ball")->"⚽";else->w.emoji.takeIf{it!="🐾"}?:"🌟" } }
    private fun bigPicture(w:Word){ val box=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;background=rounded(palettes[(w.word.length+current)%palettes.size],30f);setPadding(14,18,14,18);elevation=5f}
        val art=ImageView(this).apply { scaleType=ImageView.ScaleType.FIT_CENTER; val key=w.word.lowercase().replace(" ","_"); try { setImageDrawable(android.graphics.drawable.Drawable.createFromStream(assets.open("$key.png"),null)) } catch (_:Exception) { setImageDrawable(null) } }
        val fallback=text(visual(w),100f)
        try { assets.open("${w.word.lowercase().replace(" ","_")}.png").close(); box.addView(art,LinearLayout.LayoutParams(-1,(180*resources.displayMetrics.density).toInt())); art.animate().translationY(-9f).setDuration(650).setInterpolator(BounceInterpolator()).withEndAction{art.animate().translationY(0f).setDuration(400).start()}.start() } catch (_:Exception) { box.addView(fallback) }
        box.addView(text(w.word.uppercase(),27f,navy,true));box.addView(text(w.arabic,23f,0xFFDB6C43.toInt(),true));content.addView(box,LinearLayout.LayoutParams(-1,-2).apply{setMargins(2,12,2,12)}) }
    private fun showHome(){setup("Welcome, little heroes!","A magical place to learn, play and shine ✨");card("🦁  Every word is a new adventure!  🚀",0xFFFFE7B5.toInt());action("🦸  Aser's World  •  Age 7",0xFF6D59D9.toInt()){child="Aser";age=7;showDashboard()};action("🐯  Ayan's World  •  Age 5",0xFFEC7D9B.toInt()){child="Ayan";age=5;showDashboard()};action("👨‍👩‍👦  Parents' Corner",0xFF36A7A0.toInt()){showParent()};card("📚 ${words.size}+ words to discover",0xFFDDF4FF.toInt())}
    private fun showDashboard(){val stars=prefs.getInt("${child}_stars",0);setup("Hi, $child! 🌈","Your hero adventure starts here");card("⭐ $stars STARS     🏆 ${prefs.getInt("${child}_lessons",0)} lessons",0xFFFFE5A8.toInt());action("🗺️  Explore Learning Worlds",0xFF6D59D9.toInt()){showSubjects()};action("🎯  Quick Fun Challenge",0xFFEF8A54.toInt()){startQuiz(words.shuffled().take(if(age==5)5 else 8))};action("🎁  My Treasure Chest",0xFF36A7A0.toInt()){showRewards()};action("👨‍👩‍👦  Parents' Corner",0xFF6885C9.toInt()){showParent()};action("🔄  Switch Hero",0xFF8D83A8.toInt()){showHome()}}
    private fun showSubjects(){setup("Choose your world 🌍","Which adventure shall we explore today?");val cats=words.map{it.category}.distinct();cats.forEachIndexed{i,c->val icons=listOf("🐾","🍓","🔬","🏡","🔢","🎨","🚀");action("${icons[i%icons.size]}  $c   •   ${words.count{it.category==c}} words",listOf(0xFF6D59D9.toInt(),0xFFEC7D9B.toInt(),0xFF36A7A0.toInt(),0xFFEF8A54.toInt())[i%4]){selectedCategory=c;showLessonList()}};action("⬅ Back",0xFF8D83A8.toInt()){showDashboard()}}
    private fun showLessonList(){val list=words.filter{it.category==selectedCategory};setup("$selectedCategory 🎈","Pick a mini lesson");list.chunked(10).forEachIndexed{i,g->action("⭐ Adventure ${i+1}   •   ${g.first().word} – ${g.last().word}"){current=i*10;showFlashcard()}};action("⬅ Worlds",0xFF8D83A8.toInt()){showSubjects()}}
    private fun showFlashcard(){val list=words.filter{it.category==selectedCategory};if(current>=list.size)current=0;val w=list[current];setup("Let's discover!","Word ${current+1} of ${list.size}  •  $selectedCategory");bigPicture(w);card("💬 ${w.example}",Color.WHITE);action("🔊  Listen to the word",0xFF36A7A0.toInt()){tts.speak(w.word,TextToSpeech.QUEUE_FLUSH,null,"word")};action(if(current%10==9||current==list.lastIndex)"🎉  Finish this lesson" else "Next word  ➜",0xFF6D59D9.toInt()){current++;if(current%10==0||current>=list.size)showLessonFinish() else showFlashcard()};action("⬅ Lessons",0xFF8D83A8.toInt()){showLessonList()}}
    private fun showLessonFinish(){setup("You are amazing, $child! 🎉","Ready for a little challenge?");card("🌟 You explored a whole set of new words!",0xFFFFE5A8.toInt());action("🧠  Play the lesson quiz",0xFF6D59D9.toInt()){val l=words.filter{it.category==selectedCategory};val start=(current-10).coerceAtLeast(0);startQuiz(l.drop(start).take(10).ifEmpty{l.take(10)})};action("🔁 Review words",0xFF36A7A0.toInt()){showLessonList()}}
    private fun startQuiz(items:List<Word>){quizItems=items.shuffled().take(if(age==5)5 else 8);quizIndex=0;quizScore=0;showQuestion()}
    private fun showQuestion(){if(quizIndex>=quizItems.size){finishQuiz();return};val w=quizItems[quizIndex];setup("Fun Challenge 🎯","Question ${quizIndex+1} of ${quizItems.size}");card("Which word means:  ${w.arabic}?",0xFFFFE5A8.toInt());val art=ImageView(this).apply { scaleType=ImageView.ScaleType.FIT_CENTER; try { setImageDrawable(android.graphics.drawable.Drawable.createFromStream(assets.open("${w.word.lowercase().replace(" ","_")}.png"),null)) } catch (_:Exception) { } }; content.addView(art,LinearLayout.LayoutParams(-1,(130*resources.displayMetrics.density).toInt()));val choices=(listOf(w)+words.filter{it.category==w.category&&it.word!=w.word}.shuffled().take(2)).shuffled();choices.forEachIndexed{i,o->action("${listOf("🅰️","🅱️","🆎")[i]}   ${o.word}",listOf(0xFF6D59D9.toInt(),0xFFEC7D9B.toInt(),0xFF36A7A0.toInt())[i]){if(o.word==w.word)quizScore++;quizIndex++;showQuestion()}};action("🔊 Hear it",0xFFEF8A54.toInt()){tts.speak(w.word,TextToSpeech.QUEUE_FLUSH,null,"quiz")}}
    private fun finishQuiz(){val passed=quizScore>=(quizItems.size*.7).toInt().coerceAtLeast(1);if(passed)prefs.edit().putInt("${child}_stars",prefs.getInt("${child}_stars",0)+3).putInt("${child}_lessons",prefs.getInt("${child}_lessons",0)+1).putInt("${child}_best",maxOf(prefs.getInt("${child}_best",0),quizScore)).apply();setup(if(passed)"SUPER HERO! 🏆" else "Great try! 💪","You got $quizScore / ${quizItems.size}");card(if(passed)"🎊 +3 shiny stars! 🎊" else "🌱 Practice makes you stronger!");action("🔁 Try again",0xFF6D59D9.toInt()){startQuiz(quizItems)};action("🌍 Back to worlds",0xFF36A7A0.toInt()){showSubjects()};action("🏠 Home",0xFF8D83A8.toInt()){showDashboard()}}
    private fun showRewards(){val n=prefs.getInt("${child}_stars",0);setup("Treasure Chest 🎁","Look at all the stars you've earned!");card("⭐  $n  ⭐",0xFFFFE5A8.toInt());card(if(n>=30)"🏆 English Hero Champion!" else if(n>=15)"🥇 Super Learner!" else if(n>=5)"🥈 Rising Star!" else "🌱 Your adventure is just beginning!",0xFFDDF4FF.toInt());action("✨ Earn more stars",0xFF6D59D9.toInt()){showSubjects()};action("⬅ Back",0xFF8D83A8.toInt()){showDashboard()}}
    private fun showParent(){setup("Parents' Corner 👨‍👩‍👧‍👦","A quick look at your heroes' progress");listOf("Aser","Ayan").forEach{name->card("$name   ⭐ ${prefs.getInt("${name}_stars",0)} stars\n${prefs.getInt("${name}_lessons",0)} lessons completed • Best quiz ${prefs.getInt("${name}_best",0)}",0xFFDDF4FF.toInt())};card("📚 ${words.size} vocabulary entries across ${words.map{it.category}.distinct().size} learning worlds.",Color.WHITE);action("🏠 Home",0xFF6D59D9.toInt()){showHome()}}
}
