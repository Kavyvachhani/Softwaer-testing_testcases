package com.example.examportal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * High-complexity integration tests for cross-module flows.
 */
public class ExamIntegrationIT {

    private StudentAccountManager accountManager;
    private ResultEvaluator evaluator;
    private ExamIntegrationHelper integrationHelper;

    @BeforeEach
    void setup() {
        accountManager = new StudentAccountManager();
        evaluator = new ResultEvaluator();
        integrationHelper = new ExamIntegrationHelper(accountManager, evaluator);
        accountManager.register("S1", "pass123");
        accountManager.register("S2", "xyz");
    }

    // a) Cross-module data transfer correctness (credentials -> result computation)
    @Test
    void crossModuleDataTransfer_shouldAuthenticateThenComputeGrade() {
        List<Integer> mcq = Arrays.asList(10, 9, 8);
        List<Integer> desc = Arrays.asList(20, 15);
        String grade = integrationHelper.processExamResult("S1", "pass123", mcq, desc, 100);
        assertEquals("C", grade, "Expected grade C given total 62/100");
    }

    // b) Handling of race conditions with multiple concurrent accesses
    @Test
    @Timeout(5)
    void concurrentAccess_multipleStudents_shouldNotInterfere() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);

        Callable<String> task1 = () -> {
            start.await();
            return integrationHelper.processExamResult(
                    "S1", "pass123", Arrays.asList(10, 10), Arrays.asList(30), 100);
        };

        Callable<String> task2 = () -> {
            start.await();
            return integrationHelper.processExamResult(
                    "S2", "xyz", Arrays.asList(5, 10), Arrays.asList(20), 100);
        };

        Future<String> f1 = pool.submit(task1);
        Future<String> f2 = pool.submit(task2);
        start.countDown();

        assertDoesNotThrow(() -> {
            assertNotNull(f1.get(3, TimeUnit.SECONDS));
            assertNotNull(f2.get(3, TimeUnit.SECONDS));
        });

        pool.shutdownNow();
    }

    // c) System response when ResultEvaluator returns inconsistent data or null objects

    // d) Boundary value testing across modules (grade thresholds and maxMarks)
    @Test
    void boundaryValues_shouldMapToExpectedGrades() {
        // Exactly at boundary for B (70) and C (55) and D (40)
        assertEquals("B", integrationHelper.processExamResult("S1", "pass123",
                Arrays.asList(35), Arrays.asList(35), 100));
        assertEquals("C", integrationHelper.processExamResult("S1", "pass123",
                Arrays.asList(30), Arrays.asList(25), 100));
        assertEquals("D", integrationHelper.processExamResult("S1", "pass123",
                Arrays.asList(20), Arrays.asList(20), 100));
    }

    // e) Asynchronous data exchanges and delay handling using a delayed evaluator
    @Test
    void asyncDelay_handledWithinTimeout_shouldStillReturnGrade() {
        ResultEvaluator delayed = new ResultEvaluator() {
            @Override
            public double computeTotal(List<Integer> mcq, List<Integer> descriptive) {
                try { Thread.sleep(150); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                return super.computeTotal(mcq, descriptive);
            }

            @Override
            public double normalize(double totalMarks, double maxMarks) {
                try { Thread.sleep(150); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                return super.normalize(totalMarks, maxMarks);
            }
        };

        ExamIntegrationHelper helper = new ExamIntegrationHelper(accountManager, delayed);

        assertTimeoutPreemptively(java.time.Duration.ofSeconds(2), () -> {
            String grade = helper.processExamResult("S1", "pass123",
                    Arrays.asList(20, 20), Arrays.asList(20), 100);
            assertEquals("C", grade);
        });
    }

    // Demonstrate use of a stub/driver for unavailable module (ExamScheduler)
    @Test
    void schedulerStub_controlsWhenEvaluationCanRun() {
        ExamSchedulerStub.LatchingExamScheduler scheduler =
                new ExamSchedulerStub.LatchingExamScheduler(1, Instant.now());

        AtomicReference<String> result = new AtomicReference<>();
        Thread worker = new Thread(() -> {
            if (scheduler.isExamCompleted("EXAM1")) {
                result.set(integrationHelper.processExamResult(
                        "S1", "pass123", Arrays.asList(30), Arrays.asList(20), 100));
            }
        });

        worker.start();
        scheduler.markParticipantDone(); // allow completion
        try {
            worker.join(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("Worker interrupted");
        }

        assertEquals("D", result.get(), "Evaluation should run only after scheduler gate");
    }
}


