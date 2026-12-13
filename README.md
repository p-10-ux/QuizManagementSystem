# Quiz Management System (Java Swing + MySQL)

## Requirements
- JDK 17 or later
- MySQL Server and MySQL Workbench (or another MySQL client)
- IntelliJ IDEA / Eclipse / VS Code with Java and Maven support

## Setup
1. Install JDK 17+ and MySQL.
2. Open MySQL Workbench, open `database.sql`, and execute the whole script.
3. Open this folder as a Maven project in IntelliJ IDEA (or import it as an existing Maven project in Eclipse).
4. Open `src/main/java/com/quizapp/util/DBConnection.java`.
5. Change `DB_USER` and `DB_PASSWORD` to your own MySQL username and password.
6. Wait for Maven to download MySQL Connector/J.
7. Run `com.quizapp.Main`.
8. Open the Quiz tab to attempt the quiz. Open Admin to manage questions.

## Admin functions
- Add: fill the question and four options, choose the correct option, click Add.
- Search: enter an ID and click Search.
- Update: search/select a row, edit the fields, click Update.
- Delete: select a row and click Delete.

## Notes
- The database is named `quiz_app`.
- The application uses JDBC prepared statements.
- Quiz results are saved in `quiz_results`.
- The quiz result can be exported to a text file from the result dialog.
- This is a classroom mini project. Admin access is a simple demo section, not production authentication.

## Packages
- `model`: Question, User, Student, Admin, QuizResult
- `dao`: QuestionDAO, ResultDAO
- `service`: QuizService
- `gui`: MainFrame, QuizPanel, AdminPanel
- `util`: DBConnection
