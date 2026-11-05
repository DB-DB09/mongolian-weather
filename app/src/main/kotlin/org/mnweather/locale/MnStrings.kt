package org.mnweather.locale

import android.properties.Properties

/**
 * All UI copy per locale. Keys = "lang:key".
 *   en        — fallback
 *   mn-Cyrl   — Mongolian (Cyrillic), DEFAULT
 *   mn-Mong   — traditional Mongolian script, optional via onboarding
 *
 * ⚠ mn-Cyrl/mn-Mong strings are Mongolian-language copy that needs review
 * by a native speaker before shipping (same note Breezy-Weather gets via
 * Crowdin translators — see its CHANGELOGS.md workflow).
 */
val mnStrings = android.properties.Properties().also { props ->
    // English
    props.setProperty("en:app.title", "Mongolian Weather")
    props.setProperty("en:settings.open", "Settings")

    // Mongolian (Cyrillic) — DEFAULT
    props.setProperty("mn-Cyrl:app.title", "Монгол хав")
    props.setProperty("mn-Cyrl:settings.open", "Төгөёл")
    props.setProperty("mn-Cyrl:uv.low", "Дагваа")
    props.setProperty("mn-Cyrl:uv.moderate", "Idуг")           // review
    props.setProperty("mn-Cyrl:uv.high", "Уудуд")              // review
    props.setProperty("mn-Cyrl:uv.extreme", "Туг")             // review
    props.setProperty("mn-Cyrl:aq.good", "Хаваар уулин гойаа")
    props.setProperty("mn-Cyrl:aq.bad", "Хаваар нигеггехен")   // review

    // traditional script strings — transliterate when a Mongolian Unicode
    // font + shaping engine ship; placeholder block chars kept for layout
    props.setProperty("mn-Mong:app.title", "ᠮᠧ᠎ᠠ ᠭᠠ᠎")       // review!
}.apply()

fun get(lang: String, key: String): String =
    mnStrings.getProperty("$lang:$key", null)
        ?: mnStrings.getProperty("en:$key", null)
        ?: key
