package com.example.curriculum

import com.example.data.AppLanguage
import com.example.data.GameId
import com.example.data.GradeLevel
import kotlin.random.Random

sealed interface SafariQuestion {
    val spokenPrompt: String
    val hintText: String

    data class MangoMath(
        val leftValue: Int,
        val rightValue: Int,
        val isAddition: Boolean,
        val correctAnswer: Int,
        val options: List<Int>,
        val useTensBlocks: Boolean,
        override val spokenPrompt: String,
        override val hintText: String
    ) : SafariQuestion

    data class MultiplySafari(
        val groups: Int,
        val perGroup: Int,
        val correctAnswer: Int,
        val isMissingFactor: Boolean,
        val options: List<Int>,
        val skipCountSequence: List<Int>,
        override val spokenPrompt: String,
        override val hintText: String
    ) : SafariQuestion

    data class RiverHop(
        val leftText: String,
        val operatorText: String,
        val rightText: String,
        val resultText: String,
        val correctAnswer: Int,
        val options: List<Int>,
        override val spokenPrompt: String,
        override val hintText: String
    ) : SafariQuestion

    data class ParrotPhonics(
        val targetWord: String,
        val clueCategory: String,
        val clueDescription: String,
        val phonemeParts: List<String>,
        val tileChoices: List<String>,
        override val spokenPrompt: String,
        override val hintText: String
    ) : SafariQuestion

    data class SentenceBuilder(
        val orderedWords: List<String>,
        val scrambledWords: List<String>,
        val fullSentence: String,
        override val spokenPrompt: String,
        override val hintText: String
    ) : SafariQuestion

    data class SightWordCatch(
        val targetWord: String,
        val options: List<String>,
        val contextSentence: String,
        override val spokenPrompt: String,
        override val hintText: String
    ) : SafariQuestion
}

object CurriculumEngine {

    const val QUESTIONS_PER_ROUND = 8

    fun generateRound(
        gameId: GameId,
        gradeLevel: GradeLevel,
        language: AppLanguage = AppLanguage.ENGLISH,
        random: Random = Random.Default
    ): List<SafariQuestion> {
        return when (gameId) {
            GameId.MANGO_MATH -> generateMangoRound(gradeLevel, language, random)
            GameId.MULTIPLY_SAFARI -> generateMultiplyRound(gradeLevel, language, random)
            GameId.RIVER_HOP -> generateRiverHopRound(gradeLevel, language, random)
            GameId.PARROT_PHONICS -> generatePhonicsRound(gradeLevel, language, random)
            GameId.MONKEY_SENTENCES -> generateMonkeySentenceRound(gradeLevel, language, random)
        }
    }

