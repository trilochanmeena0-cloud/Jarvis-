package com.jarvis.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.*
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private var recognizer: SpeechRecognizer? = null
    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private var pendingCallNumber: String? = null
    private var torchOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Speech recognition is not available on this phone."
        }
    }

    private fun buildScreen() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(0xFF071426.toInt())
        }
        val title = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 32f
            setTextColor(0xFF55D9FF.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "ONLINE / OFFLINE READY"
            textSize = 14f
            setTextColor(0xFF9BDCF5.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 28)
        }
        transcript = TextView(this).apply {
            text = "नमस्ते! मैं JARVIS हूँ। बोलने के लिए नीचे दबाएँ।"
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(8, 24, 8, 32)
        }
        val listen = Button(this).apply {
            text = "🎙  बोलें / SPEAK"
            textSize = 18f
            setOnClickListener { startListening() }
        }
        val help = Button(this).apply {
            text = "कमांड सहायता"
            setOnClickListener {
                speak("आप कह सकते हैं: टॉर्च चालू करो, टॉर्च बंद करो, सेटिंग खोलो, या कॉल करो के बाद नंबर बताएं।")
            }
        }
        layout.addView(title)
        layout.addView(status)
        layout.addView(transcript, LinearLayout.LayoutParams(-1, 0, 1f))
        layout.addView(listen, LinearLayout.LayoutParams(-1, -2))
        layout.addView(help, LinearLayout.LayoutParams(-1, -2))
        setContentView(layout)
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            tts.language = Locale("hi", "IN")
            tts.setSpeechRate(0.94f)
            tts.setPitch(0.92f)
        }
    }

    private fun speak(message: String) {
        transcript.text = message
        tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    private fun startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("इस फोन में Speech Recognition उपलब्ध नहीं है।")
            return
        }
        status.text = "LISTENING..."
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer?.setRecognitionListener(object : android.speech.RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { status.text = "सुन रहा हूँ..." }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { status.text = "सोच रहा हूँ..." }
            override fun onError(error: Int) {
                status.text = "READY"
                speak("माफ़ कीजिए, मैं समझ नहीं पाया। फिर से बोलिए।")
            }
            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val command = words?.firstOrNull().orEmpty()
                transcript.text = "आपने कहा: $command"
                handleCommand(command)
                status.text = "READY"
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "JARVIS को कमांड दें")
        }
        recognizer?.startListening(intent)
    }

    private fun handleCommand(raw: String) {
        val c = raw.lowercase(Locale.ROOT)
        when {
            c.contains("टॉर्च") || c.contains("torch") || c.contains("flashlight") -> toggleTorch()
            c.contains("सेटिंग") || c.contains("settings") -> {
                speak("सेटिंग खोल रहा हूँ।")
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
            }
            c.contains("वाईफाई") || c.contains("wi-fi") || c.contains("wifi") -> {
                speak("वाई-फाई सेटिंग खोल रहा हूँ।")
                startActivity(Intent(android.provider.Settings.ACTION_WIFI_SETTINGS))
            }
            c.contains("ब्लूटूथ") || c.contains("bluetooth") -> {
                speak("ब्लूटूथ सेटिंग खोल रहा हूँ।")
                startActivity(Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS))
            }
            c.contains("कॉल") || c.contains("call") -> askForCall()
            c.contains("समय") || c.contains("time") -> {
                val now = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(java.util.Date())
                speak("अभी समय है $now")
            }
            c.contains("नमस्ते") || c.contains("hello") || c.contains("हेलो") -> speak("नमस्ते! बताइए, मैं आपकी क्या मदद करूँ?")
            else -> speak("यह कमांड अभी ऑफलाइन उपलब्ध नहीं है। इंटरनेट आधारित AI सुविधा अगले संस्करण में जोड़ी जाएगी।")
        }
    }

    private fun toggleTorch() {
        try {
            val camera = getSystemService(CAMERA_SERVICE) as CameraManager
            val id = camera.cameraIdList.firstOrNull { camera.getCameraCharacteristics(it).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true }
            if (id == null) { speak("इस फोन में फ्लैश उपलब्ध नहीं है।"); return }
            torchOn = !torchOn
            camera.setTorchMode(id, torchOn)
            speak(if (torchOn) "टॉर्च चालू कर दी है।" else "टॉर्च बंद कर दी है।")
        } catch (_: Exception) {
            speak("टॉर्च चालू नहीं हो पाई। कैमरा अनुमति जाँचें।")
        }
    }

    private fun askForCall() {
        speak("किसे कॉल करना है? नंबर बोलें या कॉन्टैक्ट चुनें।")
        val input = EditText(this).apply { hint = "मोबाइल नंबर" ; inputType = 3 }
        AlertDialog.Builder(this)
            .setTitle("JARVIS – कॉल")
            .setMessage("नंबर दर्ज करें। कॉल करने से पहले पुष्टि ली जाएगी।")
            .setView(input)
            .setNegativeButton("रद्द") { _, _ -> speak("कॉल रद्द कर दी।") }
            .setPositiveButton("आगे बढ़ें") { _, _ ->
                val number = input.text.toString().trim()
                if (number.isBlank()) { speak("नंबर नहीं मिला।"); return@setPositiveButton }
                AlertDialog.Builder(this)
                    .setTitle("कॉल की पुष्टि")
                    .setMessage("$number पर कॉल लगाऊँ?")
                    .setNegativeButton("नहीं") { _, _ -> speak("ठीक है, कॉल नहीं लगाई।") }
                    .setPositiveButton("हाँ, कॉल करें") { _, _ ->
                        speak("कॉल स्क्रीन खोल रहा हूँ।")
                        startActivity(Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:$number")))
                    }.show()
            }.show()
    }

    override fun onDestroy() {
        recognizer?.destroy()
        if (::tts.isInitialized) { tts.stop(); tts.shutdown() }
        super.onDestroy()
    }
}
