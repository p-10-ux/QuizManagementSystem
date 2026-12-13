CREATE DATABASE IF NOT EXISTS quiz_app;
USE quiz_app;

CREATE TABLE IF NOT EXISTS questions (
    question_id INT AUTO_INCREMENT PRIMARY KEY,
    question_text VARCHAR(500) NOT NULL,
    option_a VARCHAR(200) NOT NULL,
    option_b VARCHAR(200) NOT NULL,
    option_c VARCHAR(200) NOT NULL,
    option_d VARCHAR(200) NOT NULL,
    correct_option CHAR(1) NOT NULL
);

CREATE TABLE IF NOT EXISTS quiz_results (
    result_id INT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    total_questions INT NOT NULL,
    score INT NOT NULL,
    attempted_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, correct_option)
SELECT 'Which keyword is used to inherit a class in Java?', 'implements', 'extends', 'inherits', 'super', 'B'
WHERE NOT EXISTS (SELECT 1 FROM questions WHERE question_text = 'Which keyword is used to inherit a class in Java?');

INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, correct_option)
SELECT 'Which method is the entry point of a Java application?', 'start()', 'run()', 'main()', 'init()', 'C'
WHERE NOT EXISTS (SELECT 1 FROM questions WHERE question_text = 'Which method is the entry point of a Java application?');

INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, correct_option)
SELECT 'Which collection does not allow duplicate elements?', 'ArrayList', 'LinkedList', 'HashSet', 'Vector', 'C'
WHERE NOT EXISTS (SELECT 1 FROM questions WHERE question_text = 'Which collection does not allow duplicate elements?');

INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, correct_option)
SELECT 'Which concept means wrapping data and methods together?', 'Inheritance', 'Encapsulation', 'Polymorphism', 'Compilation', 'B'
WHERE NOT EXISTS (SELECT 1 FROM questions WHERE question_text = 'Which concept means wrapping data and methods together?');

INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, correct_option)
SELECT 'Which package contains the Scanner class?', 'java.io', 'java.util', 'java.lang', 'java.sql', 'B'
WHERE NOT EXISTS (SELECT 1 FROM questions WHERE question_text = 'Which package contains the Scanner class?');