    private fun generateMangoRound(
        gradeLevel: GradeLevel,
        language: AppLanguage,
        random: Random
    ): List<SafariQuestion.MangoMath> {
        val questions = mutableListOf<SafariQuestion.MangoMath>()
        val usedKeys = mutableSetOf<String>()

        while (questions.size < QUESTIONS_PER_ROUND) {
            val isAdd = questions.size % 2 == 0 || random.nextBoolean()
            val q = when (gradeLevel) {
                GradeLevel.CLASS_1 -> {
                    if (isAdd) {
                        val a = random.nextInt(1, 10)
                        val b = random.nextInt(1, 10)
                        val sum = a + b
                        SafariQuestion.MangoMath(
                            leftValue = a,
                            rightValue = b,
                            isAddition = true,
                            correctAnswer = sum,
                            options = buildNumberOptions(sum, 2, 20, random),
                            useTensBlocks = false,
                            spokenPrompt = if (language == AppLanguage.NEPALI) {
                                "जम्मा कति आँप भए? $a र $b जोड्नुहोस्।"
                            } else {
                                "How many mangoes altogether? $a plus $b."
                            },
                            hintText = if (language == AppLanguage.NEPALI) {
                                "पहिले $a गन्नुहोस्, अनि अरू $b थप्नुहोस्!"
                            } else {
                                "Count $a mangoes, then count $b more!"
                            }
                        )
                    } else {
                        val a = random.nextInt(5, 16)
                        val b = random.nextInt(1, a)
                        val diff = a - b
                        SafariQuestion.MangoMath(
                            leftValue = a,
                            rightValue = b,
                            isAddition = false,
                            correctAnswer = diff,
                            options = buildNumberOptions(diff, 1, 15, random),
                            useTensBlocks = false,
                            spokenPrompt = if (language == AppLanguage.NEPALI) {
                                "$a आँपबाट $b घटाउँदा कति बाँकी रहन्छ?"
                            } else {
                                "There are $a mangoes. Take away $b. How many are left?"
                            },
                            hintText = if (language == AppLanguage.NEPALI) {
                                "$a बाट $b आँप हटाएर गन्नुहोस्!"
                            } else {
                                "Start at $a and cross out $b mangoes!"
                            }
                        )
                    }
                }

                GradeLevel.BRIDGE_TO_CLASS_2 -> {
                    val useBlocks = questions.size >= 4
                    if (isAdd) {
                        val a = if (useBlocks) random.nextInt(12, 28) else random.nextInt(6, 15)
                        val b = if (useBlocks) random.nextInt(10, 19) else random.nextInt(4, 12)
                        val sum = a + b
                        SafariQuestion.MangoMath(
                            leftValue = a,
                            rightValue = b,
                            isAddition = true,
                            correctAnswer = sum,
                            options = buildNumberOptions(sum, 10, 50, random),
                            useTensBlocks = useBlocks,
                            spokenPrompt = if (language == AppLanguage.NEPALI) {
                                "$a र $b जोड्दा कति हुन्छ?"
                            } else {
                                "Class 2 prep! What is $a plus $b?"
                            },
                            hintText = if (language == AppLanguage.NEPALI) {
                                "दशको समूह र एकल आँप छुट्टाछुट्टै जोड्नुहोस्!"
                            } else {
                                "Count on from $a, or add tens and ones!"
                            }
                        )
                    } else {
                        val a = if (useBlocks) random.nextInt(22, 45) else random.nextInt(11, 20)
                        val b = if (useBlocks) random.nextInt(10, a - 5) else random.nextInt(3, a - 1)
                        val diff = a - b
                        SafariQuestion.MangoMath(
                            leftValue = a,
                            rightValue = b,
                            isAddition = false,
                            correctAnswer = diff,
                            options = buildNumberOptions(diff, 2, 40, random),
                            useTensBlocks = useBlocks,
                            spokenPrompt = if (language == AppLanguage.NEPALI) {
                                "$a बाट $b घटाउँदा कति हुन्छ?"
                            } else {
                                "Subtract carefully! What is $a minus $b?"
                            },
                            hintText = if (language == AppLanguage.NEPALI) {
                                "$b बाट गन्ती गर्दै $a सम्म पुग्नुहोस्!"
                            } else {
                                "Count up from $b to $a!"
                            }
                        )
                    }
                }

                GradeLevel.CLASS_2 -> {
                    if (isAdd) {
                        val a = random.nextInt(14, 58)
                        val b = random.nextInt(11, 39)
                        val sum = a + b
                        SafariQuestion.MangoMath(
                            leftValue = a,
                            rightValue = b,
                            isAddition = true,
                            correctAnswer = sum,
                            options = buildNumberOptions(sum, 20, 99, random),
                            useTensBlocks = true,
                            spokenPrompt = if (language == AppLanguage.NEPALI) {
                                "बाकस जोड्नुहोस्! $a र $b कति हुन्छ?"
                            } else {
                                "Add the jungle crates! What is $a plus $b?"
                            },
                            hintText = if (language == AppLanguage.NEPALI) {
                                "पहिले दशको बाकस र त्यसपछि एकल आँप जोड्नुहोस्।"
                            } else {
                                "Add the tens crates first, then add the single mangoes!"
                            }
                        )
                    } else {
                        val a = random.nextInt(32, 95)
                        val b = random.nextInt(11, a - 9)
                        val diff = a - b
                        SafariQuestion.MangoMath(
                            leftValue = a,
                            rightValue = b,
                            isAddition = false,
                            correctAnswer = diff,
                            options = buildNumberOptions(diff, 5, 85, random),
                            useTensBlocks = true,
                            spokenPrompt = if (language == AppLanguage.NEPALI) {
                                "ध्यान दिएर घटाउनुहोस्! $a माइनस $b कति हुन्छ?"
                            } else {
                                "Subtract carefully! What is $a minus $b?"
                            },
                            hintText = if (language == AppLanguage.NEPALI) {
                                "$a बाट ${b / 10} दश र ${b % 10} एक घटाउनुहोस्।"
                            } else {
                                "Take away ${b / 10} tens and ${b % 10} ones from $a."
                            }
                        )
                    }
                }
            }
            val key = "${q.leftValue}_${q.isAddition}_${q.rightValue}"
            if (key !in usedKeys) {
                usedKeys += key
                questions += q
            }
        }
        return questions
    }

    private fun generateMultiplyRound(
        gradeLevel: GradeLevel,
        language: AppLanguage,
        random: Random
    ): List<SafariQuestion.MultiplySafari> {
        val questions = mutableListOf<SafariQuestion.MultiplySafari>()
        val usedKeys = mutableSetOf<String>()

        while (questions.size < QUESTIONS_PER_ROUND) {
            val groups: Int
            val perGroup: Int
            val isMissingFactor: Boolean

            when (gradeLevel) {
                GradeLevel.CLASS_1 -> {
                    groups = random.nextInt(2, 6)
                    perGroup = listOf(1, 2, 5, 10)[random.nextInt(4)]
                    isMissingFactor = false
                }
                GradeLevel.BRIDGE_TO_CLASS_2 -> {
                    groups = random.nextInt(2, 7)
                    perGroup = listOf(2, 3, 4, 5, 10)[random.nextInt(5)]
                    isMissingFactor = questions.size == 6
                }
                GradeLevel.CLASS_2 -> {
                    groups = random.nextInt(2, 9)
                    perGroup = random.nextInt(2, 10)
                    isMissingFactor = questions.size % 3 == 2
                }
            }

            val product = groups * perGroup
            val key = "${groups}x${perGroup}_$isMissingFactor"
            if (key in usedKeys) continue
            usedKeys += key

            val skipSeq = (1..groups).map { it * perGroup }
            val target = if (isMissingFactor) perGroup else product
            val maxOpt = if (isMissingFactor) 12 else 100

            val spoken = if (language == AppLanguage.NEPALI) {
                if (isMissingFactor) {
                    "$groups गुणा कति गर्दा $product हुन्छ?"
                } else {
                    "$groups टोकरीमा प्रत्येकमा $perGroup आँप छन्। जम्मा कति आँप भए? $groups गुणा $perGroup।"
                }
            } else {
                if (isMissingFactor) {
                    "Find the missing number! $groups times what equals $product?"
                } else {
                    "$groups baskets with $perGroup berries each! What is $groups times $perGroup?"
                }
            }

            val hint = if (language == AppLanguage.NEPALI) {
                "फड्को मारेर गन्नुहोस्: ${skipSeq.joinToString(", ")}"
            } else {
                "Tap baskets to skip-count by $perGroup: ${skipSeq.joinToString(", ")}"
            }

            questions += SafariQuestion.MultiplySafari(
                groups = groups,
                perGroup = perGroup,
                correctAnswer = target,
                isMissingFactor = isMissingFactor,
                options = buildNumberOptions(target, 1, maxOpt, random),
                skipCountSequence = skipSeq,
                spokenPrompt = spoken,
                hintText = hint
            )
        }
        return questions
    }

