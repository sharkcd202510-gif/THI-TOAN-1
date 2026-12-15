package com.example.domain

import kotlin.random.Random

object QuestionGenerator {

    fun generateExam(random: Random = Random.Default): List<MathQuestion> {
        val questions = listOf(
            generateMentalMathSingle(random),
            generateMentalMathTwoStep(random),
            generateOperatorFill(random),
            generateMissingInEquation(random),
            generateBalanceEquation(random),
            generateCompareSign(random),
            generateSortOrExtreme(random),
            generateArrowChain(random),
            generateTrueFalse(random),
            generateEquationBuilder(random),
            generateMentalMathChoice(random),
            generateWordProblem(random)
        )
        return questions.shuffled(random).mapIndexed { index, q ->
            assignId(q, "exam_${index + 1}_${random.nextInt(10000)}")
        }
    }

    fun generateTopicPractice(
        topic: PracticeTopic,
        count: Int = 8,
        random: Random = Random.Default
    ): List<MathQuestion> {
        val list = (0 until count).map { idx ->
            val q = when (topic) {
                PracticeTopic.MENTAL_MATH -> when (idx % 4) {
                    0 -> generateMentalMathSingle(random)
                    1 -> generateMentalMathTwoStep(random)
                    2 -> generateMentalMathChoice(random)
                    else -> generateOperatorFill(random)
                }
                PracticeTopic.MISSING_NUMBER -> when (idx % 4) {
                    0 -> generateMissingInEquation(random)
                    1 -> generateBalanceEquation(random)
                    2 -> generateBetweenNumber(random)
                    else -> generateEquationBuilder(random)
                }
                PracticeTopic.COMPARE -> when (idx % 3) {
                    0 -> generateCompareSign(random)
                    1 -> generateExtremeChoice(random)
                    else -> generateSortNumbers(random)
                }
                PracticeTopic.TRUE_FALSE -> generateTrueFalse(random)
                PracticeTopic.ARROW_CHAIN -> generateArrowChain(random)
                PracticeTopic.WORD_PROBLEM -> generateWordProblem(random)
            }
            assignId(q, "topic_${topic.name}_${idx}_${random.nextInt(10000)}")
        }
        return list
    }

    private fun assignId(q: MathQuestion, id: String): MathQuestion = when (q) {
        is MathQuestion.MultipleChoice -> q.copy(id = id)
        is MathQuestion.NumberFill -> q.copy(id = id)
        is MathQuestion.ArrowChain -> q.copy(id = id)
        is MathQuestion.SortNumbers -> q.copy(id = id)
        is MathQuestion.CompareSign -> q.copy(id = id)
        is MathQuestion.OperatorFill -> q.copy(id = id)
        is MathQuestion.TrueFalse -> q.copy(id = id)
        is MathQuestion.EquationBuilder -> q.copy(id = id)
    }

    // 1. Tính nhẩm 1 phép tính (điền số)
    fun generateMentalMathSingle(random: Random = Random.Default): MathQuestion.NumberFill {
        val isAdd = random.nextBoolean()
        val a: Int
        val b: Int
        val ans: Int
        val op: String
        if (isAdd) {
            ans = random.nextInt(2, 11) // 2..10
            a = random.nextInt(1, ans)
            b = ans - a
            op = "+"
        } else {
            a = random.nextInt(2, 11)
            b = random.nextInt(1, a + 1)
            ans = a - b
            op = "-"
        }
        return MathQuestion.NumberFill(
            id = "",
            topic = PracticeTopic.MENTAL_MATH,
            prompt = "Tính nhẩm kết quả:",
            tokens = listOf(
                EquationToken.Text("$a $op $b ="),
                EquationToken.Blank(0)
            ),
            acceptedNumbers = setOf(ans),
            sampleCorrectDisplay = ans.toString()
        )
    }

