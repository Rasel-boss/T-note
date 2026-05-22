package com.example.ui.theme

import androidx.compose.ui.graphics.Color

data class NoteColorPalette(
    val name: String,
    val lightColor: Color,
    val darkColor: Color
)

object NoteColors {
    val list = listOf(
        NoteColorPalette("Default Surface", Color(0xFFF5F5F7), Color(0xFF1E1E24)),
        NoteColorPalette("Sweet Coral", Color(0xFFFFB3B3), Color(0xFF602828)),
        NoteColorPalette("Sunny Peach", Color(0xFFFFD1A9), Color(0xFF604128)),
        NoteColorPalette("Soft Butter", Color(0xFFFFF0B3), Color(0xFF5A4F20)),
        NoteColorPalette("Mint Tea", Color(0xFFD1FFD1), Color(0xFF205020)),
        NoteColorPalette("Ocean Breeze", Color(0xFFC4FAF8), Color(0xFF1C4846)),
        NoteColorPalette("Sky Echo", Color(0xFFD6E4FF), Color(0xFF22365A)),
        NoteColorPalette("Lilac Haze", Color(0xFFE8D3FF), Color(0xFF3B2752)),
        NoteColorPalette("Rose Quartz", Color(0xFFFFD6E8), Color(0xFF55223A))
    )
}