    private fun generateRiverHopRound(
        gradeLevel: GradeLevel,
        language: AppLanguage,
        random: Random
    ): List<SafariQuestion.RiverHop> {
        val questions = mutableListOf<SafariQuestion.RiverHop>()
        val usedKeys = mutableSetOf<String>()

        while (questions.size < QUESTIONS_PER_ROUND) {
            val missingMiddle = questions.size % 3 == 1
            val q = when (gradeLevel) {
                GradeLevel.CLASS_1 -> {
                    val a = random.nextInt(2, 11)
                    val b = random.nextInt(2, 10)
                    val sum = a + b
                    if (!missingMiddle) {
                        val isSub = questions.size % 4 == 2
                        if (isSub) {
                            SafariQuestion.RiverHop(
                                leftText = "$sum",
                                operatorText = "−",
                                rightText = "$b",
                                resultText = "?",
                                correctAnswer = a,
                                options = buildNumberOptions(a, 1, 18, random),
                                spokenPrompt = if (language == AppLanguage.NEPALI) {
                                    "सही ढुङ्गामा उफ्रिनुहोस्! $sum बाट $b घटाउँदा कति हुन्छ?"
                                } else {
                                    "Hop to the right stone! What is $sum minus $b?"
                                },
                                hintText = if (language == AppLanguage.NEPALI) {
                                    "$sum बाट $b पछाडि गन्नुहोस्।"
                                } else {
                                    "Count back $b steps from $sum."
                                }
                            )
                        } else {
                            SafariQuestion.RiverHop(
                                leftText = "$a",
                                operatorText = "+",
                                rightText = "$b",
                                resultText = "?",
                                correctAnswer = sum,
                                options = buildNumberOptions(sum, 2, 20, random),
                                spokenPrompt = if (language == AppLanguage.NEPALI) {
                                    "सही ढुङ्गामा उफ्रिनुहोस्! $a र $b कति हुन्छ?"
                                } else {
                                    "Hop to the right stone! What is $a plus $b?"
                                },
                                hintText = if (language == AppLanguage.NEPALI) {
                                    "$a बाट अगाडि $b पटक गन्नुहोस्।"
                                } else {
                                    "Start at $a and hop forward $b times."
                                }
                            )
                        }
                    } else {
                        SafariQuestion.RiverHop(
                            leftText = "$a",
                            operatorText = "+",
                            rightText = "?",
                            resultText = "$sum",
                            correctAnswer = b,
                            options = buildNumberOptions(b, 1, 15, random),
                            spokenPrompt = if (language == AppLanguage.NEPALI) {
                                "खाली ढुङ्गा पत्ता लगाउनुहोस्! $a मा कति जोड्दा $sum हुन्छ?"
                            } else {
                                "Find the missing stone! $a plus what number equals $sum?"
                            },
                            hintText = if (language == AppLanguage.NEPALI) {
                                "$a पछि $sum नपुगुन्जेल गन्नुहोस्।"
                            } else {
                                "Count up from $a until you reach $sum."
                            }
                        )
                    }
                }

                GradeLevel.BRIDGE_TO_CLASS_2 -> {
                    val isMult = questions.size % 4 == 3
                    if (isMult) {
                        val a = random.nextInt(2, 6)
                        val b = listOf(2, 3, 5, 10)[random.nextInt(4)]
                        val prod = a * b
                        SafariQuestion.RiverHop(
                            leftText = "$a",
                            operatorText = "×",
                            rightText = "$b",
                            resultText = "?",
                            correctAnswer = prod,
                            options = buildNumberOptions(prod, 2, 60, random),
                            spokenPrompt = if (language == AppLanguage.NEPALI) {
                                "गुणा फड्को! $a गुणा $b कति हुन्छ?"
                            } else {
                                "Multiplication leap! What is $a times $b?"
                            },
                            hintText = if (language == AppLanguage.NEPALI) {
                                "$b लाई $a पटक जोड्नुहोस्!"
                            } else {
                                "Add $b, $a times!"
                            }
                        )
                    } else {
                        val a = random.nextInt(8, 28)
                        val b = random.nextInt(5, 19)
                        val sum = a + b
                        if (missingMiddle) {
                            SafariQuestion.RiverHop(
                                leftText = "$a",
                                operatorText = "+",
                                rightText = "?",
                                resultText = "$sum",
                                correctAnswer = b,
                                options = buildNumberOptions(b, 2, 30, random),
                                spokenPrompt = if (language == AppLanguage.NEPALI) {
                                    "$a मा कति जोड्दा $sum बन्छ?"
                                } else {
                                    "Missing stone! $a plus what equals $sum?"
                                },
                                hintText = if (language == AppLanguage.NEPALI) {
                                    "$sum बाट $a घटाउनुहोस्!"
                                } else {
                                    "Subtract $a from $sum to find the jump."
                                }
                            )
                        } else {
                            SafariQuestion.RiverHop(
                                leftText = "$a",
                                operatorText = "+",
                                rightText = "$b",
                                resultText = "?",
                                correctAnswer = sum,
                                options = buildNumberOptions(sum, 12, 60, random),
                                spokenPrompt = if (language == AppLanguage.NEPALI) {
                                    "नदी तर्न $a र $b जोड्नुहोस्!"
                                } else {
                                    "Cross the river! What is $a plus $b?"
                                },
                                hintText = if (language == AppLanguage.NEPALI) {
                                    "$a र $b लाई सजिलै दश र एकमा टुक्र्याएर जोड्नुहोस्।"
                                } else {
                                    "Count forward from $a by $b."
                                }
                            )
                        }
                    }
                }

                GradeLevel.CLASS_2 -> {
                    val a = random.nextInt(14, 55)
                    val b = random.nextInt(10, 35)
                    val sum = a + b
                    if (!missingMiddle) {
                        val isSub = questions.size % 4 == 2
                        if (isSub) {
                            SafariQuestion.RiverHop(
                                leftText = "$sum",
                                operatorText = "−",
                                rightText = "$b",
                                resultText = "?",
                                correctAnswer = a,
                                options = buildNumberOptions(a, 10, 90, random),
                                spokenPrompt = if (language == AppLanguage.NEPALI) {
                                    "$sum बाट $b घटाउँदा कति हुन्छ?"
                                } else {
                                    "Solve the river leap! What is $sum minus $b?"
                                },
                                hintText = if (language == AppLanguage.NEPALI) {
                                    "कुन सङ्ख्यामा $b जोड्दा $sum हुन्छ?"
                                } else {
                                    "Think: what plus $b equals $sum?"
                                }
                            )
                        } else {
                            SafariQuestion.RiverHop(
                                leftText = "$a",
                                operatorText = "+",
                                rightText = "$b",
                                resultText = "?",
                                correctAnswer = sum,
                                options = buildNumberOptions(sum, 20, 99, random),
                                spokenPrompt = if (language == AppLanguage.NEPALI) {
                                    "$a र $b जोड्नुहोस्!"
                                } else {
                                    "Solve the river leap! What is $a plus $b?"
                                },
                                hintText = if (language == AppLanguage.NEPALI) {
                                    "पहिले दश अनि एक जोड्नुहोस्!"
                                } else {
                                    "Break $b into ${b - (b % 10)} and ${b % 10} to hop faster!"
                                }
                            )
                        }
                    } else {
                        SafariQuestion.RiverHop(
                            leftText = "$a",
                            operatorText = "+",
                            rightText = "?",
                            resultText = "$sum",
                            correctAnswer = b,
                            options = buildNumberOptions(b, 8, 50, random),
                            spokenPrompt = if (language == AppLanguage.NEPALI) {
                                "$a मा कति जोड्दा $sum हुन्छ?"
                            } else {
                                "Find the missing number! $a plus what equals $sum?"
                            },
                            hintText = if (language == AppLanguage.NEPALI) {
                                "$sum बाट $a घटाएर उत्तर खोज्नुहोस्।"
                            } else {
                                "Subtract $a from $sum to find the missing jump!"
                            }
                        )
                    }
                }
            }
            val key = "${q.leftText}_${q.operatorText}_${q.rightText}_${q.resultText}"
            if (key !in usedKeys) {
                usedKeys += key
                questions += q
            }
        }
        return questions
    }

