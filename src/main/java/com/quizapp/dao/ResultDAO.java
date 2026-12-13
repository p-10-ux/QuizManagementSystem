package com.quizapp.dao;

import com.quizapp.model.QuizResult;
import com.quizapp.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ResultDAO {
    public void saveResult(QuizResult result) throws SQLException {
        String sql = "INSERT INTO quiz_results(student_name, total_questions, score) VALUES(?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, result.getStudentName());
            ps.setInt(2, result.getTotalQuestions());
            ps.setInt(3, result.getScore());
            ps.executeUpdate();
        }
    }
}
