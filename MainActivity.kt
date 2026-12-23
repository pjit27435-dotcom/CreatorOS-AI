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

/** Dashboard, on-device projects and rule-based scene breakdown. No AI features yet. */
class MainActivity : Activity() {

    private val prefs by lazy { getSharedPreferences("creatoros", MODE_PRIVATE) }

    // Set only while the editor screen is open.
    private var editingId: Long = 0L
    private var nameBox: EditText? = null
    private var storyBox: EditText? = null
    private var shortsChoice: RadioButton? = null
    private var namesBox: EditText? = null

    // Set only while the scenes screen is open. Each entry writes one edited scene field.
    private val sceneEdits = mutableListOf<(JSONObject) -> Unit>()

    private var showingScenes = false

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
        saveScenes()
        super.onPause()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (showingScenes) {
            saveScenes()
            showEditor(editingId)
        } else if (editingId != 0L) {
            saveCurrent()
            showDashboard()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }

    // ---------- Screens ----------

    private fun showDashboard() {
        showingScenes = false
        editingId = 0L
        nameBox = null
        storyBox = null
        shortsChoice = null
        namesBox = null
        sceneEdits.clear()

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
        showingScenes = false
        sceneEdits.clear()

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

        val names = input(
            "Kirdaaron ke naam, comma se (jaise: रामू, सीता)",
            project?.optString("characters").orEmpty()
        )
        page.addView(names)

        namesBox = names
        nameBox = name
        storyBox = story
        shortsChoice = shorts

        page.addView(button("Save karo") {
            val saved = saveCurrent()
            toast(if (saved) "Project save ho gaya" else "Pehle naam ya story likho")
        })
        page.addView(button("Scenes dekho") { openScenes() })
        page.addView(button("Dashboard par jao") {
            saveCurrent()
            showDashboard()
        })
        page.addView(button("Delete karo") { confirmDelete(id) })
        show(page)
    }

    private fun openScenes() {
        if (storyBox?.text.isNullOrBlank()) {
            toast("Pehle story likho")
            return
        }
        saveCurrent()
        val id = editingId
        val story = storyBox?.text.toString()
        val scenes = splitScenes(story)
        val suggested = SceneRules.suggest(scenes, namesBox?.text?.toString().orEmpty())
        val saved = loadProjects().firstOrNull { it.getLong("id") == id }
            ?.optJSONObject("scenes") ?: JSONObject()
        namesBox = null
        sceneEdits.clear()
        nameBox = null
        storyBox = null
        shortsChoice = null
        showingScenes = true

        // Rough narration speed: about 2.3 Hindi words per second.
        fun seconds(text: String) = maxOf(1, Math.round(countWords(text) / 2.3f))

        val page = page()
        page.addView(label("Scenes: ${scenes.size}", 24f, Color.WHITE))
        page.addView(label("Andaazan lambai: ${seconds(story)} second", 16f, Color.LTGRAY))
        page.addView(label("Jagah, kirdaar aur camera apne aap andaaze se bhare hain. Galat ho to badal do.", 14f, Color.GRAY))
        val seen = mutableMapOf<String, Int>()
        scenes.forEachIndexed { index, scene ->
            page.addView(label("Scene ${index + 1}  (~${seconds(scene)} sec)", 18f, Color.YELLOW))
            val body = label(scene, 16f, Color.WHITE)
            body.setTextIsSelectable(true)
            page.addView(body)

            // Edits are kept by scene text, so adding a scene earlier does not shift them.
            val repeat = seen.merge(scene, 1, Int::plus)
            val key = "$repeat|$scene"
            val mine = saved.optJSONObject(key)
            val auto = suggested[index]

            fun field(title: String, field: String, guess: String) {
                page.addView(label(title, 14f, Color.LTGRAY))
                val shown = if (mine?.has(field) == true) mine.getString(field) else guess
                val box = input(title, shown)
                page.addView(box)
                sceneEdits.add { all ->
                    val value = box.text.toString().trim()
                    // Only real changes are stored; the rest stays automatic.
                    if (value != guess) entry(all, key).put(field, value)
                    else all.optJSONObject(key)?.remove(field)
                }
            }
            field("Jagah", "place", auto.place)
            field("Kirdaar", "characters", auto.characters)

            var camera = mine?.optString("camera").orEmpty().ifEmpty { auto.camera }
            lateinit var cameraButton: Button
            cameraButton = button("Camera: $camera") {
                val angles = SceneRules.cameraAngles.toTypedArray()
                AlertDialog.Builder(this)
                    .setTitle("Camera angle")
                    .setSingleChoiceItems(angles, angles.indexOf(camera)) { dialog, which ->
                        camera = angles[which]
                        cameraButton.text = "Camera: $camera"
                        saveScenes()
                        dialog.dismiss()
                    }
                    .show()
            }
            cameraButton.isAllCaps = false
            page.addView(cameraButton)
            sceneEdits.add { all ->
                if (camera != auto.camera) entry(all, key).put("camera", camera)
                else all.optJSONObject(key)?.remove("camera")
            }
        }
        page.addView(button("Story par wapas") {
            saveScenes()
            showEditor(id)
        })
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

    // ---------- Scene splitting (rules, not AI) ----------

    private fun countWords(text: String) = text.split(Regex("\\s+")).count { it.isNotBlank() }

    private fun splitScenes(story: String): List<String> {
        val scenes = mutableListOf<String>()
        for (paragraph in story.split(Regex("\\n\\s*\\n"))) {
            // A sentence ends at । ? ! or a full stop followed by a space.
            val sentences = paragraph
                .split(Regex("(?<=[।॥?!.][\"'”’]?)\\s+|\\n"))
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            var scene = ""
            for (sentence in sentences) {
                if (scene.isNotEmpty() && countWords(scene) + countWords(sentence) > 25) {
                    scenes.add(scene)
                    scene = ""
                }
                scene = if (scene.isEmpty()) sentence else "$scene $sentence"
            }
            if (scene.isNotEmpty()) scenes.add(scene)
        }
        return scenes
    }

    // ---------- Storage ----------

    private fun entry(all: JSONObject, key: String): JSONObject =
        all.optJSONObject(key) ?: JSONObject().also { all.put(key, it) }

    private fun saveScenes() {
        if (!showingScenes) return
        val projects = loadProjects()
        val project = projects.firstOrNull { it.getLong("id") == editingId } ?: return
        val all = project.optJSONObject("scenes") ?: JSONObject()
        sceneEdits.forEach { it(all) }
        project.put("scenes", all).put("updated", System.currentTimeMillis())
        writeProjects(projects)
    }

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
            .put("characters", namesBox?.text?.toString().orEmpty())
            .put("updated", System.currentTimeMillis())
        old?.optJSONObject("scenes")?.let { project.put("scenes", it) }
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