    private fun generatePhonicsRound(
        gradeLevel: GradeLevel,
        language: AppLanguage,
        random: Random
    ): List<SafariQuestion.ParrotPhonics> {
        if (language == AppLanguage.NEPALI) {
            val pool = when (gradeLevel) {
                GradeLevel.CLASS_1 -> nepaliClass1Words
                GradeLevel.BRIDGE_TO_CLASS_2 -> nepaliBridgeWords
                GradeLevel.CLASS_2 -> nepaliClass2Words
            }
            val extraAkshar = listOf("क", "म", "न", "प", "र", "स", "त", "ला", "मा", "पा", "फू", "च", "घ", "हा")
            return pool.shuffled(random).take(QUESTIONS_PER_ROUND).map { entry ->
                val extras = extraAkshar.filter { it !in entry.parts }.shuffled(random).take(3)
                val tiles = (entry.parts + extras).shuffled(random)
                SafariQuestion.ParrotPhonics(
                    targetWord = entry.word,
                    clueCategory = entry.category,
                    clueDescription = entry.clue,
                    phonemeParts = entry.parts,
                    tileChoices = tiles,
                    spokenPrompt = "शब्द बनाउनुहोस्: ${entry.word}। ${entry.clue}",
                    hintText = "पहिलो अक्षर '${entry.parts.first()}' बाट सुरु हुन्छ (${entry.parts.joinToString(" + ")})।"
                )
            }
        }

        val pool = when (gradeLevel) {
            GradeLevel.CLASS_1 -> class1PhonicsBank
            GradeLevel.BRIDGE_TO_CLASS_2 -> (class1PhonicsBank.takeLast(6) + class2PhonicsBank.take(10))
            GradeLevel.CLASS_2 -> class2PhonicsBank
        }
        val distractorsPool = if (gradeLevel == GradeLevel.CLASS_1) {
            listOf("b", "d", "m", "n", "p", "r", "s", "t", "a", "e", "i", "o", "u")
        } else {
            listOf("sh", "ch", "th", "ai", "ee", "oa", "oo", "tr", "bl", "igh", "r", "n", "s", "t")
        }

        return pool.shuffled(random).take(QUESTIONS_PER_ROUND).map { entry ->
            val extras = distractorsPool
                .filter { it !in entry.parts }
                .shuffled(random)
                .take(3)
            val tiles = (entry.parts + extras).shuffled(random)
            SafariQuestion.ParrotPhonics(
                targetWord = entry.word,
                clueCategory = entry.category,
                clueDescription = entry.clue,
                phonemeParts = entry.parts,
                tileChoices = tiles,
                spokenPrompt = "Build the word ${entry.word}. ${entry.clue}",
                hintText = "Starts with '${entry.parts.first()}' (${entry.parts.joinToString(" - ")})."
            )
        }
    }

