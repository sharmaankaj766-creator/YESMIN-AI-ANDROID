package com.yesmin.ai

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.widget.*
import android.graphics.Color
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var input: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(25, 50, 25, 25)
        layout.setBackgroundColor(Color.rgb(5, 12, 25))

        val title = TextView(this)
        title.text = "J.A.R.V.I.S | YESMIN AI"
        title.textSize = 26f
        title.setTextColor(Color.CYAN)
        layout.addView(title)

        status = TextView(this)
        status.text = "\nनमस्ते! मैं YESMIN AI हूँ।\nआपका आदेश सुनने के लिए तैयार हूँ।\n"
        status.textSize = 18f
        status.setTextColor(Color.WHITE)
        layout.addView(status)

        input = EditText(this)
        input.hint = "अपना आदेश लिखें..."
        input.setTextColor(Color.WHITE)
        input.setHintTextColor(Color.GRAY)
        layout.addView(input)

        val send = Button(this)
        send.text = "COMMAND भेजें"
        layout.addView(send)

        val voice = Button(this)
        voice.text = "🎤 बोलकर आदेश दें"
        layout.addView(voice)

        send.setOnClickListener {
            command(input.text.toString())
        }

        voice.setOnClickListener {
            try {
                val intent = Intent(hai 
                    RecognizerIntent.ACTION_RECOGNIZE_SPEECH
                )
                intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    "hi-IN"
                )
                startActivityForResult(intent, 100)
            } catch (e: Exception) {
                status.text = "Voice service उपलब्ध नहीं है।"
            }
        }

        setContentView(layout)
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val result = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )
            result?.firstOrNull()?.let {
                command(it)
            }
        }
    }

    private fun command(text: String) {
        val cmd = text.lowercase(Locale.ROOT)
        status.text = "आपका आदेश: $text"

        when {
            cmd.contains("youtube") ||
            cmd.contains("यूट्यूब") -> {
                openWebsite("https://www.youtube.com")
            }

            cmd.contains("google") ||
            cmd.contains("गूगल") -> {
                openWebsite("https://www.google.com")
            }

            else -> {
                status.text =
                    "आदेश समझ गया: $text\nयह सुविधा अगले अपडेट में जुड़ेगी।"
            }
        }
    }

    private fun openWebsite(url: String) {
        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            )
        } catch (e: Exception) {
            status.text = "ऐप खोलने में समस्या हुई।"
        }
    }
}
