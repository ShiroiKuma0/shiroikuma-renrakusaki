package org.fossify.contacts.extensions

import android.app.Activity
import android.app.Application
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.icu.util.ULocale
import android.os.Build
import android.os.LocaleList
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import org.fossify.commons.extensions.getAlertDialogBuilder
import org.fossify.commons.extensions.getColoredDrawableWithColor
import org.fossify.commons.extensions.pillDrawable
import org.fossify.commons.extensions.rippleDrawable
import org.fossify.commons.extensions.setupDialogStuff
import org.fossify.commons.helpers.UiRole
import org.fossify.commons.helpers.uiColor
import org.fossify.contacts.R
import org.xmlpull.v1.XmlPullParser
import java.util.Locale

// The app's own language (UI page → App language, the page's first section). The choice is applied through
// the AppCompat per-app locale and kept in our own preferences as well (Config.appLanguage, so it travels
// in the export): EMUI does not keep the system's per-app locale across a sideload update, so App.onCreate
// asserts it again at every start.

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

// The picker's measures.
private const val ROW_PAD_H_DP = 14f
private const val ROW_PAD_V_DP = 7f
private const val RING_DP = 18f
private const val RING_STROKE_DP = 2f
private const val RING_DOT_INSET_DP = 5f
private const val RING_GAP_DP = 12f
private const val NAME_SP = 16f
private const val SMALL_SP = 12f
private const val LIST_PAD_DP = 12f
private const val FLAG_W_DP = 27f
private const val FLAG_H_DP = 25f
private const val PILL_GAP_DP = 8f
private const val BOX_RADIUS_DP = 14f
private const val BOX_PAD_DP = 5f
private const val TITLE_SP = 20f
private const val TITLE_ICON_DP = 24f
private const val TITLE_GAP_DP = 14f

/** The languages the app offers, as BCP 47 tags in the order of `res/xml/locales_config.xml` — its one list. */
fun Context.offeredLanguageTags(): List<String> {
    val tags = ArrayList<String>()
    val parser = resources.getXml(R.xml.locales_config)
    try {
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "locale") {
                parser.getAttributeValue(ANDROID_NS, "name")?.let { tags.add(it) }
            }
        }
    } finally {
        parser.close()
    }
    return tags
}

/** The chosen language's tag, empty for "System default". A choice made before +138 is taken over from AppCompat, once. */
fun Context.appLanguageTag(): String =
    config.appLanguage ?: AppCompatDelegate.getApplicationLocales().toLanguageTags().also { config.appLanguage = it }

private fun localesFor(tag: String) =
    if (tag.isEmpty()) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(tag)

/** At every start, before any activity draws: the stored choice, asserted again. */
fun Application.reassertAppLanguage() {
    val tag = config.appLanguage ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        // AppCompat reaches the system's locale manager only through a live activity; here there is none yet
        val manager = getSystemService(LocaleManager::class.java) ?: return
        val want = LocaleList.forLanguageTags(tag)
        if (manager.applicationLocales != want) manager.applicationLocales = want
        return
    }
    val want = localesFor(tag)
    if (AppCompatDelegate.getApplicationLocales().toLanguageTags() != want.toLanguageTags()) {
        AppCompatDelegate.setApplicationLocales(want)
    }
    applyAppLanguage()
}

// Below Android 13 the per-app locale reaches activities only. What is built off the application context —
// a toast, a shortcut's label, an answer to another app — reads these resources, so they get the language too.
@Suppress("DEPRECATION")
fun Application.applyAppLanguage() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return
    val tag = config.appLanguage ?: return
    val locales = if (tag.isEmpty()) Resources.getSystem().configuration.locales else LocaleList(Locale.forLanguageTag(tag))
    if (resources.configuration.locales == locales) return
    val changed = Configuration(resources.configuration).apply { setLocales(locales) }
    resources.updateConfiguration(changed, resources.displayMetrics)
}

/**
 * The language's name in that language — 日本語, Čeština. With [withScript] the script is named as well, for
 * a language offered in two of them: 中文 (简体), 中文 (繁體).
 */
