package com.creatoros.ai

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

/** Stage 2: dashboard and on-device project storage. No AI features yet. */
class MainActivity : Activity() {

    private val prefs by lazy { getSharedPreferences("creatoros", MODE_PRIVATE) }

    // Set only while the editor screen is open.
    private var editingId: Long = 0L
    private var nameBox: EditText? = null
    private var storyBox: EditText? = null
    private var shortsChoice: RadioButton? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val openId = savedInstanceState?.getLong("editingId") ?: 0L
        if (openId != 0L) showEditor(openId) else showDashboard()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong("editingId", editingId)
    }

    override fun onPause() {
        saveCurrent()
        super.onPause()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (editingId != 0L) {
            saveCurrent()
            showDashboard()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }

    // ---------- Screens ----------

    private fun showDashboard() {
        editingId = 0L
        nameBox = null
        storyBox = null
        shortsChoice = null

        val page = page()
        page.addView(label("CreatorOS AI", 28f, Color.WHITE))
        page.addView(label("Aapke projects", 16f, Color.LTGRAY))
        page.addView(button("+ Naya Project") { showEditor(System.currentTimeMillis()) })

        val projects = loadProjects()
        if (projects.isEmpty()) {
            page.addView(label("Abhi koi project nahi hai.", 16f, Color.GRAY))
        }
        for (project in projects.sortedByDescending { it.optLong("updated") }) {
            val name = project.optString("name").ifBlank { "Bina naam ki kahani" }
            val format = if (project.optBoolean("shorts", true)) "Shorts 9:16" else "Long 16:9"
            val words = project.optString("story").split(Regex("\\s+")).count { it.isNotBlank() }
            val item = button("$name\n$format  |  $words shabd") { showEditor(project.getLong("id")) }
            item.isAllCaps = false
            page.addView(item)
        }
        show(page)
    }

    private fun showEditor(id: Long) {
        val project = loadProjects().firstOrNull { it.getLong("id") == id }
        editingId = id

        val page = page()
        page.addView(label("Project", 24f, Color.WHITE))

        val name = input("Project ka naam", project?.optString("name").orEmpty())
        name.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        page.addView(name)

        val formats = RadioGroup(this)
        formats.orientation = RadioGroup.HORIZONTAL
        val shorts = radio("Shorts 9:16")
        val long = radio("Long 16:9")
        formats.addView(shorts)
        formats.addView(long)
        formats.check(if (project?.optBoolean("shorts", true) != false) shorts.id else long.id)
        page.addView(formats)

        val story = input("Apni Hindi horror story yahan likho", project?.optString("story").orEmpty())
        story.inputType = InputType.TYPE_CLASS_TEXT or
            InputType.TYPE_TEXT_FLAG_MULTI_LINE or
            InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        story.minLines = 10
        story.gravity = Gravity.TOP
        page.addView(story)

        nameBox = name
        storyBox = story
        shortsChoice = shorts

        page.addView(button("Save karo") {
            val saved = saveCurrent()
            toast(if (saved) "Project save ho gaya" else "Pehle naam ya story likho")
        })
        page.addView(button("Dashboard par jao") {
            saveCurrent()
            showDashboard()
        })
        page.addView(button("Delete karo") { confirmDelete(id) })
        show(page)
    }

    private fun confirmDelete(id: Long) {
        AlertDialog.Builder(this)
            .setTitle("Project delete karein?")
            .setMessage("Delete hone ke baad kahani wapas nahi aayegi.")
            .setPositiveButton("Delete") { _, _ ->
                writeProjects(loadProjects().filter { it.getLong("id") != id })
                showDashboard()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ---------- Storage ----------

    private fun loadProjects(): List<JSONObject> {
        val array = JSONArray(prefs.getString("projects", "[]"))
        return (0 until array.length()).map { array.getJSONObject(it) }
    }

    private fun writeProjects(projects: List<JSONObject>) {
        prefs.edit().putString("projects", JSONArray(projects).toString()).apply()
    }

    private fun saveCurrent(): Boolean {
        val id = editingId
        if (id == 0L) return false
        val name = nameBox?.text?.toString()?.trim() ?: return false
        val story = storyBox?.text?.toString() ?: return false

        val projects = loadProjects()
        val old = projects.firstOrNull { it.getLong("id") == id }
        // Do not create empty projects.
        if (old == null && name.isBlank() && story.isBlank()) return false

        val project = JSONObject()
            .put("id", id)
            .put("name", name)
            .put("story", story)
            .put("shorts", shortsChoice?.isChecked ?: true)
            .put("updated", System.currentTimeMillis())
        writeProjects(projects.filter { it.getLong("id") != id } + project)
        return true
    }

    // ---------- View helpers ----------

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun page(): LinearLayout {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(dp(20), dp(20), dp(20), dp(20))
        return layout
    }

    private fun show(page: LinearLayout) {
        val scroll = ScrollView(this)
        scroll.addView(page)

        // Keeps content clear of the status bar, navigation bar and keyboard.
        val root = FrameLayout(this)
        root.setBackgroundColor(Color.rgb(15, 18, 35))
        root.addView(scroll)
        if (Build.VERSION.SDK_INT >= 30) {
            root.setOnApplyWindowInsetsListener { view, insets ->
                val area = insets.getInsets(
                    WindowInsets.Type.systemBars() or WindowInsets.Type.ime()
                )
                view.setPadding(area.left, area.top, area.right, area.bottom)
                insets
            }
        } else {
            root.fitsSystemWindows = true
        }
        setContentView(root)
        root.requestApplyInsets()
    }

    private fun label(value: String, size: Float, color: Int): TextView {
        val view = TextView(this)
        view.text = value
        view.textSize = size
        view.setTextColor(color)
        view.setPadding(0, dp(4), 0, dp(8))
        return view
    }

    private fun input(hintText: String, value: String): EditText {
        val view = EditText(this)
        view.hint = hintText
        view.setText(value)
        view.setTextColor(Color.WHITE)
        view.setHintTextColor(Color.GRAY)
        return view
    }

    private fun radio(value: String): RadioButton {
        val view = RadioButton(this)
        view.id = View.generateViewId()
        view.text = value
        view.setTextColor(Color.WHITE)
        view.buttonTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
        view.setPadding(0, 0, dp(16), 0)
        return view
    }

    private fun button(value: String, action: () -> Unit): Button {
        val view = Button(this)
        view.text = value
        view.setOnClickListener { action() }
        return view
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
