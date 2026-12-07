package com.example

import com.example.curriculum.CurriculumEngine
import com.example.curriculum.SafariQuestion
import com.example.data.AppLanguage
import com.example.data.GameId
import com.example.data.GradeLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CurriculumEngineTest {

    @Test
    fun generatesEightQuestionsForEveryGameGradeAndLanguage() {
        val random = Random(42)
        for (lang in AppLanguage.entries) {
            for (grade in GradeLevel.entries) {
                for (game in GameId.entries) {
                    val round = CurriculumEngine.generateRound(game, grade, lang, random)
                    assertEquals(
                        "Expected 8 questions for ${game.key} (${grade.label}, ${lang.code})",
                        CurriculumEngine.QUESTIONS_PER_ROUND,
                        round.size
                    )
                }
            }
        }
    }

    @Test
    fun multiplySafariGeneratesValidGroupsAndOptions() {
        for (grade in GradeLevel.entries) {
            val round = CurriculumEngine.generateRound(
                GameId.MULTIPLY_SAFARI,
                grade,
                AppLanguage.ENGLISH,
                Random(17)
            )
            for (item in round) {
                val q = item as SafariQuestion.MultiplySafari
                assertEquals(4, q.options.size)
                assertTrue(q.correctAnswer in q.options)
                assertEquals(q.groups, q.skipCountSequence.size)
                assertEquals(q.groups * q.perGroup, q.skipCountSequence.last())
            }
        }
    }

    @Test
    fun nepaliPhonicsContainsAllAksharPartsInTiles() {
        for (grade in GradeLevel.entries) {
            val round = CurriculumEngine.generateRound(
                GameId.PARROT_PHONICS,
                grade,
                AppLanguage.NEPALI,
                Random(11)
            )
            for (item in round) {
                val q = item as SafariQuestion.ParrotPhonics
                assertEquals(q.targetWord, q.phonemeParts.joinToString(""))
                assertTrue(q.tileChoices.containsAll(q.phonemeParts))
            }
        }
    }

    @Test
    fun monkeySentencesAlternatesSentenceBuilderAndSightWordCatchBilingually() {
        for (lang in AppLanguage.entries) {
            val round = CurriculumEngine.generateRound(
                GameId.MONKEY_SENTENCES,
                GradeLevel.BRIDGE_TO_CLASS_2,
                lang,
                Random(3)
            )
            round.forEachIndexed { idx, question ->
                if (idx % 2 == 0) {
                    val sb = question as SafariQuestion.SentenceBuilder
                    assertEquals(sb.orderedWords.size, sb.scrambledWords.size)
                    assertTrue(sb.scrambledWords.containsAll(sb.orderedWords))
                } else {
                    val sw = question as SafariQuestion.SightWordCatch
                    assertEquals(4, sw.options.size)
                    assertTrue(sw.targetWord in sw.options)
                }
            }
        }
    }
}
