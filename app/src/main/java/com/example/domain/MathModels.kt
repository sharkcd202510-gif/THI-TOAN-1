package com.example.domain

enum class PracticeTopic(
    val title: String,
    val subtitle: String
) {
    MENTAL_MATH("Tính nhẩm", "Cộng, trừ nhẩm trong phạm vi 10"),
    MISSING_NUMBER("Tìm số bí ẩn", "Điền số còn thiếu, lập phép tính"),
    COMPARE("So sánh > < =", "Điền dấu, tìm số lớn bé, sắp xếp"),
    TRUE_FALSE("Đúng hay Sai", "Kiểm tra phép tính và so sánh"),
    ARROW_CHAIN("Chuỗi số mũi tên", "Tính liên tiếp theo mũi tên"),
    WORD_PROBLEM("Toán đố", "Toán có lời văn ngắn gọn")
}

sealed interface UserAnswer {
    data class Choice(val selectedIndex: Int) : UserAnswer
    data class NumberSlots(val values: Map<Int, Int>) : UserAnswer
    data class Sign(val sign: String) : UserAnswer
    data class TrueFalse(val value: Boolean) : UserAnswer
    data class EquationBuild(
        val left: Int? = null,
        val op: String? = null,
        val right: Int? = null,
        val result: Int? = null
    ) : UserAnswer
}

sealed interface EquationToken {
    data class Text(val value: String) : EquationToken
    data class Blank(val index: Int) : EquationToken
}

data class ArrowStep(
    val opLabel: String,
    val expectedValue: Int
)

sealed class MathQuestion {
    abstract val id: String
    abstract val topic: PracticeTopic
    abstract val prompt: String

    abstract fun isAnswered(answer: UserAnswer?): Boolean
    abstract fun isCorrect(answer: UserAnswer?): Boolean
    abstract fun formatCorrectAnswer(): String
    abstract fun formatUserAnswer(answer: UserAnswer?): String
    abstract fun summaryText(): String

    data class MultipleChoice(
        override val id: String,
        override val topic: PracticeTopic,
        override val prompt: String,
        val expressionText: String? = null,
        val visualEmoji: String? = null,
        val options: List<String>,
        val correctIndex: Int
    ) : MathQuestion() {
        override fun isAnswered(answer: UserAnswer?): Boolean =
            answer is UserAnswer.Choice && answer.selectedIndex in options.indices

        override fun isCorrect(answer: UserAnswer?): Boolean =
            answer is UserAnswer.Choice && answer.selectedIndex == correctIndex

        override fun formatCorrectAnswer(): String = options[correctIndex]

        override fun formatUserAnswer(answer: UserAnswer?): String =
            if (answer is UserAnswer.Choice && answer.selectedIndex in options.indices) {
                options[answer.selectedIndex]
            } else {
                "Chưa trả lời"
            }

        override fun summaryText(): String =
            if (!expressionText.isNullOrBlank()) "$prompt ($expressionText)" else prompt
    }

    data class NumberFill(
        override val id: String,
        override val topic: PracticeTopic,
        override val prompt: String,
        val tokens: List<EquationToken>,
        val acceptedNumbers: Set<Int>,
        val sampleCorrectDisplay: String
    ) : MathQuestion() {
        override fun isAnswered(answer: UserAnswer?): Boolean =
            answer is UserAnswer.NumberSlots && answer.values.containsKey(0)

        override fun isCorrect(answer: UserAnswer?): Boolean =
            answer is UserAnswer.NumberSlots && answer.values[0] in acceptedNumbers

        override fun formatCorrectAnswer(): String = sampleCorrectDisplay

        override fun formatUserAnswer(answer: UserAnswer?): String =
            (answer as? UserAnswer.NumberSlots)?.values?.get(0)?.toString() ?: "Chưa trả lời"

        override fun summaryText(): String {
            val expr = tokens.joinToString(" ") {
                when (it) {
                    is EquationToken.Text -> it.value
                    is EquationToken.Blank -> "[ ? ]"
                }
            }
            return "$prompt: $expr"
        }
    }

    data class ArrowChain(
        override val id: String,
        override val topic: PracticeTopic = PracticeTopic.ARROW_CHAIN,
        override val prompt: String = "Điền số thích hợp vào các ô trống:",
        val startValue: Int,
        val steps: List<ArrowStep>
    ) : MathQuestion() {
        override fun isAnswered(answer: UserAnswer?): Boolean =
            answer is UserAnswer.NumberSlots && (0 until steps.size).all { answer.values.containsKey(it) }

        override fun isCorrect(answer: UserAnswer?): Boolean {
            if (answer !is UserAnswer.NumberSlots) return false
            return steps.indices.all { idx -> answer.values[idx] == steps[idx].expectedValue }
        }

        override fun formatCorrectAnswer(): String =
            steps.joinToString(" → ") { it.expectedValue.toString() }

        override fun formatUserAnswer(answer: UserAnswer?): String {
            if (answer !is UserAnswer.NumberSlots || answer.values.isEmpty()) return "Chưa trả lời"
            return steps.indices.joinToString(" → ") { idx ->
                answer.values[idx]?.toString() ?: "?"
            }
        }

        override fun summaryText(): String {
            val chain = buildString {
                append(startValue)
                steps.forEach { append(" → (${it.opLabel}) → [ ? ]") }
            }
            return chain
        }
    }

