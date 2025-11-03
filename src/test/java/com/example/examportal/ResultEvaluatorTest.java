package com.example.examportal;

import org.junit.jupiter.api.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ResultEvaluatorTest {

    private ResultEvaluator evaluator;

    @BeforeEach
    void setup() {
        evaluator = new ResultEvaluator();
    }

    @Test
    void computeTotal_validMarks_shouldReturnSum() {
        List<Integer> mcq = Arrays.asList(5, 10, 8);
        List<Integer> desc = Arrays.asList(20, 15);
        double total = evaluator.computeTotal(mcq, desc);
        assertEquals(58.0, total, 0.001);
    }

    @Test
    void computeTotal_negativeMarks_shouldThrowException() {
        List<Integer> mcq = Arrays.asList(-1, 5);
        List<Integer> desc = Arrays.asList(10);
        assertThrows(IllegalArgumentException.class, () -> evaluator.computeTotal(mcq, desc));
    }

    @Test
    void computeTotal_emptyLists_shouldThrowException() {
        List<Integer> mcq = Collections.emptyList();
        List<Integer> desc = Collections.emptyList();
        assertThrows(IllegalArgumentException.class, () -> evaluator.computeTotal(mcq, desc));
    }

    @Test
    void normalize_validMarks_shouldReturnPercentage() {
        double normalized = evaluator.normalize(80, 100);
        assertEquals(80.00, normalized, 0.001);
    }

    @Test
    void normalize_invalidMaxMarks_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> evaluator.normalize(50, 0));
        assertThrows(IllegalArgumentException.class, () -> evaluator.normalize(50, -10));
    }

    @Test
    void assignGrade_shouldReturnCorrectGrade() {
        assertEquals("A", evaluator.assignGrade(90));
        assertEquals("B", evaluator.assignGrade(75));
        assertEquals("C", evaluator.assignGrade(60));
        assertEquals("D", evaluator.assignGrade(45));
        assertEquals("F", evaluator.assignGrade(35));
    }

    @Test
    void normalize_roundingShouldBeToTwoDecimalPlaces() {
        double result = evaluator.normalize(33.3333, 40);
        assertEquals(83.33, result, 0.001);
    }
}


