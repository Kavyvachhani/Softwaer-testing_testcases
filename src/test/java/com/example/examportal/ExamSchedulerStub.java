package com.example.examportal;

import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Test-only stub/driver for an unavailable module "ExamScheduler".
 * Provides a simple API for simulating exam scheduling and completion.
 */
public class ExamSchedulerStub {

    public interface ExamScheduler {
        boolean isExamCompleted(String examId);
        Instant scheduledAt(String examId);
    }

    public static class FixedExamScheduler implements ExamScheduler {
        private final boolean completed;
        private final Instant scheduled;

        public FixedExamScheduler(boolean completed, Instant scheduled) {
            this.completed = completed;
            this.scheduled = scheduled;
        }

        @Override
        public boolean isExamCompleted(String examId) {
            return completed;
        }

        @Override
        public Instant scheduledAt(String examId) {
            return scheduled;
        }
    }

    public static class LatchingExamScheduler implements ExamScheduler {
        private final CountDownLatch latch;
        private final Instant scheduled;

        public LatchingExamScheduler(int parties, Instant scheduled) {
            this.latch = new CountDownLatch(parties);
            this.scheduled = scheduled;
        }

        public void markParticipantDone() {
            latch.countDown();
        }

        @Override
        public boolean isExamCompleted(String examId) {
            try {
                return latch.await(2, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        @Override
        public Instant scheduledAt(String examId) {
            return scheduled;
        }
    }
}


