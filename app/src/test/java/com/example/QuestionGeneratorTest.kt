package com.example

import com.example.domain.MathQuestion
import com.example.domain.PracticeTopic
import com.example.domain.QuestionGenerator
import com.example.domain.UserAnswer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuestionGeneratorTest {

    @Test
    fun generatedExamsHave12ValidQuestionsIn0To10() {
        val random = Random(42)
        repeat(100) {
            val exam = QuestionGenerator.generateExam(random)
            assertEquals(12, exam.size)

            exam.forEach { q ->
                when (q) {
                    is MathQuestion.NumberFill -> {
                        assertTrue(q.acceptedNumbers.isNotEmpty())
                        assertTrue(q.acceptedNumbers.all { it in 0..10 })
                        val correct = q.acceptedNumbers.first()
                        assertTrue(q.isCorrect(UserAnswer.NumberSlots(mapOf(0 to correct))))
                    }
                    is MathQuestion.ArrowChain -> {
                        assertTrue(q.startValue in 0..10)
                        assertEquals(3, q.steps.size)
                        assertTrue(q.steps.all { it.expectedValue in 0..10 })
                        val slots = q.steps.mapIndexed { idx, s -> idx to s.expectedValue }.toMap()
                        assertTrue(q.isCorrect(UserAnswer.NumberSlots(slots)))
                    }
                    is MathQuestion.SortNumbers -> {
                        assertEquals(4, q.givenNumbers.size)
                        assertTrue(q.givenNumbers.all { it in 0..10 })
                        val slots = q.expectedOrder.mapIndexed { idx, v -> idx to v }.toMap()
                        assertTrue(q.isCorrect(UserAnswer.NumberSlots(slots)))
                    }
                    is MathQuestion.MultipleChoice -> {
                        assertEquals(4, q.options.size)
                        assertEquals(4, q.options.distinct().size)
                        assertTrue(q.correctIndex in 0..3)
                        assertTrue(q.isCorrect(UserAnswer.Choice(q.correctIndex)))
                    }
                    is MathQuestion.CompareSign -> {
                        assertTrue(q.correctSign in listOf(">", "<", "="))
                        assertTrue(q.isCorrect(UserAnswer.Sign(q.correctSign)))
                    }
                    is MathQuestion.OperatorFill -> {
                        assertTrue(q.leftNum in 0..10)
                        assertTrue(q.rightNum in 1..10)
                        assertTrue(q.resultNum in 0..10)
                        assertTrue(q.isCorrect(UserAnswer.Sign(q.correctOp)))
                    }
                    is MathQuestion.TrueFalse -> {
                        assertTrue(q.isCorrect(UserAnswer.TrueFalse(q.isStatementTrue)))
                        assertFalse(q.isCorrect(UserAnswer.TrueFalse(!q.isStatementTrue)))
                    }
                    is MathQuestion.EquationBuilder -> {
                        assertEquals(3, q.givenNumbers.size)
                        assertTrue(q.givenNumbers.all { it in 1..10 })
                        val sorted = q.givenNumbers.sorted()
                        val a = sorted[0]
                        val b = sorted[1]
                        val c = sorted[2]
                        assertEquals(c, a + b)
                        assertTrue(q.isCorrect(UserAnswer.EquationBuild(a, "+", b, c)))
                        assertTrue(q.isCorrect(UserAnswer.EquationBuild(b, "+", a, c)))
                        assertTrue(q.isCorrect(UserAnswer.EquationBuild(c, "-", a, b)))
                        assertTrue(q.isCorrect(UserAnswer.EquationBuild(c, "-", b, a)))
                        assertFalse(q.isCorrect(UserAnswer.EquationBuild(a, "-", b, c)))
                    }
                }
            }
        }
    }

    @Test
    fun allPracticeTopicsGenerateValidQuestions() {
        val random = Random(99)
        PracticeTopic.entries.forEach { topic ->
            val questions = QuestionGenerator.generateTopicPractice(topic, count = 8, random = random)
            assertEquals(8, questions.size)
            assertTrue(questions.all { it.topic == topic })
        }
    }
}
