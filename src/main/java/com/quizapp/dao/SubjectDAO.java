package com.quizapp.dao;

import com.quizapp.util.DBConnection;
import java.sql.*;
import java.util.*;

public class SubjectDAO {

    public Map<Integer, String> getAllSubjects()
            throws SQLException {

        Map<Integer, String> subjects = new LinkedHashMap<>();

        String sql = "SELECT subject_id, subject_name " +
                "FROM subjects ORDER BY subject_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                subjects.put(
                        rs.getInt("subject_id"),
                        rs.getString("subject_name")
                );
            }
        }

        return subjects;
    }
}