    private fun generateMonkeySentenceRound(
        gradeLevel: GradeLevel,
        language: AppLanguage,
        random: Random
    ): List<SafariQuestion> {
        val sentences = if (language == AppLanguage.NEPALI) {
            when (gradeLevel) {
                GradeLevel.CLASS_1 -> nepaliClass1Sentences
                GradeLevel.BRIDGE_TO_CLASS_2 -> nepaliBridgeSentences
                GradeLevel.CLASS_2 -> nepaliClass2Sentences
            }
        } else {
            when (gradeLevel) {
                GradeLevel.CLASS_1 -> class1Sentences
                GradeLevel.BRIDGE_TO_CLASS_2 -> bridgeSentences
                GradeLevel.CLASS_2 -> class2Sentences
            }
        }.shuffled(random)

        val sightWords = if (language == AppLanguage.NEPALI) {
            when (gradeLevel) {
                GradeLevel.CLASS_1 -> nepaliClass1SightWords
                else -> nepaliClass2SightWords
            }
        } else {
            when (gradeLevel) {
                GradeLevel.CLASS_1 -> class1SightWords
                else -> class2SightWords
            }
        }.shuffled(random)

        val result = mutableListOf<SafariQuestion>()
        var sentenceIdx = 0
        var sightIdx = 0

        for (i in 0 until QUESTIONS_PER_ROUND) {
            if (i % 2 == 0) {
                val entry = sentences[sentenceIdx % sentences.size]
                sentenceIdx++
                var scrambled = entry.words.shuffled(random)
                if (scrambled == entry.words && entry.words.size > 1) {
                    scrambled = entry.words.reversed()
                }
                result += SafariQuestion.SentenceBuilder(
                    orderedWords = entry.words,
                    scrambledWords = scrambled,
                    fullSentence = entry.words.joinToString(" "),
                    spokenPrompt = if (language == AppLanguage.NEPALI) {
                        "शब्दहरू मिलाएर वाक्य बनाउनुहोस्: ${entry.words.joinToString(" ")}"
                    } else {
                        "Put the jungle leaves in order: ${entry.words.joinToString(" ")}"
                    },
                    hintText = if (language == AppLanguage.NEPALI) {
                        "पहिलो शब्द '${entry.words.first()}' बाट सुरु गर्नुहोस्।"
                    } else {
                        "Start with the capital word '${entry.words.first()}'."
                    }
                )
            } else {
                val target = sightWords[sightIdx % sightWords.size]
                sightIdx++
                val distractors = sightWords
                    .filter { it.word != target.word }
                    .shuffled(random)
                    .take(3)
                    .map { it.word }
                val options = (distractors + target.word).shuffled(random)
                result += SafariQuestion.SightWordCatch(
                    targetWord = target.word,
                    options = options,
                    contextSentence = target.sentence,
                    spokenPrompt = if (language == AppLanguage.NEPALI) {
                        "यो शब्द चिन्नुहोस्: ${target.word}। ${target.sentence}"
                    } else {
                        "Tap the sight word: ${target.word}. ${target.sentence}"
                    },
                    hintText = if (language == AppLanguage.NEPALI) {
                        "ध्यान दिएर सुन्नुहोस्: '${target.word.first()}' अक्षरबाट सुरु हुन्छ।"
                    } else {
                        "Listen closely: starts with '${target.word.first().uppercaseChar()}'."
                    }
                )
            }
        }
        return result
    }

    private fun buildNumberOptions(
        correct: Int,
        minVal: Int,
        maxVal: Int,
        random: Random
    ): List<Int> {
        val options = linkedSetOf(correct)
        val offsets = listOf(-10, -3, -2, -1, 1, 2, 3, 10, -4, 4, 5, -5)
        var attempts = 0
        while (options.size < 4 && attempts < 40) {
            attempts++
            val delta = offsets[random.nextInt(offsets.size)]
            val candidate = correct + delta
            if (candidate in minVal..maxVal && candidate != correct) {
                options += candidate
            }
        }
        var fallback = minVal
        while (options.size < 4) {
            if (fallback != correct) options += fallback
            fallback++
        }
        return options.toList().shuffled(random)
    }

    private data class PhonicsEntry(
        val word: String,
        val parts: List<String>,
        val category: String,
        val clue: String
    )

    private data class SentenceEntry(val words: List<String>)
    private data class SightWordEntry(val word: String, val sentence: String)

