package com.example.examportal;

import java.util.List;
import java.util.Optional;
import java.util.Objects;

public class ExamIntegrationHelper {
    private final StudentAccountManager accountManager;
    private final ResultEvaluator evaluator;

    public ExamIntegrationHelper(StudentAccountManager accountManager, ResultEvaluator evaluator) {
        this.accountManager = accountManager;
        this.evaluator = evaluator;
    }

    public String processExamResult(String studentId, String password,
                                    List<Integer> mcq, List<Integer> desc, double maxMarks) {
        // Authenticate
        if (!accountManager.authenticate(studentId, password))
            throw new SecurityException("Authentication failed!");

        // Check status
        if (!accountManager.isActive(studentId))
            throw new IllegalStateException("Inactive student");

        // Compute and normalize result
        double total = evaluator.computeTotal(mcq, desc);
        double normalized = evaluator.normalize(total, maxMarks);
        String grade = evaluator.assignGrade(normalized);
        return Objects.requireNonNull(grade, "Grade cannot be null");
    }
}
