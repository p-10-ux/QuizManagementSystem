package com.quizapp.gui;

import com.quizapp.dao.ResultDAO;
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
import java.util.List;

public class QuizPanel extends JPanel {
    private final QuizService service = new QuizService();
    private final JTextField nameField = new JTextField(18);
    private final JLabel questionLabel = new JLabel("Enter your name and click Start Quiz.");
    private final JLabel countLabel = new JLabel(" ");
    private final JRadioButton[] options = {
            new JRadioButton(), new JRadioButton(), new JRadioButton(), new JRadioButton()
    };
    private final ButtonGroup group = new ButtonGroup();
    private final JButton startButton = new JButton("Start Quiz");
    private final JButton nextButton = new JButton("Next");
    private List<Question> questions = new ArrayList<>();
    private int index = 0, score = 0;
    private Student student;

    public QuizPanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Student name:"));
        top.add(nameField);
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
    }

    private void startQuiz() {
        try {
            student = new Student(nameField.getText());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }
        startButton.setEnabled(false);
        questionLabel.setText("Loading questions...");
        // SwingWorker loads data on a background thread so the window stays responsive.
        new SwingWorker<List<Question>, Void>() {
            @Override protected List<Question> doInBackground() throws SQLException {
                return service.loadQuestions();
            }
            @Override protected void done() {
                try {
                    questions = get();
                    if (questions.isEmpty()) {
                        questionLabel.setText("No questions found. Ask the admin to add questions.");
                        startButton.setEnabled(true);
                        return;
                    }
                    index = 0;
                    score = 0;
                    showQuestion();
                    setQuestionControls(true);
                } catch (Exception ex) {
                    questionLabel.setText("Could not load questions.");
                    JOptionPane.showMessageDialog(QuizPanel.this,
                            "Database error: " + rootMessage(ex), "Error", JOptionPane.ERROR_MESSAGE);
                    startButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private void showQuestion() {
        Question q = questions.get(index);
        countLabel.setText("Question " + (index + 1) + " of " + questions.size());
        questionLabel.setText("<html><body style='width:600px'>" + escape(q.getText()) + "</body></html>");
        String[] values = {q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD()};
        for (int i = 0; i < 4; i++) options[i].setText((char)('A' + i) + ". " + values[i]);
        group.clearSelection();
        nextButton.setText(index == questions.size() - 1 ? "Submit Quiz" : "Next");
    }

    private void nextQuestion() {
        if (group.getSelection() == null) {
            JOptionPane.showMessageDialog(this, "Please select an answer first.");
            return;
        }
        String selected = "";
        for (int i = 0; i < 4; i++) if (options[i].isSelected()) selected = String.valueOf((char)('A' + i));
        if (selected.equals(questions.get(index).getCorrectOption())) score++;

        if (index < questions.size() - 1) {
            index++;
            showQuestion();
        } else {
            finishQuiz();
        }
    }

    private void finishQuiz() {
        QuizResult result = new QuizResult(student.getName(), questions.size(), score);
        try {
            new ResultDAO().saveResult(result);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not save result: " + ex.getMessage());
        }

        String message = "Student: " + result.getStudentName()
                + "\nScore: " + result.getScore() + " / " + result.getTotalQuestions()
                + "\nPercentage: " + String.format("%.2f", result.getPercentage()) + "%";
        int choice = JOptionPane.showConfirmDialog(this,
                message + "\n\nExport this result to a text file?", "Quiz Result",
                JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) exportResult(message);

        questionLabel.setText("Quiz completed. Your score is " + score + " out of " + questions.size() + ".");
        countLabel.setText("Result");
        setQuestionControls(false);
        startButton.setEnabled(true);
        startButton.setText("Start Another Quiz");
    }

    private void exportResult(String message) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("quiz_result.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter writer = new FileWriter(chooser.getSelectedFile())) {
                writer.write("QUIZ RESULT\n------------\n" + message);
                JOptionPane.showMessageDialog(this, "Result exported successfully.");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "File error: " + ex.getMessage());
            }
        }
    }

    private void setQuestionControls(boolean enabled) {
        for (JRadioButton option : options) option.setEnabled(enabled);
        nextButton.setEnabled(enabled);
    }

    private String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String rootMessage(Exception ex) {
        Throwable cause = ex;
        while (cause.getCause() != null) cause = cause.getCause();
        return cause.getMessage();
    }
}
