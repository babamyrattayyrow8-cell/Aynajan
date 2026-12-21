package com.babamyrat.ayna

import android.animation.ObjectAnimator
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class KidsGameActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kids_game)

        tts = TextToSpeech(this, this)

        setupAnimalButton(R.id.btnCat, "Mýau-mýau! Bu pişik, Ybraýym!")
        setupAnimalButton(R.id.btnDog, "Waw-waw! Bu güjük!")
        setupAnimalButton(R.id.btnCow, "Muuu! Bu sygyr!")
        setupAnimalButton(R.id.btnCar, "Bi-biip! Maşyn gelýär!")

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }

    private fun setupAnimalButton(id: Int, phrase: String) {
        val btn = findViewById<Button>(id)
        btn.setOnClickListener {
            bounceView(btn)
            tts.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    private fun bounceView(view: View) {
        ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.15f, 1f).setDuration(300).start()
        ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.15f, 1f).setDuration(300).start()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("tk", "TM")
            tts.setPitch(1.2f)
            tts.speak("Oýun başlady, Ybraýymjagaz! Suratlary bas!", TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onDestroy() {
        tts.shutdown()
        super.onDestroy()
    }
}