    data class SortNumbers(
        override val id: String,
        override val topic: PracticeTopic = PracticeTopic.COMPARE,
        override val prompt: String,
        val givenNumbers: List<Int>,
        val ascending: Boolean,
        val expectedOrder: List<Int>
    ) : MathQuestion() {
        override fun isAnswered(answer: UserAnswer?): Boolean =
            answer is UserAnswer.NumberSlots && (0 until expectedOrder.size).all { answer.values.containsKey(it) }

        override fun isCorrect(answer: UserAnswer?): Boolean {
            if (answer !is UserAnswer.NumberSlots) return false
            return expectedOrder.indices.all { idx -> answer.values[idx] == expectedOrder[idx] }
        }

        override fun formatCorrectAnswer(): String = expectedOrder.joinToString(", ")

        override fun formatUserAnswer(answer: UserAnswer?): String {
            if (answer !is UserAnswer.NumberSlots || answer.values.isEmpty()) return "Chưa trả lời"
            return expectedOrder.indices.joinToString(", ") { idx ->
                answer.values[idx]?.toString() ?: "?"
            }
        }

        override fun summaryText(): String =
            "$prompt (${givenNumbers.joinToString(", ")})"
    }

    data class CompareSign(
        override val id: String,
        override val topic: PracticeTopic = PracticeTopic.COMPARE,
        override val prompt: String = "Điền dấu >, < hoặc = thích hợp:",
        val leftText: String,
        val rightText: String,
        val correctSign: String
    ) : MathQuestion() {
        override fun isAnswered(answer: UserAnswer?): Boolean =
            answer is UserAnswer.Sign && answer.sign in listOf(">", "<", "=")

        override fun isCorrect(answer: UserAnswer?): Boolean =
            answer is UserAnswer.Sign && answer.sign == correctSign

        override fun formatCorrectAnswer(): String = "$leftText $correctSign $rightText"

        override fun formatUserAnswer(answer: UserAnswer?): String =
            if (answer is UserAnswer.Sign) "$leftText ${answer.sign} $rightText" else "Chưa trả lời"

        override fun summaryText(): String = "$leftText [ ? ] $rightText"
    }

    data class OperatorFill(
        override val id: String,
        override val topic: PracticeTopic = PracticeTopic.MENTAL_MATH,
        override val prompt: String = "Điền dấu + hoặc - thích hợp:",
        val leftNum: Int,
        val rightNum: Int,
        val resultNum: Int,
        val correctOp: String
    ) : MathQuestion() {
        override fun isAnswered(answer: UserAnswer?): Boolean =
            answer is UserAnswer.Sign && answer.sign in listOf("+", "-")

        override fun isCorrect(answer: UserAnswer?): Boolean =
            answer is UserAnswer.Sign && answer.sign == correctOp

        override fun formatCorrectAnswer(): String = "$leftNum $correctOp $rightNum = $resultNum"

        override fun formatUserAnswer(answer: UserAnswer?): String =
            if (answer is UserAnswer.Sign) "$leftNum ${answer.sign} $rightNum = $resultNum" else "Chưa trả lời"

        override fun summaryText(): String = "$leftNum [ ? ] $rightNum = $resultNum"
    }

    data class TrueFalse(
        override val id: String,
        override val topic: PracticeTopic = PracticeTopic.TRUE_FALSE,
        override val prompt: String = "Phép tính hoặc so sánh sau ĐÚNG hay SAI?",
        val statement: String,
        val isStatementTrue: Boolean
    ) : MathQuestion() {
        override fun isAnswered(answer: UserAnswer?): Boolean = answer is UserAnswer.TrueFalse

        override fun isCorrect(answer: UserAnswer?): Boolean =
            answer is UserAnswer.TrueFalse && answer.value == isStatementTrue

        override fun formatCorrectAnswer(): String = if (isStatementTrue) "ĐÚNG" else "SAI"

        override fun formatUserAnswer(answer: UserAnswer?): String = when (answer) {
            is UserAnswer.TrueFalse -> if (answer.value) "ĐÚNG" else "SAI"
            else -> "Chưa trả lời"
        }

        override fun summaryText(): String = statement
    }

    data class EquationBuilder(
        override val id: String,
        override val topic: PracticeTopic = PracticeTopic.MISSING_NUMBER,
        override val prompt: String = "Từ 3 số dưới đây, hãy lập một phép tính đúng:",
        val givenNumbers: List<Int>,
        val sampleEquation: String
    ) : MathQuestion() {
        override fun isAnswered(answer: UserAnswer?): Boolean =
            answer is UserAnswer.EquationBuild &&
                answer.left != null &&
                answer.op != null &&
                answer.right != null &&
                answer.result != null

        override fun isCorrect(answer: UserAnswer?): Boolean {
            if (answer !is UserAnswer.EquationBuild) return false
            val l = answer.left ?: return false
            val r = answer.right ?: return false
            val res = answer.result ?: return false
            val op = answer.op ?: return false
            if (listOf(l, r, res).sorted() != givenNumbers.sorted()) return false
            return when (op) {
                "+" -> l + r == res
                "-" -> l - r == res
                else -> false
            }
        }

        override fun formatCorrectAnswer(): String = sampleEquation

        override fun formatUserAnswer(answer: UserAnswer?): String {
            if (answer !is UserAnswer.EquationBuild) return "Chưa trả lời"
            val l = answer.left?.toString() ?: "?"
            val op = answer.op ?: "?"
            val r = answer.right?.toString() ?: "?"
            val res = answer.result?.toString() ?: "?"
            return "$l $op $r = $res"
        }

        override fun summaryText(): String =
            "Lập phép tính từ: ${givenNumbers.joinToString(", ")}"
    }
}
