package com.quizapp.service;

import com.quizapp.dao.QuestionDAO;
import com.quizapp.model.Question;
import java.sql.SQLException;
import java.util.List;

public class QuizService {
    private final QuestionDAO questionDAO = new QuestionDAO();

    public List<Question> loadQuestions() throws SQLException {
        return questionDAO.getAllQuestions();
    }

    // Overloaded search methods: search using ID or question text.
    public Question searchQuestion(int id) throws SQLException {
        return questionDAO.searchById(id);
    }

    public List<Question> searchQuestion(String keyword) throws SQLException {
        return questionDAO.searchByText(keyword);
    }

    // Overloaded add methods: add a ready Question object or build one from fields.
    public void addQuestion(Question question) throws SQLException {
        validate(question);
        questionDAO.addQuestion(question);
    }

    public void addQuestion(String text, String a, String b, String c, String d, String correct)
            throws SQLException {
        addQuestion(new Question(text, a, b, c, d, correct));
    }

    public boolean updateQuestion(Question question) throws SQLException {
        validate(question);
        return questionDAO.updateQuestion(question);
    }

    public boolean deleteQuestion(int id) throws SQLException {
        return questionDAO.deleteQuestion(id);
    }

    private void validate(Question q) {
        if (q.getText().isBlank() || q.getOptionA().isBlank() || q.getOptionB().isBlank()
                || q.getOptionC().isBlank() || q.getOptionD().isBlank()) {
            throw new IllegalArgumentException("Please fill the question and all four options.");
        }
    }
}
