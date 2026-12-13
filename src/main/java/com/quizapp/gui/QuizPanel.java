
package com.quizapp.gui;

import com.quizapp.dao.ResultDAO;
import com.quizapp.dao.SubjectDAO;
import com.quizapp.model.Question;
import com.quizapp.model.QuizResult;
import com.quizapp.model.Student;
import com.quizapp.service.QuizService;

import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class QuizPanel extends JPanel {

    private final QuizService service = new QuizService();
    private final SubjectDAO subjectDAO = new SubjectDAO();

    private final JTextField nameField = new JTextField(18);
    private final JComboBox<String> subjectCombo = new JComboBox<>();

    private final JLabel questionLabel =
            new JLabel("Enter your name, select a subject and click Start Quiz.");

    private final JLabel countLabel = new JLabel(" ");

    private final JRadioButton[] options = {
            new JRadioButton(),
            new JRadioButton(),
            new JRadioButton(),
            new JRadioButton()
    };

    private final ButtonGroup group = new ButtonGroup();

    private final JButton startButton = new JButton("Start Quiz");
    private final JButton nextButton = new JButton("Next");

    private List<Question> questions = new ArrayList<>();

    private Map<Integer, String> subjects = new LinkedHashMap<>();

    private int index = 0;
    private int score = 0;
    private int selectedSubjectId;

    private Student student;

    public QuizPanel() {

        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));

        top.add(new JLabel("Student name:"));
        top.add(nameField);

        top.add(new JLabel("Subject:"));
        top.add(subjectCombo);

        top.add(startButton);

        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        countLabel.setFont(new Font("Arial", Font.BOLD, 14));

        questionLabel.setFont(new Font("Arial", Font.BOLD, 17));
        questionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        center.add(countLabel);
        center.add(Box.createVerticalStrut(18));
        center.add(questionLabel);
        center.add(Box.createVerticalStrut(16));

        for (JRadioButton option : options) {

            option.setFont(new Font("Arial", Font.PLAIN, 15));

            group.add(option);
            option.setAlignmentX(Component.LEFT_ALIGNMENT);

            center.add(option);
            center.add(Box.createVerticalStrut(10));
        }

        add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        nextButton.setEnabled(false);
        bottom.add(nextButton);

        add(bottom, BorderLayout.SOUTH);

        startButton.addActionListener(e -> startQuiz());
        nextButton.addActionListener(e -> nextQuestion());

        setQuestionControls(false);

        loadSubjects();
    }

    // Load subjects from database
    private void loadSubjects() {

        try {

            subjects = subjectDAO.getAllSubjects();

            subjectCombo.removeAllItems();

            for (String subjectName : subjects.values()) {
                subjectCombo.addItem(subjectName);
            }

            if (subjectCombo.getItemCount() == 0) {
                startButton.setEnabled(false);
                questionLabel.setText("No subjects found in database.");
            }

        } catch (SQLException ex) {

            startButton.setEnabled(false);

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load subjects: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Start quiz
    private void startQuiz() {

        try {
            student = new Student(nameField.getText());

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }

        int selectedIndex = subjectCombo.getSelectedIndex();

        if (selectedIndex < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a subject."
            );

            return;
        }

        List<Integer> subjectIds = new ArrayList<>(subjects.keySet());

        selectedSubjectId = subjectIds.get(selectedIndex);

        startButton.setEnabled(false);
        subjectCombo.setEnabled(false);
        nameField.setEnabled(false);

        questionLabel.setText("Loading questions...");

        new SwingWorker<List<Question>, Void>() {

            @Override
            protected List<Question> doInBackground() throws SQLException {

                return service.loadQuestions(selectedSubjectId);
            }

            @Override
            protected void done() {

                try {

                    questions = get();

                    if (questions.isEmpty()) {

                        questionLabel.setText(
                                "No questions found for this subject. Ask the admin to add questions."
                        );

                        startButton.setEnabled(true);
                        subjectCombo.setEnabled(true);
                        nameField.setEnabled(true);

                        return;
                    }

                    index = 0;
                    score = 0;

                    showQuestion();
                    setQuestionControls(true);

                } catch (Exception ex) {

                    questionLabel.setText("Could not load questions.");

                    JOptionPane.showMessageDialog(
                            QuizPanel.this,
                            "Database error: " + rootMessage(ex),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                    startButton.setEnabled(true);
                    subjectCombo.setEnabled(true);
                    nameField.setEnabled(true);
                }
            }

        }.execute();
    }

    // Display question
    private void showQuestion() {

        Question q = questions.get(index);

        countLabel.setText(
                "Question " + (index + 1) + " of " + questions.size()
        );

        questionLabel.setText(
                "<html><body style='width:600px'>"
                        + escape(q.getText())
                        + "</body></html>"
        );

        String[] values = {
                q.getOptionA(),
                q.getOptionB(),
                q.getOptionC(),
                q.getOptionD()
        };

        for (int i = 0; i < 4; i++) {

            options[i].setText(
                    (char) ('A' + i) + ". " + values[i]
            );
        }

        group.clearSelection();

        nextButton.setText(
                index == questions.size() - 1
                        ? "Submit Quiz"
                        : "Next"
        );
    }

    // Move to next question
    private void nextQuestion() {

        if (group.getSelection() == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an answer first."
            );

            return;
        }

        String selected = "";

        for (int i = 0; i < 4; i++) {

            if (options[i].isSelected()) {
                selected = String.valueOf((char) ('A' + i));
            }
        }

        if (selected.equals(questions.get(index).getCorrectOption())) {
            score++;
        }

        if (index < questions.size() - 1) {

            index++;
            showQuestion();

        } else {

            finishQuiz();
        }
    }

    // Finish quiz and save result
    private void finishQuiz() {

        QuizResult result = new QuizResult(
                student.getName(),
                questions.size(),
                score
        );

        try {

            // Existing ResultDAO method; subject saving will be added next.
            new ResultDAO().saveResult(result, getSelectedSubjectName());

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not save result: " + ex.getMessage()
            );
        }

        String message =
                "Student: " + result.getStudentName()
                        + "\nSubject: " + getSelectedSubjectName()
                        + "\nScore: " + result.getScore()
                        + " / " + result.getTotalQuestions()
                        + "\nPercentage: "
                        + String.format("%.2f", result.getPercentage()) + "%";

        int choice = JOptionPane.showConfirmDialog(
                this,
                message + "\n\nExport this result to a text file?",
                "Quiz Result",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            exportResult(message);
        }

        questionLabel.setText(
                "Quiz completed. Your score is "
                        + score + " out of " + questions.size() + "."
        );

        countLabel.setText("Result");

        setQuestionControls(false);

        startButton.setEnabled(true);
        startButton.setText("Start Another Quiz");

        subjectCombo.setEnabled(true);
        nameField.setEnabled(true);
    }

    // Get selected subject name
    private String getSelectedSubjectName() {

        return (String) subjectCombo.getSelectedItem();
    }

    // Export result to text file
    private void exportResult(String message) {

        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(
                new java.io.File("quiz_result.txt")
        );

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {

            try (FileWriter writer =
                         new FileWriter(chooser.getSelectedFile())) {

                writer.write("QUIZ RESULT\n------------\n" + message);

                JOptionPane.showMessageDialog(
                        this,
                        "Result exported successfully."
                );

            } catch (IOException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "File error: " + ex.getMessage()
                );
            }
        }
    }

    // Enable or disable question controls
    private void setQuestionControls(boolean enabled) {

        for (JRadioButton option : options) {
            option.setEnabled(enabled);
        }

        nextButton.setEnabled(enabled);
    }

    // Escape HTML characters
    private String escape(String s) {

        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    // Get root error message
    private String rootMessage(Exception ex) {

        Throwable cause = ex;

        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        return cause.getMessage();
    }
}
