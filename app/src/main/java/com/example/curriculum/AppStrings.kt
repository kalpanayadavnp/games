package com.example.curriculum

import com.example.data.AppLanguage
import com.example.data.GameId
import com.example.data.GradeLevel
import com.example.viewmodel.SubjectFilter

object AppStrings {

    fun navGames(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "खेलहरू" else "Games"

    fun navStickers(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "स्टिकर" else "Stickers"

    fun navExplorers(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "खेलाडी" else "Explorers"

    fun switchExplorer(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "खेलाडी बदल्नुहोस्" else "Switch explorer"

    fun countdownBannerTitle(name: String, lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) {
            "नमस्ते $name! कक्षा २ पुग्न २ महिना बाँकी!"
        } else {
            "Hi $name! 2 Months to Class 2!"
        }

    fun countdownBannerSub(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) {
            "कक्षा १ को अभ्यास र कक्षा २ को नयाँ गुणा खेल सँगै सिकौँ!"
        } else {
            "Master Class 1 skills & preview Class 2 math, multiplication, and reading!"
        }

    fun heroCtaPlay(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "खेलौँ!" else "Play!"

    fun learningLevelLabel(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "सिकाइ तह" else "Learning Level"

    fun gradeLabel(grade: GradeLevel, lang: AppLanguage): String = when (grade) {
        GradeLevel.CLASS_1 -> if (lang == AppLanguage.NEPALI) "कक्षा १" else "Class 1"
        GradeLevel.BRIDGE_TO_CLASS_2 -> if (lang == AppLanguage.NEPALI) "कक्षा २ तयारी" else "Class 2 Prep"
        GradeLevel.CLASS_2 -> if (lang == AppLanguage.NEPALI) "कक्षा २" else "Class 2"
    }

    fun filterLabel(filter: SubjectFilter, lang: AppLanguage): String = when (filter) {
        SubjectFilter.ALL -> if (lang == AppLanguage.NEPALI) "सबै खेल" else "All Games"
        SubjectFilter.MATH -> if (lang == AppLanguage.NEPALI) "गणित" else "Math"
        SubjectFilter.LANGUAGE_ARTS -> if (lang == AppLanguage.NEPALI) "भाषा कला" else "Language"
    }

    fun subjectLabel(isMath: Boolean, lang: AppLanguage): String = when {
        isMath && lang == AppLanguage.NEPALI -> "गणित"
        !isMath && lang == AppLanguage.NEPALI -> "भाषा कला"
        isMath -> "Math"
        else -> "Language Arts"
    }

    fun gameTitle(gameId: GameId, lang: AppLanguage): String = when (gameId) {
        GameId.MANGO_MATH -> if (lang == AppLanguage.NEPALI) "आँप रूख गणित" else "Mango Tree Math"
        GameId.MULTIPLY_SAFARI -> if (lang == AppLanguage.NEPALI) "गुनन सफारी" else "Jungle Multiplication"
        GameId.RIVER_HOP -> if (lang == AppLanguage.NEPALI) "नदी फड्को गणित" else "River Hop Math"
        GameId.PARROT_PHONICS -> if (lang == AppLanguage.NEPALI) "सुगा शब्द गुँड" else "Parrot Word Nest"
        GameId.MONKEY_SENTENCES -> if (lang == AppLanguage.NEPALI) "बाँदर वाक्य लहरा" else "Monkey Vine Sentences"
    }

    fun gameSubtitle(gameId: GameId, grade: GradeLevel, lang: AppLanguage): String {
        return if (lang == AppLanguage.NEPALI) {
            when (gameId) {
                GameId.MANGO_MATH -> when (grade) {
                    GradeLevel.CLASS_1 -> "आँप गनेर जोड र घटाउ गरौँ (१–२०)"
                    GradeLevel.BRIDGE_TO_CLASS_2 -> "२० भित्र र २-अङ्कको रमाइलो जोड-घटाउ"
                    GradeLevel.CLASS_2 -> "२-अङ्कको बाकस जोड र घटाउ"
                }
                GameId.MULTIPLY_SAFARI -> when (grade) {
                    GradeLevel.CLASS_1 -> "२ र ५ को समूह गनेर गुणा सिकौँ"
                    GradeLevel.BRIDGE_TO_CLASS_2 -> "२, ३, ४, ५ र १० को गुणा र टोकरी खेल"
                    GradeLevel.CLASS_2 -> "२ देखि १० सम्मको पहाडा र खाली ठाउँ"
                }
                GameId.RIVER_HOP -> when (grade) {
                    GradeLevel.CLASS_1 -> "ढुङ्गामा उफ्रिँदै छिटो जोड-घटाउ गरौँ"
                    GradeLevel.BRIDGE_TO_CLASS_2 -> "हराएको सङ्ख्या र गुणा फड्को"
                    GradeLevel.CLASS_2 -> "ठूला सङ्ख्या र पहेँलो ढुङ्गा फड्को"
                }
                GameId.PARROT_PHONICS -> when (grade) {
                    GradeLevel.CLASS_1 -> "अक्षर मिलाएर सरल नेपाली शब्द बनाऔँ"
                    GradeLevel.BRIDGE_TO_CLASS_2 -> "मात्रा र अक्षर जोडेर शब्द बनाऔँ"
                    GradeLevel.CLASS_2 -> "लामो शब्द र कठिन मात्रा अभ्यास"
                }
                GameId.MONKEY_SENTENCES -> when (grade) {
                    GradeLevel.CLASS_1 -> "सरल नेपाली वाक्य र शब्द चिन्ने खेल"
                    GradeLevel.BRIDGE_TO_CLASS_2 -> "कक्षा २ का लागि वाक्य र शब्द अभ्यास"
                    GradeLevel.CLASS_2 -> "लामो रमाइलो वाक्य मिलाउने खेल"
                }
            }
        } else {
            when (gameId) {
                GameId.MANGO_MATH -> when (grade) {
                    GradeLevel.CLASS_1 -> "Count & add sweet mangoes (1–20)"
                    GradeLevel.BRIDGE_TO_CLASS_2 -> "Bridge sums up to 40 with mango crates"
                    GradeLevel.CLASS_2 -> "Two-digit jungle sums & differences"
                }
                GameId.MULTIPLY_SAFARI -> when (grade) {
                    GradeLevel.CLASS_1 -> "Skip-count berry baskets (×2, ×5, ×10)"
                    GradeLevel.BRIDGE_TO_CLASS_2 -> "Equal groups & tables (×2 to ×5, ×10)"
                    GradeLevel.CLASS_2 -> "Times tables (×2 to ×10) & missing factors"
                }
                GameId.RIVER_HOP -> when (grade) {
                    GradeLevel.CLASS_1 -> "Hop across stones with quick sums"
                    GradeLevel.BRIDGE_TO_CLASS_2 -> "Missing numbers & quick ×2/×5 leaps"
                    GradeLevel.CLASS_2 -> "Missing numbers & bigger river leaps"
                }
                GameId.PARROT_PHONICS -> when (grade) {
                    GradeLevel.CLASS_1 -> "Build 3-letter words from sounds"
                    GradeLevel.BRIDGE_TO_CLASS_2 -> "Blends, vowel teams & Class 2 prep"
                    GradeLevel.CLASS_2 -> "Digraphs, long vowels & word building"
                }
                GameId.MONKEY_SENTENCES -> when (grade) {
                    GradeLevel.CLASS_1 -> "Order simple words & sight words"
                    GradeLevel.BRIDGE_TO_CLASS_2 -> "Build longer sentences & prep words"
                    GradeLevel.CLASS_2 -> "Full sentences & Class 2 sight words"
                }
            }
        }
    }

    fun startButton(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "सुरु गरौँ" else "Start"

    fun listenButton(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "सुन्नुहोस्" else "Listen"

    fun questionProgress(current: Int, total: Int, lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "प्रश्न $current / $total" else "Question $current of $total"

    fun stickerAlbumTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "सफारी स्टिकर एल्बम" else "Safari Sticker Album"

    fun unlockedCountText(unlocked: Int, total: Int, lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "$total मध्ये $unlocked स्टिकर खुल्यो" else "$unlocked of $total Stickers Unlocked"

    fun unlockedBadge(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "खुल्यो!" else "Unlocked!"

    fun celebrationTitle(name: String, lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "स्याबास $name! खेल पूरा भयो!" else "Hooray $name! Adventure Complete!"

    fun starsEarnedText(stars: Int, lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "+$stars सुनौला तारा प्राप्त भयो!" else "+$stars Golden Star${if (stars == 1) "" else "s"} Earned!"

    fun accuracyText(correct: Int, total: Int, lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "$total मध्ये $correct प्रश्न पहिलो प्रयासमा मिल्यो" else "$correct out of $total solved on the first try"

    fun playAgain(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "फेरि खेलौँ" else "Play Again"

    fun backToSafari(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "मुख्य पृष्ठमा जाऔँ" else "Back to Safari"

    fun newStickerUnlocked(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "नयाँ स्टिकर खुल्यो!" else "New Sticker Unlocked!"

    fun explorersTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "सफारी खेलाडीहरू" else "Safari Explorers"

    fun explorersSubtitle(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "हरेक खेलाडीको तारा, तह र स्टिकर यही मोबाइलमा सुरक्षित रहन्छ।" else "Each explorer keeps their own stars, level, and sticker album on this device."

    fun addExplorerTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "नयाँ खेलाडी थप्नुहोस्" else "Add New Explorer"

    fun joinSafariButton(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) "सफारीमा सामेल हुनुहोस्!" else "Join the Safari!"

    fun cheers(lang: AppLanguage): List<String> = if (lang == AppLanguage.NEPALI) {
        listOf("स्याबास!", "अद्भुत!", "एकदम सही!", "बधाई छ!", "शानदार काम!")
    } else {
        listOf("Awesome job!", "Way to go!", "You nailed it!", "Super smart!", "Sunny high-five!")
    }
}
