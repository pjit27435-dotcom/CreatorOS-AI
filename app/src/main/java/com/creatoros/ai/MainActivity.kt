package com.creatoros.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(30, 30, 30, 30)
        layout.setBackgroundColor(Color.rgb(15, 18, 35))

        val title = TextView(this)
        title.text = "CreatorOS AI"
        title.textSize = 30f
        title.setTextColor(Color.WHITE)
        title.gravity = Gravity.CENTER

        val subtitle = TextView(this)
        subtitle.text = "AI Animation Production Studio"
        subtitle.textSize = 16f
        subtitle.setTextColor(Color.LTGRAY)
        subtitle.gravity = Gravity.CENTER

        val script = EditText(this)
        script.hint = "Apni Hindi horror story yahan likho"
        script.setTextColor(Color.WHITE)
        script.setHintTextColor(Color.GRAY)
        script.minLines = 5
        script.gravity = Gravity.TOP

        val button = Button(this)
        button.text = "Create New Project"

        val status = TextView(this)
        status.text = "Welcome to CreatorOS AI"
        status.setTextColor(Color.WHITE)
        status.textSize = 16f

        button.setOnClickListener {
            status.text = if (script.text.isNotBlank()) {
                "Script received! AI pipeline will be connected next."
            } else {
                "Pehle apni story likho."
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(script)
        layout.addView(button)
        layout.addView(status)

        setContentView(layout)
    }
}
