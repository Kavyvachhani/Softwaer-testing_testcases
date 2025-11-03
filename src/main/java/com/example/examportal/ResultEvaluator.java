package com.example.examportal;

import java.util.List;
import java.util.Objects;

public class ResultEvaluator {

    public double computeTotal(List<Integer> mcq, List<Integer> descriptive) {
        validateInputs(mcq, descriptive);
        double mcqSum = mcq.stream().mapToDouble(Integer::doubleValue).sum();
        double descSum = descriptive.stream().mapToDouble(Integer::doubleValue).sum();
        return mcqSum + descSum;
    }

    public double normalize(double totalMarks, double maxMarks) {
        if (maxMarks <= 0) throw new IllegalArgumentException("Invalid maximum marks");
        double normalized = (totalMarks / maxMarks) * 100.0;
        return Math.round(normalized * 100.0) / 100.0;
    }

    public String assignGrade(double normalizedMarks) {
        if (normalizedMarks >= 85) return "A";
        if (normalizedMarks >= 70) return "B";
        if (normalizedMarks >= 55) return "C";
        if (normalizedMarks >= 40) return "D";
        return "F";
    }

    private void validateInputs(List<Integer> mcq, List<Integer> descriptive) {
        Objects.requireNonNull(mcq, "MCQ list cannot be null");
        Objects.requireNonNull(descriptive, "Descriptive list cannot be null");
        if (mcq.isEmpty() && descriptive.isEmpty())
            throw new IllegalArgumentException("No marks provided");
        if (mcq.stream().anyMatch(m -> m < 0) || descriptive.stream().anyMatch(m -> m < 0))
            throw new IllegalArgumentException("Negative marks found");
    }
}
