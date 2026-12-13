package com.quizapp.model;

public class QuizResult {
    private final String studentName;
    private final int totalQuestions;
    private final int score;

    public QuizResult(String studentName, int totalQuestions, int score) {
        this.studentName = studentName;
        this.totalQuestions = totalQuestions;
        this.score = score;
    }
    public String getStudentName() { return studentName; }
    public int getTotalQuestions() { return totalQuestions; }
    public int getScore() { return score; }
    public double getPercentage() {
        return totalQuestions == 0 ? 0 : (score * 100.0) / totalQuestions;
    }
}
