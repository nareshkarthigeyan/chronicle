package dev.naresh.chronicle.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import dev.naresh.chronicle.R

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val DmSansFontFamily = FontFamily(
    Font(googleFont = GoogleFont("DM Sans"), fontProvider = provider, weight = FontWeight.Light),
    Font(googleFont = GoogleFont("DM Sans"), fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("DM Sans"), fontProvider = provider, weight = FontWeight.Medium)
)

val DmMonoFontFamily = FontFamily(
    Font(googleFont = GoogleFont("DM Mono"), fontProvider = provider, weight = FontWeight.Normal)
)

val LoraFontFamily = FontFamily(
    Font(R.font.lora_regular, FontWeight.Normal),
    Font(R.font.lora_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.lora_medium, FontWeight.Medium),
    Font(R.font.lora_medium_italic, FontWeight.Medium, FontStyle.Italic),
    Font(R.font.lora_semi_bold, FontWeight.SemiBold),
    Font(R.font.lora_semi_bold_italic, FontWeight.SemiBold, FontStyle.Italic),
    Font(R.font.lora_bold, FontWeight.Bold),
    Font(R.font.lora_bold_italic, FontWeight.Bold, FontStyle.Italic),
    Font(R.font.lora_regular, FontWeight.Light) // map Light to regular as Lora has no Light
)

val ChronicleTypography = Typography(
    displayLarge = TextStyle(fontFamily = LoraFontFamily, fontSize = 30.sp, fontWeight = FontWeight.Normal),
    bodyLarge = TextStyle(fontFamily = LoraFontFamily, fontSize = 15.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontFamily = LoraFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Normal),
    labelSmall = TextStyle(fontFamily = LoraFontFamily, fontSize = 10.sp, letterSpacing = 0.3.sp)
)