    private val nepaliClass1Words = listOf(
        PhonicsEntry("कमल", listOf("क", "म", "ल"), "फूल", "पोखरीमा फुल्ने सुन्दर फूल।"),
        PhonicsEntry("घर", listOf("घ", "र"), "ठाउँ", "हामी परिवारसँग बस्ने ठाउँ।"),
        PhonicsEntry("फल", listOf("फ", "ल"), "खाना", "रूखमा फल्ने मीठो खानेकुरा।"),
        PhonicsEntry("कलम", listOf("क", "ल", "म"), "पढाइ", "लेख्न प्रयोग गरिने सामान।"),
        PhonicsEntry("सडक", listOf("स", "ड", "क"), "बाटो", "गाडी गुड्ने फराकिलो बाटो।"),
        PhonicsEntry("नहर", listOf("न", "ह", "र"), "पानी", "खेतमा पानी लैजाने कुलो।"),
        PhonicsEntry("चरा", listOf("च", "रा"), "पक्षी", "आकाशमा पखेटा फैलाएर उड्ने।"),
        PhonicsEntry("आमा", listOf("आ", "मा"), "परिवार", "हामीलाई धेरै माया गर्ने।"),
        PhonicsEntry("तारा", listOf("ता", "रा"), "आकाश", "राती आकाशमा चम्किन्छ।"),
        PhonicsEntry("पानी", listOf("पा", "नी"), "प्रकृति", "तिर्खा लाग्दा पिइन्छ।")
    )

    private val nepaliBridgeWords = listOf(
        PhonicsEntry("कमल", listOf("क", "म", "ल"), "फूल", "पोखरीमा फुल्ने सुन्दर फूल।"),
        PhonicsEntry("किताब", listOf("कि", "ता", "ब"), "पढाइ", "हामी कथा र पाठ पढ्छौँ।"),
        PhonicsEntry("माछा", listOf("मा", "छा"), "जलचर", "पानीमा पौडी खेल्छ।"),
        PhonicsEntry("फूल", listOf("फू", "ल"), "प्रकृति", "बगैँचामा रङ्गीचङ्गी फुल्छ।"),
        PhonicsEntry("बाघ", listOf("बा", "घ"), "जनावर", "जङ्गलको बलियो पाटे जनावर।"),
        PhonicsEntry("हात्ती", listOf("हा", "त्ती"), "जनावर", "लामो सुँड भएको ठूलो जनावर।"),
        PhonicsEntry("रूख", listOf("रू", "ख"), "प्रकृति", "हरियो पात र छाया दिन्छ।"),
        PhonicsEntry("बिहान", listOf("बि", "हा", "न"), "समय", "घाम उदाउने रमाइलो समय।"),
        PhonicsEntry("बादल", listOf("बा", "द", "ल"), "आकाश", "आकाशमा सेतो रङमा तैरन्छ।"),
        PhonicsEntry("साथी", listOf("सा", "थी"), "सम्बन्ध", "सँगसँगै खेल्ने र पढ्ने।")
    )

    private val nepaliClass2Words = listOf(
        PhonicsEntry("विद्यालय", listOf("वि", "द्या", "ल", "य"), "पढाइ", "हामी अक्षर र ज्ञान सिक्न जाने ठाउँ।"),
        PhonicsEntry("इन्द्रेणी", listOf("इ", "न्द्रे", "णी"), "आकाश", "पानी परेपछि देखिने सात रङ।"),
        PhonicsEntry("पुतली", listOf("पु", "त", "ली"), "कीरा", "फूलमाथि उड्ने रङ्गीचङ्गी।"),
        PhonicsEntry("चन्द्रमा", listOf("च", "न्द्र", "मा"), "आकाश", "राती उज्यालो छर्ने।"),
        PhonicsEntry("सफारी", listOf("स", "फा", "री"), "यात्रा", "जङ्गल घुम्ने रमाइलो यात्रा।"),
        PhonicsEntry("किताब", listOf("कि", "ता", "ब"), "पढाइ", "आरवले सधैँ पढ्ने पुस्तक।"),
        PhonicsEntry("सूर्योदय", listOf("सू", "र्यो", "द", "य"), "प्रकृति", "बिहान घाम उदाउने बेला।"),
        PhonicsEntry("मिहिनेत", listOf("मि", "हि", "ने", "त"), "बानी", "मन लगाएर काम गर्नु।"),
        PhonicsEntry("खुसी", listOf("खु", "सी"), "भावना", "तारा जित्दा लाग्ने रमाइलो।"),
        PhonicsEntry("सपना", listOf("स", "प", "ना"), "भावना", "राती निदाउँदा देखिने।")
    )

    private val nepaliClass1Sentences = listOf(
        SentenceEntry(listOf("मेरो", "नाम", "आरव", "हो।")),
        SentenceEntry(listOf("आँप", "धेरै", "मीठो", "छ।")),
        SentenceEntry(listOf("चरा", "आकाशमा", "उड्छ।")),
        SentenceEntry(listOf("यो", "मेरो", "किताब", "हो।")),
        SentenceEntry(listOf("हामी", "खुसी", "छौँ।")),
        SentenceEntry(listOf("बिहान", "घाम", "लाग्छ।")),
        SentenceEntry(listOf("फूल", "रातो", "र", "सुन्दर", "छ।")),
        SentenceEntry(listOf("म", "कथा", "पढ्छु।"))
    )

    private val nepaliBridgeSentences = listOf(
        SentenceEntry(listOf("आरव", "कक्षा", "२", "मा", "जाँदै", "छ।")),
        SentenceEntry(listOf("हरियो", "पात", "रूखमा", "झुल्छ।")),
        SentenceEntry(listOf("पिप्पा", "हात्ती", "नदीमा", "खेल्छ।")),
        SentenceEntry(listOf("म", "सधैँ", "गणित", "अभ्यास", "गर्छु।")),
        SentenceEntry(listOf("हामी", "मिलेर", "नयाँ", "शब्द", "सिक्छौँ।")),
        SentenceEntry(listOf("सुन्दर", "पुतली", "फूलमाथि", "उड्छ।")),
        SentenceEntry(listOf("सफारी", "साथीहरू", "धेरै", "रमाइला", "छन्।")),
        SentenceEntry(listOf("सधैँ", "खुसी", "भएर", "अगाडि", "बढौँ।"))
    )

