# Java Quiz Application

A desktop quiz app built with Java Swing as the final project of my Backend Development class (2nd semester, BSc Software Engineering).

## Features

- Main menu with five topics: Arrays, Loops, Conditional Statements, Functions / Methods and OOP Basics
- 10 multiple choice questions per topic, loaded at runtime from `questions/Quiz_file.txt` (nothing is hardcoded)
- One question at a time with A, B, C and D options and a progress label
- Result screen with correct and wrong answers and the final score
- Every result is appended to `results/quiz_result.txt` with a timestamp
- Relative paths only, so it runs on any machine without changes

## Project structure

```
src/
  Main.java           entry point, starts the GUI on the Swing thread
  QuizApp.java        all windows: menu, quiz screen, result dialog
  QuizLoader.java     reads and parses the question file
  Question.java       data model for one question
  ResultManager.java  saves results to a text file
questions/
  Quiz_file.txt       question bank
```

## Running

Requires Java 8 or newer. From the project folder:

```bash
mkdir -p out
javac -d out src/*.java
java -cp out Main
```

The `results/` folder is created automatically on the first finished quiz.

## License

MIT, see [LICENSE](LICENSE).