private fun languageName(tag: String, withScript: Boolean = false): String {
    val locale = Locale.forLanguageTag(tag)
    val name = locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }
    if (!withScript) return name
    val full = ULocale.addLikelySubtags(ULocale.forLanguageTag(tag))
    val script = full.getDisplayScript(full)
    return if (script.isEmpty()) name else "$name ($script)"
}

// The country a tag stands for (its own, or the likeliest one for a bare language), named in that language,
// and the tag written with it: "cs" → Česko, cs-CZ.
private fun regionOf(tag: String): Pair<String, String> {
    val full = ULocale.addLikelySubtags(ULocale.forLanguageTag(tag))
    val country = full.country
    if (country.isEmpty()) return "" to tag
    return full.getDisplayCountry(full) to "${full.language}-$country"
}

/** What the language row shows: the chosen language in its own name, or "System default". */
fun Context.appLanguageLabel(): String {
    val tag = appLanguageTag()
    return if (tag.isEmpty()) getString(R.string.language_system_default) else languageName(tag)
}

private fun Context.dp(value: Float) = (value * resources.displayMetrics.density).toInt()

// The selection mark: a ring, with a dot when chosen.
private fun Context.ring(chosen: Boolean): Drawable {
    val color = uiColor(if (chosen) UiRole.RADIO_ON else UiRole.SWITCH_OFF_OUTLINE)
    val outline = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setStroke(dp(RING_STROKE_DP), color)
    }
    if (!chosen) return outline
    val dot = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
    }
    return LayerDrawable(arrayOf(outline, dot)).apply {
        val inset = dp(RING_DOT_INSET_DP)
        setLayerInset(1, inset, inset, inset, inset)
    }
}

// The flag files (tools/sk_flags.py), by country. Named one by one, so that resource shrinking keeps them.
private val FLAGS = mapOf(
    "az" to R.drawable.sk_flag_az, "bg" to R.drawable.sk_flag_bg, "br" to R.drawable.sk_flag_br,
    "by" to R.drawable.sk_flag_by, "cn" to R.drawable.sk_flag_cn, "cz" to R.drawable.sk_flag_cz,
    "de" to R.drawable.sk_flag_de, "dk" to R.drawable.sk_flag_dk, "dz" to R.drawable.sk_flag_dz,
    "ee" to R.drawable.sk_flag_ee, "eg" to R.drawable.sk_flag_eg, "es" to R.drawable.sk_flag_es,
    "fi" to R.drawable.sk_flag_fi, "fr" to R.drawable.sk_flag_fr, "gr" to R.drawable.sk_flag_gr,
    "hr" to R.drawable.sk_flag_hr, "hu" to R.drawable.sk_flag_hu, "id" to R.drawable.sk_flag_id,
    "ie" to R.drawable.sk_flag_ie, "il" to R.drawable.sk_flag_il, "in" to R.drawable.sk_flag_in,
    "ir" to R.drawable.sk_flag_ir, "it" to R.drawable.sk_flag_it, "jp" to R.drawable.sk_flag_jp,
    "kr" to R.drawable.sk_flag_kr, "lt" to R.drawable.sk_flag_lt, "nl" to R.drawable.sk_flag_nl,
    "no" to R.drawable.sk_flag_no, "pl" to R.drawable.sk_flag_pl, "ro" to R.drawable.sk_flag_ro,
    "rs" to R.drawable.sk_flag_rs, "ru" to R.drawable.sk_flag_ru, "se" to R.drawable.sk_flag_se,
    "si" to R.drawable.sk_flag_si, "sk" to R.drawable.sk_flag_sk, "th" to R.drawable.sk_flag_th,
    "tr" to R.drawable.sk_flag_tr, "tw" to R.drawable.sk_flag_tw, "ua" to R.drawable.sk_flag_ua,
    "us" to R.drawable.sk_flag_us, "vn" to R.drawable.sk_flag_vn,
)

// The flag of a tag's country — its own, or the likeliest one of a bare language ("ja" → Japan). A bundled
// picture, never emoji text; the globe for "System default" and for a language with no country or no file.
private fun flagOf(tag: String): Int {
    if (tag.isEmpty()) return R.drawable.sk_flag_globe
    val country = ULocale.addLikelySubtags(ULocale.forLanguageTag(tag)).country.lowercase(Locale.ROOT)
    return FLAGS[country] ?: R.drawable.sk_flag_globe
}

