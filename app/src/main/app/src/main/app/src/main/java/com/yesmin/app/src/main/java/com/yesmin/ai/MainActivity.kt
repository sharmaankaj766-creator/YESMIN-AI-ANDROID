 
package com.yesmin.ai

import android.Manifest
import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import android.speech.RecognizerIntent
import android.speech.RecognitionListener
import android.speech.SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS
import android.widget.*
import android.graphics.Color
import android.view.Gravity
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var input: EditText
    private var recognizer: SpeechRecognizer? = null
    private var userStopped = false
    private var listening = false

    private val handler = Handler(Looper.getMainLooper())

    private val restartListening = Runnable {
        startListening()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER_HORIZONTAL
        layout.setPadding(22, 35, 22, 25)
        layout.setBackgroundColor(Color.rgb(4, 10, 27))

        val title = TextView(this)
        title.text = "J.A.R.V.I.S | YESMIN AI"
        title.textSize = 25f
        title.setTextColor(Color.CYAN)
        title.gravity = Gravity.CENTER
        layout.addView(title)

        val avatar = TextView(this)
        avatar.text = "👩🏻‍🚀"
        avatar.textSize = 90f
        avatar.gravity = Gravity.CENTER
        layout.addView(avatar)

        status = TextView(this)
        status.text = "नमस्ते! मैं YESMIN हूँ।\nआपकी AI असिस्टेंट।"
        status.textSize = 21f
        status.setTextColor(Color.WHITE)
        status.gravity = Gravity.CENTER
        layout.addView(status)

        val listeningText = TextView(this)
        listeningText.text = "🎤 Listening..."
        listeningText.textSize = 20f
        listeningText.setTextColor(Color.CYAN)
        listeningText.gravity = Gravity.CENTER
        layout.addView(listeningText)

        input = EditText(this)
        input.hint = "अपना आदेश लिखें..."
        input.setTextColor(Color.WHITE)
        input.setHintTextColor(Color.GRAY)
        layout.addView(input)

        val send = Button(this)
        send.text = "COMMAND भेजें"
        layout.addView(send)

        val voice = Button(this)
        voice.text = "🎤 सुनना शुरू करें"
        layout.addView(voice)

        val stop = Button(this)
        stop.text = "🛑 STOP"
        layout.addView(stop)

        send.setOnClickListener {
            command(input.text.toString())
        }

        voice.setOnClickListener {
            userStopped = false
            checkMicrophonePermission()
        }

        stop.setOnClickListener {
            userStopped = true
            handler.removeCallbacks(restartListening)
            stopListening()
            status.text = "YESMIN ने सुनना बंद कर दिया है।"
            listeningText.text = "🔴 Listening OFF"
        }

        setContentView(layout)

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "फोन में Speech Recognition उपलब्ध नहीं है।"
        }
    }

    private fun checkMicrophonePermission() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED) {
            startListening()
        } else {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                101
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        )

        if (requestCode == 101 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startListening()
        } else {
            status.text = "माइक्रोफोन की अनुमति जरूरी है।"
        }
    }

    private fun startListening() {
        if (userStopped || listening) return

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) return

        try {
            if (recognizer == null) {
                recognizer = SpeechRecognizer.createSpeechRecognizer(this)

                recognizer?.setRecognitionListener(
                    object : RecognitionListener {

                        override fun onReadyForSpeech(params: Bundle?) {
                            listening = true
                            status.text = "YESMIN सुन रही है..."
                        }

                        override fun onBeginningOfSpeech() {}

                        override fun onRmsChanged(rmsdB: Float) {}

                        override fun onBufferReceived(buffer: ByteArray?) {}

                        override fun onEndOfSpeech() {
                            listening = false
                        }

                        override fun onError(error: Int) {
                            listening = false

                            if (error == ERROR_INSUFFICIENT_PERMISSIONS) {
                                status.text = "माइक्रोफोन की अनुमति नहीं मिली।"
                                return
                            }

                            if (!userStopped) {
                                handler.removeCallbacks(restartListening)
                                handler.postDelayed(restartListening, 1000)
                            }
                        }

                        override fun onResults(results: Bundle?) {
                            listening = false

                            val words = results?.getStringArrayList(
                                SpeechRecognizer.RESULTS_RECOGNITION
                            )

                            words?.firstOrNull()?.let {
                                command(it)
                            }

                            if (!userStopped) {
                                handler.postDelayed(restartListening, 800)
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {}

                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    }
                )
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "hi-IN"
            )
            intent.putExtra(
                RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                true
            )

            listening = true
            recognizer?.startListening(intent)

        } catch (e: Exception) {
            listening = false
            status.text = "Voice service शुरू नहीं हो सकी।"
        }
    }

    private fun stopListening() {
        listening = false
        try {
            recognizer?.cancel()
        } catch (e: Exception) {}
    }

    private fun command(text: String) {
        val cmd = text.lowercase(Locale.ROOT)
        status.text = "आपका आदेश: $text"

        when {
            cmd.contains("youtube") ||
            cmd.contains("यूट्यूब") -> {
                val intent = packageManager
                    .getLaunchIntentForPackage("com.google.android.youtube")

                if (intent != null) {
                    startActivity(intent)
                } else {
                    status.text = "YouTube फोन में उपलब्ध नहीं है।"
                }
            }

            cmd.contains("google") ||
            cmd.contains("गूगल") -> {
                val intent = Intent(Intent.ACTION_WEB_SEARCH)
                intent.putExtra("query", text)
                startActivity(intent)
            }

            else -> {
                status.text =
                    "आदेश समझ गई: $text\nयह सुविधा अगले अपडेट में जुड़ेगी।"
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!userStopped &&
            checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED) {
            handler.postDelayed(restartListening, 500)
        }
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(restartListening)
        stopListening()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        recognizer?.destroy()
        recognizer = null
    }
}
