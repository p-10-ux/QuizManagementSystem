
package com.quizapp.gui;

import com.quizapp.dao.SubjectDAO;
import com.quizapp.model.Question;
import com.quizapp.service.QuizService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminPanel extends JPanel {

    private final QuizService service = new QuizService();
    private final SubjectDAO subjectDAO = new SubjectDAO();

    private final Map<Integer, String> subjects = new LinkedHashMap<>();

    private final JTextField idField = new JTextField(5);
    private final JTextField questionField = new JTextField(38);

    private final JTextField[] optionFields = {
            new JTextField(15),
            new JTextField(15),
            new JTextField(15),
            new JTextField(15)
    };

    private final JComboBox<String> subjectBox = new JComboBox<>();

    private final JComboBox<String> correctBox =
            new JComboBox<>(new String[]{"A", "B", "C", "D"});

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "ID", "Subject", "Question",
                            "Option A", "Option B",
                            "Option C", "Option D", "Correct"
                    }, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(tableModel);

    public AdminPanel() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(
                BorderFactory.createTitledBorder("Question details")
        );

        GridBagConstraints c = new GridBagConstraints();

        c.insets = new Insets(4, 5, 4, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, c, 0, "Question ID:", idField);
        addRow(form, c, 1, "Subject:", subjectBox);
        addRow(form, c, 2, "Question:", questionField);

        for (int i = 0; i < 4; i++) {
            addRow(
                    form,
                    c,
                    i + 3,
                    "Option " + (char) ('A' + i) + ":",
                    optionFields[i]
            );
        }

        addRow(form, c, 7, "Correct option:", correctBox);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton search = new JButton("Search by ID");
        JButton showAll = new JButton("Show All");
        JButton clear = new JButton("Clear");

        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(search);
        buttons.add(showAll);
        buttons.add(clear);

        JPanel north = new JPanel(new BorderLayout());

        north.add(form, BorderLayout.CENTER);
        north.add(buttons, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);

        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(table), BorderLayout.CENTER);

        add.addActionListener(e -> addQuestion());
        update.addActionListener(e -> updateQuestion());
        delete.addActionListener(e -> deleteQuestion());
        search.addActionListener(e -> searchQuestion());
        showAll.addActionListener(e -> loadTable());
        clear.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                fillFromSelectedRow();
            }
        });

        loadSubjects();
        loadTable();
    }

    // Add a row to the form
    private void addRow(
            JPanel panel,
            GridBagConstraints c,
            int row,
            String label,
            Component field) {

        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;

        panel.add(new JLabel(label), c);

        c.gridx = 1;
        c.weightx = 1;

        panel.add(field, c);
    }

    // Load subjects from database
    private void loadSubjects() {

        try {

            subjects.clear();
            subjects.putAll(subjectDAO.getAllSubjects());

            subjectBox.removeAllItems();

            for (String subjectName : subjects.values()) {
                subjectBox.addItem(subjectName);
            }

            if (subjectBox.getItemCount() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "No subjects found. Please add subjects to the database."
                );
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // Get selected subject ID
    private int getSelectedSubjectId() {

        String selectedSubject =
                (String) subjectBox.getSelectedItem();

        if (selectedSubject == null) {
            throw new IllegalArgumentException("Please select a subject.");
        }

        for (Map.Entry<Integer, String> entry : subjects.entrySet()) {

            if (entry.getValue().equals(selectedSubject)) {
                return entry.getKey();
            }
        }

        throw new IllegalArgumentException("Invalid subject selected.");
    }

    // Read question details from form
    private Question readForm() {

        String idText = idField.getText().trim();

        int id = idText.isEmpty()
                ? 0
                : Integer.parseInt(idText);

        Question q = new Question(
                id,
                questionField.getText().trim(),
                optionFields[0].getText().trim(),
                optionFields[1].getText().trim(),
                optionFields[2].getText().trim(),
                optionFields[3].getText().trim(),
                (String) correctBox.getSelectedItem()
        );

        q.setSubjectId(getSelectedSubjectId());

        return q;
    }

    // Add question
    private void addQuestion() {

        try {

            service.addQuestion(readForm());

            JOptionPane.showMessageDialog(
                    this,
                    "Question added successfully."
            );

            clearFields();
            loadTable();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // Update question
    private void updateQuestion() {

        try {

            Question q = readForm();

            if (q.getId() <= 0) {
                throw new IllegalArgumentException(
                        "Enter or select a question ID."
                );
            }

            if (service.updateQuestion(q)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Question updated successfully."
                );

                clearFields();
                loadTable();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Question ID not found."
                );
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // Delete question
    private void deleteQuestion() {

        try {

            int id = Integer.parseInt(idField.getText().trim());

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Delete question ID " + id + "?",
                    "Confirm delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                if (service.deleteQuestion(id)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Question deleted."
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Question ID not found."
                    );
                }

                clearFields();
                loadTable();
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // Search question by ID
    private void searchQuestion() {

        try {

            int id = Integer.parseInt(idField.getText().trim());

            Question q = service.searchQuestion(id);

            if (q == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "No question found with that ID."
                );

                return;
            }

            showQuestion(q);

            tableModel.setRowCount(0);
            addToTable(q);

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // Load all questions
    private void loadTable() {

        try {

            List<Question> questions = service.loadQuestions();

            tableModel.setRowCount(0);

            for (Question q : questions) {
                addToTable(q);
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // Add question to table
    private void addToTable(Question q) {

        String subjectName = subjects.get(q.getSubjectId());

        if (subjectName == null) {
            subjectName = "Unknown";
        }

        tableModel.addRow(new Object[]{
                q.getId(),
                subjectName,
                q.getText(),
                q.getOptionA(),
                q.getOptionB(),
                q.getOptionC(),
                q.getOptionD(),
                q.getCorrectOption()
        });
    }

    // Fill form from selected table row
    private void fillFromSelectedRow() {

        int row = table.getSelectedRow();

        if (row < 0) {
            return;
        }

        idField.setText(
                String.valueOf(tableModel.getValueAt(row, 0))
        );

        subjectBox.setSelectedItem(
                String.valueOf(tableModel.getValueAt(row, 1))
        );

        questionField.setText(
                String.valueOf(tableModel.getValueAt(row, 2))
        );

        for (int i = 0; i < 4; i++) {

            optionFields[i].setText(
                    String.valueOf(tableModel.getValueAt(row, i + 3))
            );
        }

        correctBox.setSelectedItem(
                String.valueOf(tableModel.getValueAt(row, 7))
        );
    }

    // Display searched question in form
    private void showQuestion(Question q) {

        idField.setText(String.valueOf(q.getId()));

        questionField.setText(q.getText());

        subjectBox.setSelectedItem(
                subjects.get(q.getSubjectId())
        );

        optionFields[0].setText(q.getOptionA());
        optionFields[1].setText(q.getOptionB());
        optionFields[2].setText(q.getOptionC());
        optionFields[3].setText(q.getOptionD());

        correctBox.setSelectedItem(q.getCorrectOption());
    }

    // Clear form fields
    private void clearFields() {

        idField.setText("");
        questionField.setText("");

        for (JTextField field : optionFields) {
            field.setText("");
        }

        correctBox.setSelectedIndex(0);
        subjectBox.setSelectedIndex(0);

        table.clearSelection();
    }

    // Display error message
    private void showError(Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Please check the details",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
