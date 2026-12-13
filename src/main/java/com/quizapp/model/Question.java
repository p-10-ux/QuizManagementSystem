
package com.quizapp.model;

public class Question {
    private int id;
    private int subjectId;
    private String text;
    private String optionA, optionB, optionC, optionD;
    private String correctOption;

    public Question(int id, String text, String optionA, String optionB,
                    String optionC, String optionD, String correctOption) {
        this.id = id;
        this.text = text;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        setCorrectOption(correctOption);
    }

    public Question(String text, String optionA, String optionB,
                    String optionC, String optionD, String correctOption) {
        this(0, text, optionA, optionB, optionC, optionD, correctOption);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getOptionA() { return optionA; }
    public void setOptionA(String optionA) { this.optionA = optionA; }

    public String getOptionB() { return optionB; }
    public void setOptionB(String optionB) { this.optionB = optionB; }

    public String getOptionC() { return optionC; }
    public void setOptionC(String optionC) { this.optionC = optionC; }

    public String getOptionD() { return optionD; }
    public void setOptionD(String optionD) { this.optionD = optionD; }

    public String getCorrectOption() { return correctOption; }

    public void setCorrectOption(String correctOption) {
        if (correctOption == null || !correctOption.matches("[A-D]")) {
            throw new IllegalArgumentException(
                    "Correct option must be A, B, C or D."
            );
        }
        this.correctOption = correctOption;
    }

    public String getOption(String option) {
        return switch (option) {
            case "A" -> optionA;
            case "B" -> optionB;
            case "C" -> optionC;
            case "D" -> optionD;
            default -> "";
        };
    }
}