    private val nepaliClass2Sentences = listOf(
        SentenceEntry(listOf("मेहनती", "आरव", "हरेक", "दिन", "नयाँ", "कुरा", "सिक्छ।")),
        SentenceEntry(listOf("बिहान", "घाम", "उदाएपछि", "चराहरू", "गीत", "गाउँछन्।")),
        SentenceEntry(listOf("हामीले", "कक्षा", "२", "को", "गुणा", "पनि", "सिक्यौँ।")),
        SentenceEntry(listOf("जङ्गलको", "हरियालीले", "सबैको", "मन", "खुसी", "पार्छ।")),
        SentenceEntry(listOf("असल", "साथीहरू", "एकअर्कालाई", "सधैँ", "मद्दत", "गर्छन्।")),
        SentenceEntry(listOf("पुस्तक", "पढ्दा", "हाम्रो", "ज्ञान", "र", "कल्पना", "बढ्छ।")),
        SentenceEntry(listOf("साना", "बाँदरहरू", "लहरामा", "झुण्डिएर", "रमाइलो", "गर्छन्।")),
        SentenceEntry(listOf("निरन्तर", "अभ्यासले", "हामीलाई", "सफल", "बनाउँछ।"))
    )

    private val nepaliClass1SightWords = listOf(
        SightWordEntry("साथी", "लियो सिंह आरवको प्यारो साथी हो।"),
        SightWordEntry("खुसी", "तारा पाउँदा हामी खुसी हुन्छौँ।"),
        SightWordEntry("मीठो", "पहेँलो आँप धेरै मीठो हुन्छ।"),
        SightWordEntry("बिहान", "बिहान सूर्य पूर्वबाट उदाउँछ।"),
        SightWordEntry("राम्रो", "राम्रो बानीले सबैलाई खुसी बनाउँछ।"),
        SightWordEntry("सबै", "सबै जना सँगै मिलेर खेलौँ।"),
        SightWordEntry("यहाँ", "आउनुहोस्, यहाँ रमाइलो खेल छ।"),
        SightWordEntry("मेरो", "मेरो नाम आरव यादव हो।")
    )

    private val nepaliClass2SightWords = listOf(
        SightWordEntry("सधैँ", "हामीले सधैँ मिहिनेत गरेर पढ्नुपर्छ।"),
        SightWordEntry("किनभने", "आरव खुसी छ किनभने ऊ कक्षा २ जाँदैछ।"),
        SightWordEntry("वरिपरि", "रूखको वरिपरि रङ्गीचङ्गी फूलहरू छन्।"),
        SightWordEntry("मिहिनेत", "मिहिनेत गरेपछि सफलता पक्कै मिल्छ।"),
        SightWordEntry("पहिले", "खेल्नुभन्दा पहिले गृहकार्य गरौँ।"),
        SightWordEntry("सँगै", "हामी सबै सँगै सफारी घुम्न जाऔँ।"),
        SightWordEntry("फरक", "हरेक खेलमा फरक रमाइलो हुन्छ।"),
        SightWordEntry("अद्भुत", "आजको सफारी यात्रा अद्भुत रह्यो!")
    )

    private val class1PhonicsBank = listOf(
        PhonicsEntry("cat", listOf("c", "a", "t"), "Animal", "A furry pet that says meow."),
        PhonicsEntry("dog", listOf("d", "o", "g"), "Animal", "A playful puppy that wags its tail."),
        PhonicsEntry("sun", listOf("s", "u", "n"), "Nature", "It shines bright yellow in the sky."),
        PhonicsEntry("hat", listOf("h", "a", "t"), "Clothes", "You wear it on your head in the sun."),
        PhonicsEntry("pig", listOf("p", "i", "g"), "Animal", "A pink farm animal that says oink."),
        PhonicsEntry("bus", listOf("b", "u", "s"), "Travel", "A big yellow ride to school."),
        PhonicsEntry("fox", listOf("f", "o", "x"), "Animal", "A clever forest animal with a bushy tail."),
        PhonicsEntry("cup", listOf("c", "u", "p"), "Kitchen", "You drink juice or water from it."),
        PhonicsEntry("bed", listOf("b", "e", "d"), "Home", "Cozy place where you sleep at night."),
        PhonicsEntry("map", listOf("m", "a", "p"), "Safari", "Shows explorers which trail to follow."),
        PhonicsEntry("frog", listOf("f", "r", "o", "g"), "Animal", "Green pond jumper that says ribbit."),
        PhonicsEntry("star", listOf("s", "t", "a", "r"), "Space", "Twinkles high in the night sky."),
        PhonicsEntry("crab", listOf("c", "r", "a", "b"), "Ocean", "Walks sideways on the sandy beach."),
        PhonicsEntry("drum", listOf("d", "r", "u", "m"), "Music", "Tap it to make a happy beat."),
        PhonicsEntry("ship", listOf("sh", "i", "p"), "Travel", "Sails across the blue ocean waves."),
        PhonicsEntry("fish", listOf("f", "i", "sh"), "Ocean", "Swims underwater with shiny fins.")
    )