    // 2. Tính nhẩm 2 phép tính liên tiếp (kết quả và bước trung gian trong 0..10)
    fun generateMentalMathTwoStep(random: Random = Random.Default): MathQuestion.NumberFill {
        while (true) {
            val a = random.nextInt(2, 10)
            val op1Add = random.nextBoolean()
            val b = if (op1Add) random.nextInt(1, 11 - a) else random.nextInt(1, a + 1)
            val mid = if (op1Add) a + b else a - b
            if (mid !in 0..10) continue

            val op2Add = if (mid <= 2) true else if (mid >= 9) false else random.nextBoolean()
            val c = if (op2Add) {
                if (10 - mid < 1) continue
                random.nextInt(1, 11 - mid)
            } else {
                if (mid < 1) continue
                random.nextInt(1, mid + 1)
            }
            val ans = if (op2Add) mid + c else mid - c
            if (ans !in 0..10) continue

            val s1 = if (op1Add) "+" else "-"
            val s2 = if (op2Add) "+" else "-"
            return MathQuestion.NumberFill(
                id = "",
                topic = PracticeTopic.MENTAL_MATH,
                prompt = "Tính giá trị biểu thức:",
                tokens = listOf(
                    EquationToken.Text("$a $s1 $b $s2 $c ="),
                    EquationToken.Blank(0)
                ),
                acceptedNumbers = setOf(ans),
                sampleCorrectDisplay = ans.toString()
            )
        }
    }

    // Trắc nghiệm tính nhẩm (4 thẻ A, B, C, D)
    fun generateMentalMathChoice(random: Random = Random.Default): MathQuestion.MultipleChoice {
        val base = generateMentalMathTwoStep(random)
        val ans = base.acceptedNumbers.first()
        val expr = (base.tokens.first() as EquationToken.Text).value + " ?"
        val (options, correctIdx) = buildFourNumberOptions(ans, random)
        return MathQuestion.MultipleChoice(
            id = "",
            topic = PracticeTopic.MENTAL_MATH,
            prompt = "Chọn đáp án đúng:",
            expressionText = expr,
            options = options,
            correctIndex = correctIdx
        )
    }

    // 3. Điền dấu + hoặc -
    fun generateOperatorFill(random: Random = Random.Default): MathQuestion.OperatorFill {
        val isAdd = random.nextBoolean()
        return if (isAdd) {
            val res = random.nextInt(2, 11)
            val left = random.nextInt(1, res)
            val right = res - left // >= 1 so '+' != '-'
            MathQuestion.OperatorFill(
                id = "",
                leftNum = left,
                rightNum = right,
                resultNum = res,
                correctOp = "+"
            )
        } else {
            val left = random.nextInt(2, 11)
            val right = random.nextInt(1, left + 1) // >= 1
            val res = left - right
            MathQuestion.OperatorFill(
                id = "",
                leftNum = left,
                rightNum = right,
                resultNum = res,
                correctOp = "-"
            )
        }
    }

    // 4. Tìm số còn thiếu trong phép tính (... + 7 = 10, 9 - ... = 4)
    fun generateMissingInEquation(random: Random = Random.Default): MathQuestion.NumberFill {
        val variant = random.nextInt(4)
        return when (variant) {
            0 -> { // [ ] + b = c
                val c = random.nextInt(2, 11)
                val b = random.nextInt(1, c)
                val a = c - b
                MathQuestion.NumberFill(
                    id = "",
                    topic = PracticeTopic.MISSING_NUMBER,
                    prompt = "Tìm số bí ẩn:",
                    tokens = listOf(EquationToken.Blank(0), EquationToken.Text("+ $b = $c")),
                    acceptedNumbers = setOf(a),
                    sampleCorrectDisplay = a.toString()
                )
            }
            1 -> { // a + [ ] = c
                val c = random.nextInt(2, 11)
                val a = random.nextInt(1, c)
                val b = c - a
                MathQuestion.NumberFill(
                    id = "",
                    topic = PracticeTopic.MISSING_NUMBER,
                    prompt = "Tìm số bí ẩn:",
                    tokens = listOf(EquationToken.Text("$a +"), EquationToken.Blank(0), EquationToken.Text("= $c")),
                    acceptedNumbers = setOf(b),
                    sampleCorrectDisplay = b.toString()
                )
            }
            2 -> { // [ ] - b = c
                val a = random.nextInt(2, 11)
                val b = random.nextInt(1, a + 1)
                val c = a - b
                MathQuestion.NumberFill(
                    id = "",
                    topic = PracticeTopic.MISSING_NUMBER,
                    prompt = "Tìm số bí ẩn:",
                    tokens = listOf(EquationToken.Blank(0), EquationToken.Text("- $b = $c")),
                    acceptedNumbers = setOf(a),
                    sampleCorrectDisplay = a.toString()
                )
            }
            else -> { // a - [ ] = c
                val a = random.nextInt(2, 11)
                val b = random.nextInt(1, a + 1)
                val c = a - b
                MathQuestion.NumberFill(
                    id = "",
                    topic = PracticeTopic.MISSING_NUMBER,
                    prompt = "Tìm số bí ẩn:",
                    tokens = listOf(EquationToken.Text("$a -"), EquationToken.Blank(0), EquationToken.Text("= $c")),
                    acceptedNumbers = setOf(b),
                    sampleCorrectDisplay = b.toString()
                )
            }
        }
    }

