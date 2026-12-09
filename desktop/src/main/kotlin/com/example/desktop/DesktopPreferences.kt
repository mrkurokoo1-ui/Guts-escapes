package com.example.desktop

import com.example.game.AppWallpaper
import com.example.game.GutsSkin
import com.example.game.MonsterSkin
import java.io.File
import java.util.Properties

data class DesktopRecords(
    val highScore: Int = 0,
    val bestDistanceMeters: Int = 0,
    val totalParries: Int = 0,
    val highestWave: Int = 1,
    val soundEnabled: Boolean = true,
    val sfxVolume: Float = 0.85f,
    val screenShakeEnabled: Boolean = true,
    val selectedWallpaper: AppWallpaper = AppWallpaper.PIXEL_CATHEDRAL,
    val uiButtonColorArgb: Long = 0xFFC9182BL,
    val cryingOrbs: Int = 12,
    val autoBlockerRemainingSec: Float = 0f,
    val selectedGutsSkin: GutsSkin = GutsSkin.BLACK_SWORDSMAN,
    val unlockedGutsSkins: Set<GutsSkin> = setOf(GutsSkin.BLACK_SWORDSMAN),
    val selectedMonsterSkin: MonsterSkin = MonsterSkin.ECLIPSE_CLASSIC,
    val unlockedMonsterSkins: Set<MonsterSkin> = setOf(MonsterSkin.ECLIPSE_CLASSIC),
)

class DesktopPreferencesRepository {
    private val saveDir = File(System.getProperty("user.home"), ".guts-eclipse")
    private val saveFile = File(saveDir, "save.properties")

    fun load(): DesktopRecords {
        if (!saveFile.exists()) return DesktopRecords()
        val props = Properties()
        runCatching { saveFile.inputStream().use { props.load(it) } }

        val gutsName = props.getProperty("selected_guts_skin", GutsSkin.BLACK_SWORDSMAN.name)
        val unlockedGuts = props.getProperty("unlocked_guts_skins", GutsSkin.BLACK_SWORDSMAN.name)
            .split(",")
            .mapNotNull { n -> GutsSkin.entries.firstOrNull { it.name == n.trim() } }
            .toSet()
            .ifEmpty { setOf(GutsSkin.BLACK_SWORDSMAN) }

        val monsterName = props.getProperty("selected_monster_skin", MonsterSkin.ECLIPSE_CLASSIC.name)
        val unlockedMonsters = props.getProperty("unlocked_monster_skins", MonsterSkin.ECLIPSE_CLASSIC.name)
            .split(",")
            .mapNotNull { n -> MonsterSkin.entries.firstOrNull { it.name == n.trim() } }
            .toSet()
            .ifEmpty { setOf(MonsterSkin.ECLIPSE_CLASSIC) }

        val wallpaperName = props.getProperty("selected_wallpaper", AppWallpaper.PIXEL_CATHEDRAL.name)

        return DesktopRecords(
            highScore = props.getProperty("high_score")?.toIntOrNull() ?: 0,
            bestDistanceMeters = props.getProperty("best_distance")?.toIntOrNull() ?: 0,
            totalParries = props.getProperty("total_parries")?.toIntOrNull() ?: 0,
            highestWave = props.getProperty("highest_wave")?.toIntOrNull() ?: 1,
            soundEnabled = props.getProperty("sound_enabled")?.toBooleanStrictOrNull() ?: true,
            sfxVolume = (props.getProperty("sfx_volume")?.toFloatOrNull() ?: 0.85f).coerceIn(0f, 1f),
            screenShakeEnabled = props.getProperty("screen_shake_enabled")?.toBooleanStrictOrNull() ?: true,
            selectedWallpaper = AppWallpaper.entries.firstOrNull { it.name == wallpaperName } ?: AppWallpaper.PIXEL_CATHEDRAL,
            uiButtonColorArgb = props.getProperty("ui_button_color_argb")?.toLongOrNull() ?: 0xFFC9182BL,
            cryingOrbs = props.getProperty("crying_orbs")?.toIntOrNull() ?: 12,
            autoBlockerRemainingSec = props.getProperty("auto_blocker_sec")?.toFloatOrNull() ?: 0f,
            selectedGutsSkin = GutsSkin.entries.firstOrNull { it.name == gutsName } ?: GutsSkin.BLACK_SWORDSMAN,
            unlockedGutsSkins = unlockedGuts,
            selectedMonsterSkin = MonsterSkin.entries.firstOrNull { it.name == monsterName } ?: MonsterSkin.ECLIPSE_CLASSIC,
            unlockedMonsterSkins = unlockedMonsters,
        )
    }

    fun save(records: DesktopRecords) {
        runCatching {
            if (!saveDir.exists()) saveDir.mkdirs()
            val props = Properties()
            props["high_score"] = records.highScore.toString()
            props["best_distance"] = records.bestDistanceMeters.toString()
            props["total_parries"] = records.totalParries.toString()
            props["highest_wave"] = records.highestWave.toString()
            props["sound_enabled"] = records.soundEnabled.toString()
            props["sfx_volume"] = records.sfxVolume.toString()
            props["screen_shake_enabled"] = records.screenShakeEnabled.toString()
            props["selected_wallpaper"] = records.selectedWallpaper.name
            props["ui_button_color_argb"] = records.uiButtonColorArgb.toString()
            props["crying_orbs"] = records.cryingOrbs.toString()
            props["auto_blocker_sec"] = records.autoBlockerRemainingSec.coerceAtLeast(0f).toString()
            props["selected_guts_skin"] = records.selectedGutsSkin.name
            props["unlocked_guts_skins"] = records.unlockedGutsSkins.joinToString(",") { it.name }
            props["selected_monster_skin"] = records.selectedMonsterSkin.name
            props["unlocked_monster_skins"] = records.unlockedMonsterSkins.joinToString(",") { it.name }
            saveFile.outputStream().use { props.store(it, "Guts Eclipse PC Save Data") }
        }
    }
}