// One language: the mark, its flag, the language in its own name with its country beneath, and the tag in a
// column at the right. [pill] draws it as an outlined pill — thick and bold when it is the current one;
// without it the row is plain, and only the current language sits in a (thick) pill.
private fun Context.languageRow(tag: String, name: String, chosen: Boolean, pill: Boolean, onClick: () -> Unit): View {
    val note = themeColor(ThemeSlot.SETTINGS_NOTE)
    val (country, shownTag) = if (tag.isEmpty()) "" to "" else regionOf(tag)
    val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

    val names = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        addView(TextView(context).apply {
            text = name
            setTextColor(uiColor(UiRole.DIALOG_TEXT))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, NAME_SP)
            if (chosen) setTypeface(typeface, Typeface.BOLD)
            // a right-to-left name stays at the row's start side, like the others
            textAlignment = View.TEXT_ALIGNMENT_VIEW_START
        })
        if (country.isNotEmpty()) {
            addView(TextView(context).apply {
                text = country
                setTextColor(note)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, SMALL_SP)
                textAlignment = View.TEXT_ALIGNMENT_VIEW_START
            })
        }
    }
    return LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(ROW_PAD_H_DP), dp(ROW_PAD_V_DP), dp(ROW_PAD_H_DP), dp(ROW_PAD_V_DP))
        background = if (pill || chosen) {
            pillDrawable(uiColor(UiRole.DIALOG_BUTTON_FRAME), uiColor(UiRole.DIALOG_GROUND), main = chosen)
        } else {
            rippleDrawable()
        }
        addView(View(context).apply { background = ring(chosen) }, LinearLayout.LayoutParams(dp(RING_DP), dp(RING_DP)))
        addView(
            ImageView(context).apply {
                setImageResource(flagOf(tag))
                scaleType = ImageView.ScaleType.FIT_CENTER
            },
            LinearLayout.LayoutParams(dp(FLAG_W_DP), dp(FLAG_H_DP)).apply { marginStart = dp(RING_GAP_DP) },
        )
        addView(names, LinearLayout.LayoutParams(0, wrap, 1f).apply { marginStart = dp(RING_GAP_DP) })
        addView(
            TextView(context).apply {
                text = shownTag
                typeface = Typeface.MONOSPACE
                setTextColor(note)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, SMALL_SP)
            },
            LinearLayout.LayoutParams(wrap, wrap).apply { marginStart = dp(RING_GAP_DP) },
        )
        setOnClickListener { onClick() }
    }
}

// The offered tag that stands for [language] in the pinned pair: for English en-US where there are several.
private fun List<String>.pinned(language: String, preferred: String = ""): String? {
    val ofLanguage = filter { Locale.forLanguageTag(it).language == language }
    return ofLanguage.firstOrNull { it.equals(preferred, ignoreCase = true) } ?: ofLanguage.firstOrNull()
}

/**
 * The language picker (black-yellow theme, "App language", the form of 2026-11-27). From top to bottom: the
 * title with the globe; 日本語, then English, as two full-width outlined pills that never scroll; one framed
 * box that scrolls by itself, with "System default" first and the other offered languages by their own
 * name; and the Cancel pill. A language chosen earlier that is no longer offered stays in force and is
 * listed last in the box, as the current row. Choosing applies it at once — AppCompat rebuilds the open
 * screens — and closes the dialog.
 */