    // 5. Cân bằng hai vế (6 + 2 = ... + 1)
    fun generateBalanceEquation(random: Random = Random.Default): MathQuestion.NumberFill {
        while (true) {
            val target = random.nextInt(2, 11) // 2..10
            val leftAdd = if (target >= 10) true else random.nextBoolean()
            val leftExpr: String
            if (leftAdd) {
                val a = random.nextInt(1, target)
                val b = target - a
                leftExpr = "$a + $b"
            } else {
                val a = random.nextInt(target + 1, 11)
                val b = a - target
                leftExpr = "$a - $b"
            }

            val rightAdd = random.nextBoolean()
            if (rightAdd) {
                val d = random.nextInt(1, target)
                val missing = target - d
                val tokens = if (random.nextBoolean()) {
                    listOf(
                        EquationToken.Text("$leftExpr ="),
                        EquationToken.Blank(0),
                        EquationToken.Text("+ $d")
                    )
                } else {
                    listOf(
                        EquationToken.Text("$leftExpr = $d +"),
                        EquationToken.Blank(0)
                    )
                }
                return MathQuestion.NumberFill(
                    id = "",
                    topic = PracticeTopic.MISSING_NUMBER,
                    prompt = "Điền số để hai vế bằng nhau:",
                    tokens = tokens,
                    acceptedNumbers = setOf(missing),
                    sampleCorrectDisplay = missing.toString()
                )
            } else {
                val c = random.nextInt(target, 11)
                val missing = c - target
                return MathQuestion.NumberFill(
                    id = "",
                    topic = PracticeTopic.MISSING_NUMBER,
                    prompt = "Điền số để hai vế bằng nhau:",
                    tokens = listOf(
                        EquationToken.Text("$leftExpr = $c -"),
                        EquationToken.Blank(0)
                    ),
                    acceptedNumbers = setOf(missing),
                    sampleCorrectDisplay = missing.toString()
                )
            }
        }
    }

    // 6. Số nằm giữa hai số (7 > ... > 3 hoặc 2 < ... < 6)
    fun generateBetweenNumber(random: Random = Random.Default): MathQuestion.NumberFill {
        val low = random.nextInt(0, 7) // 0..6
        val gap = random.nextInt(2, minOf(5, 10 - low + 1)) // gap 2..4 so at least 1 valid number
        val high = low + gap
        val valid = ((low + 1) until high).toSet()
        val displaySamples = valid.sorted().joinToString(" hoặc ")
        val descending = random.nextBoolean()
        val tokens = if (descending) {
            listOf(
                EquationToken.Text("$high >"),
                EquationToken.Blank(0),
                EquationToken.Text("> $low")
            )
        } else {
            listOf(
                EquationToken.Text("$low <"),
                EquationToken.Blank(0),
                EquationToken.Text("< $high")
            )
        }
        return MathQuestion.NumberFill(
            id = "",
            topic = PracticeTopic.MISSING_NUMBER,
            prompt = "Điền một số thích hợp vào ô trống:",
            tokens = tokens,
            acceptedNumbers = valid,
            sampleCorrectDisplay = displaySamples
        )
    }

    // 7. Điền dấu >, <, = giữa số và biểu thức (hoặc hai biểu thức)
    fun generateCompareSign(random: Random = Random.Default): MathQuestion.CompareSign {
        val (leftText, leftVal) = randomExprOrNum(random, forceExpr = true)
        val (rightText, rightVal) = randomExprOrNum(random, forceExpr = random.nextBoolean())
        val sign = when {
            leftVal > rightVal -> ">"
            leftVal < rightVal -> "<"
            else -> "="
        }
        return MathQuestion.CompareSign(
            id = "",
            leftText = leftText,
            rightText = rightText,
            correctSign = sign
        )
    }

    private fun randomExprOrNum(random: Random, forceExpr: Boolean): Pair<String, Int> {
        if (!forceExpr) {
            val n = random.nextInt(0, 11)
            return n.toString() to n
        }
        return if (random.nextBoolean()) {
            val sum = random.nextInt(1, 11)
            val a = random.nextInt(0, sum + 1)
            val b = sum - a
            "$a + $b" to sum
        } else {
            val a = random.nextInt(1, 11)
            val b = random.nextInt(0, a + 1)
            "$a - $b" to (a - b)
        }
    }

