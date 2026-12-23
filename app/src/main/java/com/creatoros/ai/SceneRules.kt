package com.creatoros.ai

/** Guesses place, characters and camera angle from a scene's words. Rules only, not AI. */
object SceneRules {

    data class Info(val place: String, val characters: String, val camera: String)

    val cameraAngles = listOf(
        "Wide shot", "Medium shot", "Close-up", "Extreme close-up",
        "Over the shoulder", "Low angle", "High angle", "Tracking shot"
    )

    // Each line: name to show, then the word forms that mean it.
    private val places = table(
        "हवेली: हवेली हवेलियों",
        "जंगल: जंगल जंगलों",
        "श्मशान: श्मशान शमशान",
        "कब्रिस्तान: कब्रिस्तान",
        "मंदिर: मंदिर",
        "स्कूल: स्कूल विद्यालय पाठशाला",
        "अस्पताल: अस्पताल",
        "स्टेशन: स्टेशन",
        "तालाब: तालाब",
        "नदी: नदी",
        "कुआँ: कुआँ कुएँ",
        "खेत: खेत खेतों",
        "सड़क: सड़क सड़कों रास्ता रास्ते",
        "बाज़ार: बाज़ार",
        "छत: छत",
        "आँगन: आँगन",
        "रसोई: रसोई रसोईघर",
        "कमरा: कमरा कमरे कमरों",
        "पेड़ के पास: पेड़ बरगद पीपल",
        "घर: घर",
        "गाँव: गाँव"
    )

    private val people = table(
        "माँ: माँ मम्मी",
        "पिता: पिता पिताजी पापा बाबूजी",
        "दादी: दादी",
        "दादा: दादा दादाजी",
        "नानी: नानी",
        "भाई: भाई",
        "बहन: बहन",
        "पत्नी: पत्नी",
        "पति: पति",
        "बच्चा: बच्चा बच्चे बच्चों",
        "लड़का: लड़का लड़के",
        "लड़की: लड़की लड़कियाँ",
        "आदमी: आदमी",
        "औरत: औरत महिला",
        "बूढ़ा: बूढ़ा बूढ़े",
        "बूढ़ी औरत: बूढ़ी बुढ़िया",
        "भूत: भूत",
        "चुड़ैल: चुड़ैल डायन",
        "आत्मा: आत्मा",
        "साया: साया साये परछाई",
        "तांत्रिक: तांत्रिक",
        "पुजारी: पुजारी"
    )

    private val extremeWords = words("आँख आँखें आँखों")
    private val closeWords = words("डर डरा डरी डरे चीख चीखा चीखी काँप काँपने पसीना चेहरा चेहरे रोने रोई रोया")
    private val trackingWords = words("भागा भागी भागे भागने दौड़ा दौड़ी दौड़े दौड़ने")
    private val shoulderWords = words("पीछे मुड़ा मुड़ी")
    private val lowWords = words("भूत चुड़ैल डायन साया परछाई")

    /** [names] are the user's own character names, separated by commas. */
    fun suggest(scenes: List<String>, names: String): List<Info> {
        val own = names.split(',', '،', '\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        var lastPlace = ""
        return scenes.mapIndexed { index, scene ->
            val tokens = tokens(scene)
            val found = tokens.firstNotNullOfOrNull { places[it] }
            val place = found ?: lastPlace
            val newPlace = found != null && found != lastPlace
            lastPlace = place

            val joined = " " + tokens.joinToString(" ") + " "
            val named = own.filter { name ->
                val key = tokens(name).joinToString(" ")
                key.isNotEmpty() && joined.contains(" $key ")
            }
            // "बूढ़ी औरत" is one person, so the "औरत" inside it is not counted again.
            val old = tokens("बूढ़ी").first()
            val others = tokens.indices
                .filterNot { it > 0 && tokens[it - 1] == old && people[tokens[it]] == "औरत" }
                .mapNotNull { people[tokens[it]] }
            val characters = (named + others).distinct().joinToString(", ")

            fun has(set: Set<String>) = tokens.any { it in set }
            val camera = when {
                index == 0 || newPlace -> "Wide shot"
                has(extremeWords) -> "Extreme close-up"
                has(trackingWords) -> "Tracking shot"
                has(closeWords) -> "Close-up"
                has(shoulderWords) -> "Over the shoulder"
                has(lowWords) -> "Low angle"
                else -> "Medium shot"
            }
            Info(place, characters, camera)
        }
    }

    // Treats चाँद/चांद and बाज़ार/बाजार as the same word.
    private fun tokens(text: String): List<String> =
        java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD)
            .replace("\u093C", "")
            .replace('\u0901', '\u0902')
            .split(Regex("[^\\p{L}\\p{M}]+"))
            .filter { it.isNotEmpty() }

    private fun words(list: String): Set<String> = tokens(list).toSet()

    private fun table(vararg lines: String): Map<String, String> =
        lines.flatMap { line ->
            val name = line.substringBefore(':')
            tokens(line.substringAfter(':')).map { it to name }
        }.toMap()
}