fun Activity.showAppLanguagePicker() {
    val current = appLanguageTag()
    val offered = offeredLanguageTags()
    val pair = listOfNotNull(offered.pinned("ja"), offered.pinned("en", "en-US"))
    val rest = (offered - pair.toSet()).sortedBy { languageName(it, withScript = true).lowercase(Locale.ROOT) }
    val known = current.isEmpty() || offered.any { it.equals(current, ignoreCase = true) }
    val boxed = listOf("") + rest + if (known) emptyList() else listOf(current)

    var dialog: AlertDialog? = null
    var currentRow: View? = null
    val match = ViewGroup.LayoutParams.MATCH_PARENT
    val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
    fun isCurrent(tag: String) = tag.equals(current, ignoreCase = true)
    // a language offered more than once (Chinese, in two scripts) is named with its script
    val twice = offered.groupBy { Locale.forLanguageTag(it).language }.filterValues { it.size > 1 }.keys
    fun nameOf(tag: String) = when {
        tag.isEmpty() -> getString(R.string.language_system_default)
        else -> languageName(tag, withScript = Locale.forLanguageTag(tag).language in twice)
    }
    fun row(tag: String, pill: Boolean) = languageRow(tag, nameOf(tag), isCurrent(tag), pill) {
        if (!isCurrent(tag)) {
            config.appLanguage = tag
            (application as Application).applyAppLanguage()
            AppCompatDelegate.setApplicationLocales(localesFor(tag))
        }
        dialog?.dismiss()
    }

    val holder = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(LIST_PAD_DP), dp(LIST_PAD_DP), dp(LIST_PAD_DP), 0)
    }

    // the title, with the globe
    val titleColor = uiColor(UiRole.DIALOG_TITLE)
    holder.addView(
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(ROW_PAD_H_DP), 0, dp(ROW_PAD_H_DP), 0)
            addView(
                ImageView(context).apply { setImageDrawable(resources.getColoredDrawableWithColor(R.drawable.ic_globe_vector, titleColor)) },
                LinearLayout.LayoutParams(dp(TITLE_ICON_DP), dp(TITLE_ICON_DP)),
            )
            addView(
                TextView(context).apply {
                    setText(R.string.theme_app_language)
                    setTextColor(titleColor)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, TITLE_SP)
                },
                LinearLayout.LayoutParams(0, wrap, 1f).apply { marginStart = dp(RING_GAP_DP) },
            )
        },
        LinearLayout.LayoutParams(match, wrap).apply { bottomMargin = dp(TITLE_GAP_DP) },
    )

    // the pinned pair: outside the box, so it never scrolls
    pair.forEach { tag ->
        holder.addView(row(tag, pill = true), LinearLayout.LayoutParams(match, wrap).apply { bottomMargin = dp(PILL_GAP_DP) })
    }

    // the box: thin, rounded, in the dialog-frame colour, scrolling by itself
    val list = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(BOX_PAD_DP), dp(BOX_PAD_DP), dp(BOX_PAD_DP), dp(BOX_PAD_DP))
    }
    boxed.forEachIndexed { index, tag ->
        // a hairline between two rows, inset to the box; none directly above or below the current row's pill
        if (index > 0 && !isCurrent(tag) && !isCurrent(boxed[index - 1])) {
            list.addView(
                View(this).apply { setBackgroundColor(uiColor(UiRole.LIST_DIVIDER)) },
                LinearLayout.LayoutParams(match, 1).apply {
                    marginStart = dp(ROW_PAD_H_DP)
                    marginEnd = dp(ROW_PAD_H_DP)
                },
            )
        }
        val view = row(tag, pill = false)
        if (isCurrent(tag)) currentRow = view
        list.addView(view, LinearLayout.LayoutParams(match, wrap))
    }
    val scroll = ScrollView(this).apply {
        background = GradientDrawable().apply {
            cornerRadius = dp(BOX_RADIUS_DP).toFloat()
            setStroke(dp(1f).coerceAtLeast(1), uiColor(UiRole.DIALOG_FRAME))
        }
        clipToOutline = true
        addView(list)
    }
    // weighted: where the dialog is short, the box gives way and the pair above it stays whole
    holder.addView(scroll, LinearLayout.LayoutParams(match, 0, 1f))

    getAlertDialogBuilder()
        .setNegativeButton(org.fossify.commons.R.string.cancel, null)
        .apply {
            setupDialogStuff(holder, this) {
                dialog = it
                // open on the current language, not on the top of a long list
                scroll.post { currentRow?.let { row -> scroll.scrollTo(0, (row.top - row.height).coerceAtLeast(0)) } }
            }
        }
}