    private fun generateSortOrExtreme(random: Random): MathQuestion =
        if (random.nextBoolean()) generateSortNumbers(random) else generateExtremeChoice(random)

    // 8a. Tìm số bé nhất / lớn nhất (4 thẻ A, B, C, D)
    fun generateExtremeChoice(random: Random = Random.Default): MathQuestion.MultipleChoice {
        val nums = (0..10).shuffled(random).take(4)
        val findLargest = random.nextBoolean()
        val target = if (findLargest) nums.max() else nums.min()
        val correctIndex = nums.indexOf(target)
        val prompt = if (findLargest) "Số nào LỚN NHẤT?" else "Số nào BÉ NHẤT?"
        return MathQuestion.MultipleChoice(
            id = "",
            topic = PracticeTopic.COMPARE,
            prompt = prompt,
            options = nums.map { it.toString() },
            correctIndex = correctIndex
        )
    }

    // 8b. Sắp xếp dãy số tăng dần / giảm dần
    fun generateSortNumbers(random: Random = Random.Default): MathQuestion.SortNumbers {
        val nums = (0..10).shuffled(random).take(4)
        val ascending = random.nextBoolean()
        val expected = if (ascending) nums.sorted() else nums.sortedDescending()
        val prompt = if (ascending) {
            "Sắp xếp theo thứ tự TĂNG DẦN (bé → lớn):"
        } else {
            "Sắp xếp theo thứ tự GIẢM DẦN (lớn → bé):"
        }
        return MathQuestion.SortNumbers(
            id = "",
            prompt = prompt,
            givenNumbers = nums,
            ascending = ascending,
            expectedOrder = expected
        )
    }

    // 9. Chuỗi số theo mũi tên: 5 -> +2 -> [ ] -> +3 -> [ ] -> -4 -> [ ]
    fun generateArrowChain(random: Random = Random.Default): MathQuestion.ArrowChain {
        while (true) {
            val start = random.nextInt(1, 9)
            var current = start
            val steps = mutableListOf<ArrowStep>()
            var valid = true
            for (i in 0 until 3) {
                val canAdd = current <= 8
                val canSub = current >= 2
                val add = when {
                    canAdd && canSub -> random.nextBoolean()
                    canAdd -> true
                    canSub -> false
                    else -> {
                        valid = false
                        break
                    }
                }
                val delta = if (add) {
                    val maxDelta = minOf(5, 10 - current)
                    if (maxDelta < 1) {
                        valid = false; break
                    }
                    random.nextInt(1, maxDelta + 1)
                } else {
                    val maxDelta = minOf(5, current)
                    if (maxDelta < 1) {
                        valid = false; break
                    }
                    random.nextInt(1, maxDelta + 1)
                }
                current = if (add) current + delta else current - delta
                val label = if (add) "+$delta" else "-$delta"
                steps.add(ArrowStep(opLabel = label, expectedValue = current))
            }
            if (valid && steps.size == 3) {
                return MathQuestion.ArrowChain(
                    id = "",
                    startValue = start,
                    steps = steps
                )
            }
        }
    }

    // 10. Mệnh đề Đúng / Sai
    fun generateTrueFalse(random: Random = Random.Default): MathQuestion.TrueFalse {
        val shouldBeTrue = random.nextBoolean()
        val useComparison = random.nextInt(3) == 0

        if (useComparison) {
            val a = random.nextInt(1, 8)
            val b = random.nextInt(1, 11 - a)
            val sum = a + b
            val target = random.nextInt(1, 11)
            val sign = listOf(">", "<", "=").random(random)
            val actual = when (sign) {
                ">" -> sum > target
                "<" -> sum < target
                else -> sum == target
            }
            // Adjust target or sign if needed, or just trust actual boolean!
            return MathQuestion.TrueFalse(
                id = "",
                statement = "$a + $b $sign $target",
                isStatementTrue = actual
            )
        } else {
            val isAdd = random.nextBoolean()
            val a: Int
            val b: Int
            val correctRes: Int
            val op: String
            if (isAdd) {
                correctRes = random.nextInt(2, 11)
                a = random.nextInt(1, correctRes)
                b = correctRes - a
                op = "+"
            } else {
                a = random.nextInt(2, 11)
                b = random.nextInt(1, a + 1)
                correctRes = a - b
                op = "-"
            }
            val shownRes = if (shouldBeTrue) {
                correctRes
            } else {
                val offset = listOf(-2, -1, 1, 2)
                    .map { correctRes + it }
                    .filter { it in 0..10 && it != correctRes }
                    .random(random)
                offset
            }
            return MathQuestion.TrueFalse(
                id = "",
                statement = "$a $op $b = $shownRes",
                isStatementTrue = (shownRes == correctRes)
            )
        }
    }

