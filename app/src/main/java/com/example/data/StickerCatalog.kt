package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Brightness7
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FilterVintage
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.JungleEmerald
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MangoSunshine
import com.example.ui.theme.ToucanCoral
import com.example.ui.theme.VinePurple

data class SafariStickerSpec(
    val key: String,
    val title: String,
    val titleNe: String,
    val unlockHint: String,
    val unlockHintNe: String,
    val icon: ImageVector,
    val accentColor: Color
) {
    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) titleNe else title

    fun localizedHint(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) unlockHintNe else unlockHint
}

object StickerCatalog {
    val all: List<SafariStickerSpec> = listOf(
        SafariStickerSpec(
            key = "welcome_scout",
            title = "Safari Scout",
            titleNe = "सफारी स्काउट",
            unlockHint = "Start your SafariSprouts adventure",
            unlockHintNe = "सफारी यात्रा सुरु गर्नुहोस्",
            icon = Icons.Rounded.Explore,
            accentColor = JungleEmerald
        ),
        SafariStickerSpec(
            key = "first_star",
            title = "First Star Sprout",
            titleNe = "पहिलो तारा",
            unlockHint = "Finish any learning game round",
            unlockHintNe = "कुनै पनि खेलको १ राउन्ड पूरा गर्नुहोस्",
            icon = Icons.Rounded.Brightness7,
            accentColor = MangoSunshine
        ),
        SafariStickerSpec(
            key = "mango_picker",
            title = "Mango Picker",
            titleNe = "आँप टिप्ने",
            unlockHint = "Complete Mango Tree Math",
            unlockHintNe = "आँप रूख गणित पूरा गर्नुहोस्",
            icon = Icons.Rounded.Spa,
            accentColor = ToucanCoral
        ),
        SafariStickerSpec(
            key = "times_tiger",
            title = "Times Table Tiger",
            titleNe = "गुणा बाघ",
            unlockHint = "Complete Jungle Multiplication",
            unlockHintNe = "गुनन सफारी पूरा गर्नुहोस्",
            icon = Icons.Rounded.Close,
            accentColor = MangoSunshine
        ),
        SafariStickerSpec(
            key = "river_jumper",
            title = "River Hopper",
            titleNe = "नदी फड्को",
            unlockHint = "Complete River Hop Math",
            unlockHintNe = "नदी फड्को गणित पूरा गर्नुहोस्",
            icon = Icons.Rounded.Calculate,
            accentColor = ToucanCoral
        ),
        SafariStickerSpec(
            key = "parrot_speller",
            title = "Parrot Speller",
            titleNe = "सुगा अक्षरकार",
            unlockHint = "Complete Parrot Word Nest",
            unlockHintNe = "सुगा शब्द गुँड पूरा गर्नुहोस्",
            icon = Icons.Rounded.MusicNote,
            accentColor = LagoonTeal
        ),
        SafariStickerSpec(
            key = "vine_storyteller",
            title = "Vine Storyteller",
            titleNe = "लहरा कथावाचक",
            unlockHint = "Complete Monkey Vine Sentences",
            unlockHintNe = "बाँदर वाक्य लहरा पूरा गर्नुहोस्",
            icon = Icons.Rounded.AutoStories,
            accentColor = LagoonTeal
        ),
        SafariStickerSpec(
            key = "perfect_round",
            title = "Golden Sun Crown",
            titleNe = "सुनौलो मुकुट",
            unlockHint = "Earn all 3 stars in any game round",
            unlockHintNe = "कुनै खेलमा ३ तारा जित्नुहोस्",
            icon = Icons.Rounded.WorkspacePremium,
            accentColor = MangoSunshine
        ),
        SafariStickerSpec(
            key = "bilingual_star",
            title = "Bilingual Explorer",
            titleNe = "दुई भाषा जान्ने",
            unlockHint = "Play a game in Nepali or English",
            unlockHintNe = "नेपाली वा अङ्ग्रेजीमा खेल खेल्नुहोस्",
            icon = Icons.Rounded.Translate,
            accentColor = LagoonTeal
        ),
        SafariStickerSpec(
            key = "star_collector_5",
            title = "Jungle Blossom",
            titleNe = "जङ्गल फूल",
            unlockHint = "Collect 5 total stars",
            unlockHintNe = "जम्मा ५ तारा जम्मा गर्नुहोस्",
            icon = Icons.Rounded.LocalFlorist,
            accentColor = JungleEmerald
        ),
        SafariStickerSpec(
            key = "star_collector_15",
            title = "Canopy Champion",
            titleNe = "वन च्याम्पियन",
            unlockHint = "Collect 15 total stars",
            unlockHintNe = "जम्मा १५ तारा जम्मा गर्नुहोस्",
            icon = Icons.Rounded.Forest,
            accentColor = JungleEmerald
        ),
        SafariStickerSpec(
            key = "star_collector_30",
            title = "Safari Legend",
            titleNe = "सफारी महानायक",
            unlockHint = "Collect 30 total stars",
            unlockHintNe = "जम्मा ३० तारा जम्मा गर्नुहोस्",
            icon = Icons.Rounded.EmojiEvents,
            accentColor = MangoSunshine
        ),
        SafariStickerSpec(
            key = "all_rounder",
            title = "All-Jungle Explorer",
            titleNe = "सबै खेल विजेता",
            unlockHint = "Play all 5 Safari games",
            unlockHintNe = "पाँचै सफारी खेल खेल्नुहोस्",
            icon = Icons.Rounded.Pets,
            accentColor = VinePurple
        ),
        SafariStickerSpec(
            key = "class2_scholar",
            title = "Class 2 Trailblazer",
            titleNe = "कक्षा २ अग्रगामी",
            unlockHint = "Complete a Class 2 Prep or Class 2 round",
            unlockHintNe = "कक्षा २ तयारी वा कक्षा २ को खेल पूरा गर्नुहोस्",
            icon = Icons.Rounded.School,
            accentColor = LagoonTeal
        ),
        SafariStickerSpec(
            key = "math_whiz",
            title = "Sunny Math Whiz",
            titleNe = "गणित जादुगर",
            unlockHint = "Earn 3 stars in Mango & Multiplication",
            unlockHintNe = "आँप र गुणा दुवैमा ३ तारा जित्नुहोस्",
            icon = Icons.Rounded.AutoAwesome,
            accentColor = ToucanCoral
        ),
        SafariStickerSpec(
            key = "kind_heart",
            title = "Buddy Bestie",
            titleNe = "प्यारो साथी",
            unlockHint = "Play 5 total rounds with your buddy",
            unlockHintNe = "आफ्नो साथीसँग ५ राउन्ड खेल्नुहोस्",
            icon = Icons.Rounded.Favorite,
            accentColor = ToucanCoral
        ),
        SafariStickerSpec(
            key = "rocket_learner",
            title = "Super Sprout",
            titleNe = "सुपर आरव",
            unlockHint = "Answer 50 total questions correctly",
            unlockHintNe = "जम्मा ५० प्रश्न सही मिलाउनुहोस्",
            icon = Icons.Rounded.RocketLaunch,
            accentColor = VinePurple
        ),
        SafariStickerSpec(
            key = "word_wizard",
            title = "Word Vine Wizard",
            titleNe = "शब्द जादुगर",
            unlockHint = "Earn 3 stars in both Language games",
            unlockHintNe = "दुवै भाषा खेलमा ३ तारा जित्नुहोस्",
            icon = Icons.Rounded.FilterVintage,
            accentColor = LagoonTeal
        )
    )

    fun byKey(key: String): SafariStickerSpec? = all.firstOrNull { it.key == key }
}
