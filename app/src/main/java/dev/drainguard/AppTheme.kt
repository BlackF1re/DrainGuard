package dev.drainguard

import androidx.compose.ui.graphics.Color

data class AppPalette(
    val id: String,
    val name: String,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    val container: Color,
    val onContainer: Color,
    val surfaceVariant: Color,
    val isDark: Boolean = true,
)

val appPalettes = listOf(
    AppPalette("jade", "Нефрит", Color(0xFF72E6B9), Color(0xFF003826), Color(0xFFB5F1D2), Color(0xFF103426), Color(0xFF1D3A2E), Color(0xFFD7F8E7), Color(0xFF192A20)),
    AppPalette("ocean", "Океан", Color(0xFF77D5FF), Color(0xFF003548), Color(0xFFB9E9FF), Color(0xFF063348), Color(0xFF17394B), Color(0xFFD1F0FF), Color(0xFF172832)),
    AppPalette("amber", "Янтарь", Color(0xFFFFC36A), Color(0xFF452A00), Color(0xFFFFDEAB), Color(0xFF442B05), Color(0xFF493512), Color(0xFFFFE7BE), Color(0xFF302515)),
    AppPalette("violet", "Аметист", Color(0xFFD0BCFF), Color(0xFF381E72), Color(0xFFE9DDFF), Color(0xFF37235D), Color(0xFF392B52), Color(0xFFF0E7FF), Color(0xFF292033)),
    AppPalette("rose", "Роза", Color(0xFFFFB1C8), Color(0xFF651A35), Color(0xFFFFD9E3), Color(0xFF651A35), Color(0xFF4D2635), Color(0xFFFFE8EE), Color(0xFF33202A)),
    AppPalette("jade_light", "Нефрит · светлая", Color(0xFF006C4B), Color.White, Color(0xFF306A55), Color.White, Color(0xFFC0F3D9), Color(0xFF003826), Color(0xFFD8EDE1), false),
    AppPalette("ocean_light", "Океан · светлая", Color(0xFF006686), Color.White, Color(0xFF36677A), Color.White, Color(0xFFC5EDFF), Color(0xFF003548), Color(0xFFD8EBF1), false),
    AppPalette("amber_light", "Янтарь · светлая", Color(0xFF855300), Color.White, Color(0xFF765B2B), Color.White, Color(0xFFFFDFAB), Color(0xFF2A1800), Color(0xFFF5E8D1), false),
    AppPalette("violet_light", "Аметист · светлая", Color(0xFF6750A4), Color.White, Color(0xFF625B71), Color.White, Color(0xFFE9DDFF), Color(0xFF281542), Color(0xFFEAE4F2), false),
    AppPalette("rose_light", "Роза · светлая", Color(0xFF9A405B), Color.White, Color(0xFF785663), Color.White, Color(0xFFFFD9E3), Color(0xFF3E001D), Color(0xFFF6E0E7), false),
)

val systemPalette = AppPalette("system", "Как в системе", Color(0xFF6750A4), Color.White, Color(0xFF625B71), Color.White, Color(0xFFE9DDFF), Color(0xFF281542), Color(0xFFEAE4F2))