    // 11. Lập phép tính đúng từ 3 số cho trước (3, 6, 9)
    fun generateEquationBuilder(random: Random = Random.Default): MathQuestion.EquationBuilder {
        while (true) {
            val c = random.nextInt(3, 11)
            val a = random.nextInt(1, c)
            val b = c - a
            if (a != b && b != c && a != c) {
                val nums = listOf(a, b, c).shuffled(random)
                return MathQuestion.EquationBuilder(
                    id = "",
                    givenNumbers = nums,
                    sampleEquation = "$a + $b = $c"
                )
            }
        }
    }

    // 12. Toán có lời văn ngắn gọn
    private data class WordTemplate(
        val isAddition: Boolean,
        val emoji: String,
        val buildStory: (Int, Int) -> String
    )

    private val wordTemplates = listOf(
        WordTemplate(true, "🍎") { a, b ->
            "Lan có $a quả táo. Mẹ cho Lan thêm $b quả táo nữa. Hỏi Lan có tất cả bao nhiêu quả táo?"
        },
        WordTemplate(false, "🐦") { a, b ->
            "Trên cành cây có $a con chim đang đậu. Có $b con chim bay đi. Hỏi trên cành còn lại mấy con chim?"
        },
        WordTemplate(true, "🌸") { a, b ->
            "Tổ Một hái được $a bông hoa, Tổ Hai hái được $b bông hoa. Hỏi cả hai tổ có tất cả bao nhiêu bông hoa?"
        },
        WordTemplate(false, "🎈") { a, b ->
            "An cầm $a quả bóng bay. Chẳng may bị bay mất $b quả. Hỏi An còn lại bao nhiêu quả bóng bay?"
        },
        WordTemplate(true, "✏️") { a, b ->
            "Trong hộp có $a chiếc bút chì. Hà bỏ thêm $b chiếc bút chì nữa. Hỏi trong hộp có tất cả mấy chiếc bút chì?"
        },
        WordTemplate(false, "🐥") { a, b ->
            "Ngoài sân có $a chú gà con. Có $b chú gà chạy vào chuồng. Hỏi ngoài sân còn lại mấy chú gà con?"
        },
        WordTemplate(true, "🐟") { a, b ->
            "Bể cá có $a con cá vàng và $b con cá xanh. Hỏi trong bể có tất cả bao nhiêu con cá?"
        },
        WordTemplate(false, "🍬") { a, b ->
            "Minh có $a viên kẹo. Minh cho em $b viên kẹo. Hỏi Minh còn lại bao nhiêu viên kẹo?"
        },
        WordTemplate(true, "🚗") { a, b ->
            "Bãi đỗ xe có $a ô tô. Lát sau có thêm $b ô tô chạy vào. Hỏi bãi đỗ xe có tất cả mấy ô tô?"
        },
        WordTemplate(false, "🍓") { a, b ->
            "Đĩa có $a quả dâu tây. Bé ăn hết $b quả dâu tây. Hỏi trên đĩa còn lại bao nhiêu quả dâu tây?"
        }
    )

    fun generateWordProblem(random: Random = Random.Default): MathQuestion.MultipleChoice {
        val tpl = wordTemplates.random(random)
        val a: Int
        val b: Int
        val ans: Int
        if (tpl.isAddition) {
            ans = random.nextInt(2, 11)
            a = random.nextInt(1, ans)
            b = ans - a
        } else {
            a = random.nextInt(2, 11)
            b = random.nextInt(1, a)
            ans = a - b
        }
        val (options, correctIdx) = buildFourNumberOptions(ans, random)
        return MathQuestion.MultipleChoice(
            id = "",
            topic = PracticeTopic.WORD_PROBLEM,
            prompt = tpl.buildStory(a, b),
            visualEmoji = tpl.emoji,
            options = options,
            correctIndex = correctIdx
        )
    }

    private fun buildFourNumberOptions(correct: Int, random: Random): Pair<List<String>, Int> {
        val pool = (0..10).filter { it != correct }.shuffled(random).take(3).toMutableList()
        pool.add(correct)
        pool.shuffle(random)
        return pool.map { it.toString() } to pool.indexOf(correct)
    }
}
