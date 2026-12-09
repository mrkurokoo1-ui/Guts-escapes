package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.game.shared.GameColor

fun GameColor.toCompose(): Color = Color(argb)

val AppWallpaper.drawableRes: Int
    @DrawableRes
    get() = when (this) {
        AppWallpaper.PIXEL_CATHEDRAL -> R.drawable.img_pixel_eclipse_wallpaper_1796833765371
        AppWallpaper.ASTRAL_CITADEL -> R.drawable.img_astral_citadel_wallpaper_1796833765178
        AppWallpaper.HILL_OF_SWORDS -> R.drawable.img_eclipse_backdrop_1796831719081
        AppWallpaper.SWORDSMAN_CLASSIC -> R.drawable.img_title_swordsman_1796831719336
    }
