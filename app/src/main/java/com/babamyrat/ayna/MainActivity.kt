package com.babamyrat.ayna

import android.Manifest
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tvStatus: TextView
    private lateinit var tvChat: TextView
    private lateinit var scrollChat: ScrollView
    private lateinit var btnMic: Button
    private lateinit var btnService: Button
    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var tts: TextToSpeech
    private var pulseAnimator: ObjectAnimator? = null
    private var serviceRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        tvChat = findViewById(R.id.tvChat)
        scrollChat = findViewById(R.id.scrollChat)
        btnMic = findViewById(R.id.btnMic)
        btnService = findViewById(R.id.btnService)

        checkPermissions()
        tts = TextToSpeech(this, this)
        setupSpeechRecognizer()
        setupPulseAnimation()

        btnMic.setOnClickListener { startListening() }

        btnService.setOnClickListener { toggleBackgroundService() }

        findViewById<Button>(R.id.btnKids).setOnClickListener {
            startActivity(Intent(this, KidsGameActivity::class.java))
        }
    }

    private fun setupPulseAnimation() {
        val scaleX = PropertyValuesHolder.ofFloat("scaleX", 1f, 1.12f)
        val scaleY = PropertyValuesHolder.ofFloat("scaleY", 1f, 1.12f)
        pulseAnimator = ObjectAnimator.ofPropertyValuesHolder(btnMic, scaleX, scaleY).apply {
            duration = 500
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }
    }

    private fun toggleBackgroundService() {
        val serviceIntent = Intent(this, AynaBackgroundService::class.java)
        if (!serviceRunning) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
            serviceRunning = true
            btnService.text = "🔓 Gulply ekran: AÇYK"
            addMessage("Aýna: Gulply ekran hyzmaty çatdy! Ekran öçük wagty hem «Aýna» diýip çagyryp bilersiň.")
        } else {
            stopService(serviceIntent)
            serviceRunning = false
            btnService.text = "🔒 Gulply ekran: ÖÇÜK"
            addMessage("Aýna: Gulply ekran hyzmaty öçürildi.")
        }
    }

    private fun checkPermissions() {
        val perms = mutableListOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CALL_PHONE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val needed = perms.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, needed.toTypedArray(), 101)
        }
    }

    private fun setupSpeechRecognizer() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                tvStatus.text = "Diňleýärin, gürle..."
                btnMic.text = "🔴 Diňlenýär..."
                pulseAnimator?.start()
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                pulseAnimator?.cancel()
                btnMic.scaleX = 1f
                btnMic.scaleY = 1f
                tvStatus.text = "Işlenýär..."
                btnMic.text = "🎙️ Gürle"
            }
            override fun onError(error: Int) {
                pulseAnimator?.cancel()
                btnMic.scaleX = 1f
                btnMic.scaleY = 1f
                tvStatus.text = "Täzeden synanyş, Babamyrat"
                btnMic.text = "🎙️ Gürle"
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val spokenText = matches[0]
                    addMessage("Babamyrat: $spokenText")
                    processCommand(spokenText.lowercase(Locale.getDefault()))
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tk-TM")
        }
        speechRecognizer.startListening(intent)
    }

    private fun processCommand(cmd: String) {
        val reply = when {
            cmd.contains("aşkim") -> "How janym! Seni diňleýärin."
            cmd.contains("oýun") -> {
                startActivity(Intent(this, KidsGameActivity::class.java))
                "Ybraýymjagaz üçin oýun ekranyny çatdym!"
            }
            cmd.contains("multik") || cmd.contains("mi video") || cmd.contains("wideo çat") -> {
                openMiVideo()
                "Bolýar, Mi Video-ny çatýaryn!"
            }
            cmd.contains("jaň et") || cmd.contains("telefon et") -> {
                startActivity(Intent(Intent.ACTION_DIAL))
                "Jaň etmek ekranýny çatdym!"
            }
            cmd.contains("salam") -> "Salam, Babamyrat! Öý-içeriňiz, gelniň we Ybraýym gowumy?"
            else -> "Men seni eşitdim: «$cmd». Ýene näme buýruk bar?"
        }
        addMessage("Aýna: $reply")
        speak(reply)
    }

    private fun openMiVideo() {
        val intent = packageManager.getLaunchIntentForPackage("com.miui.videoplayer")
        if (intent != null) {
            startActivity(intent)
        } else {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.miui.videoplayer")))
        }
    }

    private fun addMessage(text: String) {
        tvChat.append("\n\n$text")
        scrollChat.post { scrollChat.fullScroll(ScrollView.FOCUS_DOWN) }
    }

    private fun speak(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("tk", "TM")
        }
    }

    override fun onDestroy() {
        pulseAnimator?.cancel()
        speechRecognizer.destroy()
        tts.shutdown()
        super.onDestroy()
    }
}
