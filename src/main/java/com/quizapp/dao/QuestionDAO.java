
package com.quizapp.dao;

import com.quizapp.model.Question;
import com.quizapp.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {

    // Get all questions
    public List<Question> getAllQuestions() throws SQLException {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions ORDER BY question_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                questions.add(mapQuestion(rs));
            }
        }
        return questions;
    }

    // Get questions belonging to a particular subject
    public List<Question> getQuestionsBySubject(int subjectId) throws SQLException {
        List<Question> questions = new ArrayList<>();

        String sql = "SELECT * FROM questions WHERE subject_id = ? ORDER BY question_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, subjectId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    questions.add(mapQuestion(rs));
                }
            }
        }
        return questions;
    }

    // Search question by ID
    public Question searchById(int id) throws SQLException {
        String sql = "SELECT * FROM questions WHERE question_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapQuestion(rs) : null;
            }
        }
    }

    // Search questions by text
    public List<Question> searchByText(String keyword) throws SQLException {
        List<Question> found = new ArrayList<>();

        String sql = "SELECT * FROM questions WHERE question_text LIKE ? ORDER BY question_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    found.add(mapQuestion(rs));
                }
            }
        }
        return found;
    }

    // Add a question with subject ID
    public void addQuestion(Question q) throws SQLException {
        String sql = "INSERT INTO questions(subject_id, question_text, option_a, option_b, option_c, option_d, correct_option) VALUES(?,?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            setQuestionFields(ps, q);
            ps.executeUpdate();
        }
    }

    // Update an existing question
    public boolean updateQuestion(Question q) throws SQLException {
        String sql = "UPDATE questions SET subject_id=?, question_text=?, option_a=?, option_b=?, option_c=?, option_d=?, correct_option=? WHERE question_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            setQuestionFields(ps, q);
            ps.setInt(8, q.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // Delete question
    public boolean deleteQuestion(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM questions WHERE question_id=?")) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Set question fields
    private void setQuestionFields(PreparedStatement ps, Question q) throws SQLException {
        ps.setInt(1, q.getSubjectId());
        ps.setString(2, q.getText());
        ps.setString(3, q.getOptionA());
        ps.setString(4, q.getOptionB());
        ps.setString(5, q.getOptionC());
        ps.setString(6, q.getOptionD());
        ps.setString(7, q.getCorrectOption());
    }

    // Convert database record into Question object
    private Question mapQuestion(ResultSet rs) throws SQLException {
        Question q = new Question(
                rs.getInt("question_id"),
                rs.getString("question_text"),
                rs.getString("option_a"),
                rs.getString("option_b"),
                rs.getString("option_c"),
                rs.getString("option_d"),
                rs.getString("correct_option")
        );

        q.setSubjectId(rs.getInt("subject_id"));

        return q;
    }
}
