
package com.quizapp.service;

import com.quizapp.dao.QuestionDAO;
import com.quizapp.model.Question;

import java.sql.SQLException;
import java.util.List;

public class QuizService {

    private final QuestionDAO questionDAO = new QuestionDAO();

    // Load all questions
    public List<Question> loadQuestions() throws SQLException {
        return questionDAO.getAllQuestions();
    }

    // Load questions for a selected subject
    public List<Question> loadQuestions(int subjectId) throws SQLException {
        return questionDAO.getQuestionsBySubject(subjectId);
    }

    // Search using question ID
    public Question searchQuestion(int id) throws SQLException {
        return questionDAO.searchById(id);
    }

    // Search using question text
    public List<Question> searchQuestion(String keyword) throws SQLException {
        return questionDAO.searchByText(keyword);
    }

    // Add a Question object
    public void addQuestion(Question question) throws SQLException {
        validate(question);
        questionDAO.addQuestion(question);
    }

    // Add a question using fields and subject ID
    public void addQuestion(int subjectId, String text, String a,
                            String b, String c, String d, String correct)
            throws SQLException {

        Question question = new Question(text, a, b, c, d, correct);
        question.setSubjectId(subjectId);

        addQuestion(question);
    }

    // Original overloaded add method
    public void addQuestion(String text, String a, String b,
                            String c, String d, String correct)
            throws SQLException {

        addQuestion(new Question(text, a, b, c, d, correct));
    }

    // Update question
    public boolean updateQuestion(Question question) throws SQLException {
        validate(question);
        return questionDAO.updateQuestion(question);
    }

    // Delete question
    public boolean deleteQuestion(int id) throws SQLException {
        return questionDAO.deleteQuestion(id);
    }

    // Validate question details
    private void validate(Question q) {
        if (q.getText() == null || q.getText().isBlank()
                || q.getOptionA() == null || q.getOptionA().isBlank()
                || q.getOptionB() == null || q.getOptionB().isBlank()
                || q.getOptionC() == null || q.getOptionC().isBlank()
                || q.getOptionD() == null || q.getOptionD().isBlank()) {

            throw new IllegalArgumentException(
                    "Please fill the question and all four options."
            );
        }

        if (q.getSubjectId() <= 0) {
            throw new IllegalArgumentException("Please select a subject.");
        }
    }
}
