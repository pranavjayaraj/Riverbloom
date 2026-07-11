package com.base.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.base.core.R

/**
 * Riverbloom design tokens — the warm "mirror, not scold" system from the
 * Riverbloom Screens design doc. Deep teal + sage + off-white, with coral
 * reserved for the "Try tonight" experiments. Lora (serif) for reflective
 * headings, Karla (sans) for everything else.
 *
 * Kept separate from the legacy [AppColors]/[AppType] (Pausible) tokens so the
 * two systems don't collide while screens migrate.
 */

// ── Colours ───────────────────────────────────────────────────
object RbColors {
    val primary = Color(0xFF0F5257)      // deep teal — headings, buttons, hero stat
    val primaryDeep = Color(0xFF0A3A3E)  // text on sage
    val surface = Color(0xFFF7F5F0)      // screen background
    val white = Color(0xFFFFFFFF)

    val sage = Color(0xFF9FC0A9)         // brand wave, accents
    val sageBg = Color(0xFFDCE8DF)       // soft sage card / chip
    val sageText = Color(0xFF4E7A6E)     // labels on sage
    val sageTextDeep = Color(0xFF265B54)

    val ink = Color(0xFF3B4A48)          // body text
    val inkMuted = Color(0xFF7A8A87)     // eyebrows, captions

    // Coral — reserved for "Try tonight" experiments
    val coralBg = Color(0xFFF9E9E5)
    val coralLabel = Color(0xFFB25B4C)
    val coralText = Color(0xFF6E3A32)
    val coral = Color(0xFFE8998D)

    // Nav + hairlines
    val navIdle = Color(0xFFA6B0AC)
    val navBorder = Color(0xFFECE8DF)
    val homeIndicator = Color(0xFFC9D4CD)
    val refreshBg = Color(0xFFE9E6DE)

    val textOnPrimary = Color(0xFFF7F5F0)
    val statusInk = Color(0xFF3B4A48)
}

// ── Fonts ─────────────────────────────────────────────────────
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
object RbFonts {
    private fun lora(weight: Int, italic: Boolean = false) = Font(
        resId = if (italic) R.font.lora_italic_variable else R.font.lora_variable,
        weight = FontWeight(weight),
        variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
    )

    private fun karla(weight: Int) = Font(
        resId = R.font.karla_variable,
        weight = FontWeight(weight),
        variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
    )

    /** Lora — reflective serif headings. */
    val Serif = FontFamily(
        lora(400), lora(500), lora(600), lora(700),
        lora(400, italic = true), lora(500, italic = true),
    )

    /** Karla — everything else. */
    val Sans = FontFamily(
        karla(300), karla(400), karla(500), karla(600), karla(700),
    )
}

// ── Type scale ────────────────────────────────────────────────
object RbType {
    private fun serif(size: Float, weight: FontWeight, lineHeight: Float, tracking: Float = 0f, italic: Boolean = false) =
        TextStyle(
            fontFamily = RbFonts.Serif,
            fontSize = size.sp,
            fontWeight = weight,
            lineHeight = lineHeight.sp,
            letterSpacing = tracking.sp,
        )

    private fun sans(size: Float, weight: FontWeight, lineHeight: Float? = null, tracking: Float = 0f) =
        TextStyle(
            fontFamily = RbFonts.Sans,
            fontSize = size.sp,
            fontWeight = weight,
            letterSpacing = tracking.sp,
        ).let { if (lineHeight != null) it.copy(lineHeight = lineHeight.sp) else it }

    // Serif headings (Lora)
    val heroTitle = serif(40f, FontWeight.Medium, lineHeight = 44.8f, tracking = (-0.5f))
    val screenTitle = serif(32f, FontWeight.Medium, lineHeight = 35.8f)
    val cardTitle = serif(23f, FontWeight.Medium, lineHeight = 28.7f)
    val analyzingLine = serif(22f, FontWeight.Normal, lineHeight = 26f, italic = true)

    // Sans (Karla)
    val brand = sans(15f, FontWeight.Medium, tracking = 2.4f)          // RIVERBLOOM wordmark
    val eyebrow = sans(13f, FontWeight.SemiBold, tracking = 1.8f)      // date / section labels
    val chipLabel = sans(11.5f, FontWeight.Bold, tracking = 1.15f)     // card category chips
    val tryLabel = sans(12f, FontWeight.Bold, tracking = 0.96f)        // TRY TONIGHT
    val navLabel = sans(10.5f, FontWeight.SemiBold)
    val navLabelActive = sans(10.5f, FontWeight.Bold)

    val body = sans(16.5f, FontWeight.Normal, lineHeight = 25.6f)      // welcome intro
    val cardBody = sans(15f, FontWeight.Normal, lineHeight = 24f)      // insight paragraphs
    val tryBody = sans(14f, FontWeight.Medium, lineHeight = 21f)
    val permTitle = sans(15f, FontWeight.Bold)
    val permBody = sans(14f, FontWeight.Normal, lineHeight = 21.7f)
    val caption = sans(12.5f, FontWeight.Normal, lineHeight = 18.75f)

    val cta = sans(17f, FontWeight.Bold, tracking = 0.2f)
    val demoLink = sans(15f, FontWeight.SemiBold)

    // Bento stat block
    val statBig = sans(34f, FontWeight.Bold, lineHeight = 35.7f)
    val statMed = sans(26f, FontWeight.Bold)
    val statSmall = sans(22f, FontWeight.Bold)
    val statLabel = sans(12.5f, FontWeight.Medium, tracking = 0.75f)
    val topAppLabel = sans(12f, FontWeight.Medium, lineHeight = 16.2f)
}
