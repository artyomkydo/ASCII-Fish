package com.example.asciifish

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("fish_settings", MODE_PRIVATE) }
    private lateinit var countLabel: TextView
    private lateinit var speedLabel: TextView
    private lateinit var sizeLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
    }

    private fun buildUi() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(18, 22, 30))
        }
        fun label(text: String, size: Float = 16f): TextView =
            TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(Color.WHITE)
                setPadding(0, 12, 0, 8)
            }

        page.addView(label("ASCII FISH", 27f))
        page.addView(label("Маленький символьный аквариум поверх приложений", 14f))
        page.addView(label("Количество рыбок"))
        val count = SeekBar(this).apply {
            max = 19
            progress = (prefs.getInt("count", 5) - 1).coerceIn(0, 19)
        }
        countLabel = label("")
        updateCount(count.progress)
        count.setOnSeekBarChangeListener(simpleListener { updateCount(it) })
        page.addView(countLabel); page.addView(count)

        page.addView(label("Размер рыбок"))
        val size = SeekBar(this).apply {
            max = 36
            progress = (prefs.getInt("size", 28) - 16).coerceIn(0, 36)
        }
        sizeLabel = label("")
        updateSize(size.progress)
        size.setOnSeekBarChangeListener(simpleListener { updateSize(it) })
        page.addView(sizeLabel); page.addView(size)

        page.addView(label("Скорость плавания"))
        val speed = SeekBar(this).apply {
            max = 90
            progress = (prefs.getInt("speed", 35) - 10).coerceIn(0, 90)
        }
        speedLabel = label("")
        updateSpeed(speed.progress)
        speed.setOnSeekBarChangeListener(simpleListener { updateSpeed(it) })
        page.addView(speedLabel); page.addView(speed)

        page.addView(label("Окраска"))
        val gradient = Switch(this).apply {
            text = "Включить переливающийся градиент"
            setTextColor(Color.WHITE)
            isChecked = prefs.getBoolean("gradient", false)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean("gradient", checked).apply()
            }
        }
        page.addView(gradient)

        page.addView(label("Режим плавания"))
        val modes = listOf("Одиночка", "Косяк", "Аквариум")
        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, modes)
            setSelection(prefs.getInt("mode", 2).coerceIn(0, 2))
            onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
                override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                    prefs.edit().putInt("mode", position).apply()
                }
            }
        }
        page.addView(spinner)

        val start = Button(this).apply {
            text = "Запустить рыбок"
            setOnClickListener { startFish() }
        }
        val stop = Button(this).apply {
            text = "Остановить рыбок"
            setOnClickListener { stopService(Intent(this@MainActivity, FishOverlayService::class.java)) }
        }
        page.addView(start); page.addView(stop)
        page.addView(label("По умолчанию рыбки белые. Для запуска поверх других окон разреши «Отображение поверх других приложений».", 13f))

        val scroll = ScrollView(this).apply { addView(page) }
        setContentView(scroll)
    }

    private fun simpleListener(change: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { change(progress) }
        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
    }

    private fun updateCount(progress: Int) {
        val value = progress + 1
        countLabel.text = "$value рыбок"
        prefs.edit().putInt("count", value).apply()
    }
    private fun updateSize(progress: Int) {
        val value = progress + 16
        sizeLabel.text = "$value sp"
        prefs.edit().putInt("size", value).apply()
    }
    private fun updateSpeed(progress: Int) {
        val value = progress + 10
        speedLabel.text = "$value%"
        prefs.edit().putInt("speed", value).apply()
    }

    private fun startFish() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
            Toast.makeText(this, "Разреши показ поверх других приложений, затем нажми «Запустить рыбок» ещё раз.", Toast.LENGTH_LONG).show()
            return
        }
        startService(Intent(this, FishOverlayService::class.java))
        Toast.makeText(this, "Рыбки отправились плавать!", Toast.LENGTH_SHORT).show()
    }
}