    private val class2PhonicsBank = listOf(
        PhonicsEntry("train", listOf("t", "r", "ai", "n"), "Travel", "Rides on tracks and goes choo-choo."),
        PhonicsEntry("sheep", listOf("sh", "ee", "p"), "Animal", "Fluffy farm animal with soft wool."),
        PhonicsEntry("snail", listOf("s", "n", "ai", "l"), "Nature", "Carries a spiral shell very slowly."),
        PhonicsEntry("cloud", listOf("c", "l", "ou", "d"), "Sky", "Floats softly like white cotton above."),
        PhonicsEntry("beach", listOf("b", "ea", "ch"), "Nature", "Warm sandy shore beside the sea."),
        PhonicsEntry("whale", listOf("wh", "a", "le"), "Ocean", "Giant ocean swimmer that spouts water."),
        PhonicsEntry("plant", listOf("p", "l", "a", "n", "t"), "Nature", "Grows green leaves from a tiny seed."),
        PhonicsEntry("green", listOf("g", "r", "ee", "n"), "Color", "The color of tall jungle palm leaves."),
        PhonicsEntry("queen", listOf("q", "u", "ee", "n"), "Story", "Wears a golden crown in a castle."),
        PhonicsEntry("boat", listOf("b", "oa", "t"), "Travel", "Floats gently on the jungle river."),
        PhonicsEntry("bright", listOf("b", "r", "igh", "t"), "Sky", "Shining with lots of warm sunshine."),
        PhonicsEntry("splash", listOf("s", "p", "l", "a", "sh"), "Water", "Sound when an elephant jumps in water."),
        PhonicsEntry("stone", listOf("s", "t", "o", "ne"), "Nature", "A smooth rock across the river."),
        PhonicsEntry("chair", listOf("ch", "ai", "r"), "Home", "You sit on it at your reading desk."),
        PhonicsEntry("thumb", listOf("th", "u", "m", "b"), "Body", "The short helper finger on your hand."),
        PhonicsEntry("smile", listOf("s", "m", "i", "le"), "Feeling", "A happy grin when you earn a star.")
    )

    private val class1Sentences = listOf(
        SentenceEntry(listOf("Aarav", "loves", "to", "read.")),
        SentenceEntry(listOf("The", "red", "frog", "can", "jump.")),
        SentenceEntry(listOf("My", "dog", "likes", "to", "run.")),
        SentenceEntry(listOf("We", "see", "the", "warm", "sun.")),
        SentenceEntry(listOf("Two", "birds", "sit", "on", "trees.")),
        SentenceEntry(listOf("I", "play", "with", "my", "ball.")),
        SentenceEntry(listOf("She", "has", "a", "yellow", "hat.")),
        SentenceEntry(listOf("Leo", "cub", "loves", "sweet", "mangoes."))
    )

    private val bridgeSentences = listOf(
        SentenceEntry(listOf("Aarav", "is", "getting", "ready", "for", "Class", "2.")),
        SentenceEntry(listOf("The", "bright", "toucan", "sings", "in", "trees.")),
        SentenceEntry(listOf("Pippa", "splashes", "in", "cool", "river", "water.")),
        SentenceEntry(listOf("We", "always", "count", "our", "golden", "stars.")),
        SentenceEntry(listOf("Little", "monkeys", "swing", "on", "green", "vines.")),
        SentenceEntry(listOf("My", "friend", "helps", "me", "solve", "puzzles.")),
        SentenceEntry(listOf("Because", "we", "practiced", "we", "feel", "proud.")),
        SentenceEntry(listOf("Every", "day", "brings", "new", "safari", "adventures."))
    )

    private val class2Sentences = listOf(
        SentenceEntry(listOf("The", "colorful", "toucan", "sings", "every", "morning.")),
        SentenceEntry(listOf("Always", "wash", "your", "hands", "before", "lunch.")),
        SentenceEntry(listOf("My", "best", "friend", "climbs", "tall", "trees.")),
        SentenceEntry(listOf("The", "friendly", "elephant", "splashes", "cool", "water.")),
        SentenceEntry(listOf("Little", "monkeys", "swing", "through", "green", "vines.")),
        SentenceEntry(listOf("Because", "it", "rained", "we", "saw", "rainbows.")),
        SentenceEntry(listOf("Please", "bring", "your", "favorite", "book", "today.")),
        SentenceEntry(listOf("Explorers", "counted", "twenty", "golden", "jungle", "stars."))
    )

    private val class1SightWords = listOf(
        SightWordEntry("because", "Aarav smiled because it was sunny."),
        SightWordEntry("little", "A little frog hopped on a leaf."),
        SightWordEntry("where", "Where is the yellow mango hiding?"),
        SightWordEntry("there", "Look over there by the palm tree!"),
        SightWordEntry("could", "Leo could jump over the log."),
        SightWordEntry("under", "The turtle rested under a shade leaf."),
        SightWordEntry("after", "We cheer after finishing our puzzle."),
        SightWordEntry("every", "Every explorer earns shiny stars.")
    )

    private val class2SightWords = listOf(
        SightWordEntry("always", "Always look closely before you leap."),
        SightWordEntry("around", "Butterflies fluttered around the flowers."),
        SightWordEntry("through", "We walked through the sunny jungle trail."),
        SightWordEntry("together", "Friends learn better when working together."),
        SightWordEntry("enough", "We picked enough mangoes for everyone."),
        SightWordEntry("different", "Each safari animal has a different song."),
        SightWordEntry("thought", "Pippa thought about the clever riddle."),
        SightWordEntry("wonderful", "What a wonderful day to learn new words!")
    )
}
