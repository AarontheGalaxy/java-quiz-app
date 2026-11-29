// ============================================================
// FILE        : QuizLoader.java
// PURPOSE     : Reads the quiz text file from disk and converts
//               each question block into a Question object.
//               Acts as a PARSER — understands the text file format
//               and turns raw lines into structured data objects.
//               This is the ONLY class that reads files.
// CLASSES     : 1 total → QuizLoader
// USED BY     : QuizApp.java → loadAllQuestions() calls QuizLoader.loadQuestions()
// READS FROM  : questions/Quiz_file.txt
// TABLE OF CONTENTS (exact line numbers):
//   class QuizLoader             : line 79
//   loadQuestions()              : line 111
//   stripOptionPrefix()          : line 331
//   parseCorrectAnswer()         : line 367
// ============================================================

// "import"
//   → Keyword that makes a class from another package available in this file
//     using its short name. Without import we'd have to write the full name
//     every time, e.g. "java.io.BufferedReader" instead of "BufferedReader".

// "java.io.BufferedReader"
//   → Reads characters from a stream with BUFFERING. Buffering means it reads
//     a large chunk of data into memory at once (the "buffer"), then serves
//     lines from that buffer — much faster than reading one byte at a time.
//     Key method: .readLine() → returns the next line as a String, or null at end of file.
import java.io.BufferedReader;

// "java.io.File"
//   → Represents a file path on disk. Does NOT open or read anything by itself —
//     it is just a pointer to a location (like a street address, not the house itself).
//     We receive one as a parameter in loadQuestions().
import java.io.File;

// "java.io.FileInputStream"
//   → Opens a file and provides its contents as a stream of raw BYTES.
//     Cannot directly read text — needs to be wrapped in InputStreamReader
//     to decode bytes into characters using a specific encoding (UTF-8).
import java.io.FileInputStream;

// "java.io.IOException"
//   → A "checked exception" that must be either caught (try/catch) or declared
//     (throws IOException). Fires when file I/O fails: file missing, locked, etc.
//     "Checked" = the compiler forces you to handle it — you can't ignore it.
import java.io.IOException;

// "java.io.InputStreamReader"
//   → A BRIDGE between byte streams and character streams.
//     Wraps a FileInputStream and uses the given charset (UTF-8) to decode
//     raw bytes into Java characters. Lets us read text instead of raw numbers.
import java.io.InputStreamReader;

// "java.nio.charset.StandardCharsets"
//   → Provides pre-built Charset constants. We use StandardCharsets.UTF_8
//     which is the universal text encoding (supports all languages & symbols).
//     Using a constant avoids typos like "UTf-8" or "utf8".
import java.nio.charset.StandardCharsets;

// "java.util.ArrayList"
//   → A RESIZABLE array (part of Java's Collections Framework).
//     Unlike a normal array (fixed size), ArrayList grows automatically as
//     you add elements. We use it to collect lines and Question objects
//     without knowing in advance how many there will be.
import java.util.ArrayList;

// "java.util.List"
//   → An INTERFACE (a contract/promise) that ArrayList implements.
//     Declaring variables as "List" (the interface) rather than "ArrayList"
//     (the concrete class) is best practice — it keeps the code flexible.
//     If we ever replace ArrayList with a different list type, we only change
//     the "new ArrayList<>()" part, not every variable declaration.
import java.util.List;

// "public"    → accessible from other classes (QuizApp calls it).
// "class"     → declares a class blueprint.
// "QuizLoader"→ the class name. Contains only static methods — no objects
//               of QuizLoader are ever created. Call directly: QuizLoader.loadQuestions(...)
public class QuizLoader {

    // loadQuestions(File file)
    // "public"
    //   → QuizApp can call this method from outside QuizLoader.
    // "static"
    //   → Belongs to the class, not an instance. Called as QuizLoader.loadQuestions(...)
    //     without ever writing "new QuizLoader()". This works because we need only
    //     one shared "loader" — no per-object state is required.
    // "List<Question>"
    //   → The RETURN TYPE. This method sends back a List of Question objects to the caller.
    //     The "<Question>" part is called a GENERIC TYPE PARAMETER — it means the List
    //     can only hold Question objects (not Strings, not integers, only Questions).
    // "loadQuestions"
    //   → The method name.
    // "File file"
    //   → The PARAMETER: the caller passes a File object telling us which file to open.
    //     The File class is from java.io.File (imported above).
    //     Received from: QuizApp.java line 822 → loadAllQuestions() — call site inside that method (method itself at line 808).
    // "throws IOException"
    //   → If the file cannot be read, this method does NOT handle the error itself —
    //     it passes the IOException up to the caller (QuizApp) to handle.
    //
    // EXPECTED FILE FORMAT (repeating 7-line blocks inside Quiz_file.txt):
    //   Section X: <topic>      ← section header line (tracked as currentSection)
    //   Question N              ← starts a new question block
    //   <question text>         ← line i+1
    //   A. <option text>        ← line i+2
    //   B. <option text>        ← line i+3
    //   C. <option text>        ← line i+4
    //   D. <option text>        ← line i+5
    //   Correct Answer: <letter>← line i+6
    public static List<Question> loadQuestions(File file) throws IOException {

        // "List<Question> questions"
        //   → Declares a variable named "questions" that holds a list of Question objects.
        // "new ArrayList<Question>()"
        //   → Creates the actual ArrayList in memory. The "<Question>" again says
        //     "this list only holds Question objects". This is the list we fill and return.
        List<Question> questions = new ArrayList<Question>();

        // "List<String> lines"
        //   → A list that will hold every line of the text file as a String.
        // Why load ALL lines first?
        //   → So we can use an index (i) and look AHEAD (i+1, i+2, ...) to read
        //     a full 7-line question block at once. With direct stream reading we
        //     could only go forward one line at a time.
        List<String> lines = new ArrayList<String>();

        // THREE-LAYER WRAPPER CHAIN (read from inside out):
        //   1. "new FileInputStream(file)"
        //      → Opens the file at the given path and streams raw BYTES from it.
        //   2. "new InputStreamReader(..., StandardCharsets.UTF_8)"
        //      → Wraps the byte stream. Decodes bytes into CHARACTERS using UTF-8 encoding.
        //        StandardCharsets.UTF_8: the constant for the UTF-8 charset (no typo risk).
        //   3. "new BufferedReader(...)"
        //      → Wraps the character reader. Adds a BUFFER for speed and gives us
        //        the .readLine() method which reads one full line at a time.
        // "BufferedReader reader"
        //   → We store the outermost wrapper in "reader". All reading goes through it.
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));

        // "try { ... } finally { ... }"
        //   → Guarantees reader.close() runs even if an exception occurs mid-read.
        //     Without finally, a crash mid-loop could leave the file permanently locked.
        //   "try"     → attempt the code inside; if an exception occurs, jump to finally.
        //   "finally" → ALWAYS runs, success or failure.
        try {
            // "String line"
            //   → Local variable to hold each line as we read it.
            //     "String" = text type. The variable changes with each loop iteration.
            String line;

            // "while (condition) { ... }"
            //   → A LOOP that keeps running as long as the condition is true.
            // "(line = reader.readLine()) != null"
            //   → This does TWO things at once:
            //     1. "reader.readLine()" reads the next line and assigns it to "line".
            //     2. "!= null" checks if the result is not null.
            //        readLine() returns null when there are no more lines (end of file).
            //     The loop stops the moment readLine() returns null.
            while ((line = reader.readLine()) != null) {
                // ".trim()"
                //   → A String method that removes LEADING and TRAILING whitespace.
                //     "  hello  " → "hello". Keeps parsing clean regardless of indentation
                //     or accidental spaces in the quiz file.
                // ".add()"
                //   → ArrayList method. Appends the item to the END of the list.
                lines.add(line.trim());
            }
        } finally {
            // "reader.close()"
            //   → Closes the BufferedReader (which closes the InputStreamReader and
            //     FileInputStream underneath it). Releases the file lock back to the OS.
            //     Skipping this would leave the file locked until the program exits.
            reader.close();
        }

        // "String currentSection"
        //   → Tracks the most recently seen "Section X:" header line.
        //     When we create a Question object, we pass this so the question knows
        //     which section/topic it belongs to.
        //     Starts as "" (empty string) until we hit the first Section line.
        String currentSection = "";

        // "int i"
        //   → The INDEX variable: our position in the "lines" list.
        //     "int" = integer type (whole numbers). Starts at 0 (first element).
        int i = 0;

        // "while (i < lines.size())"
        //   → Keep looping as long as i is less than the total number of lines.
        //     "lines.size()" returns how many elements are in the list.
        //     "<" = less-than comparison operator, returns true or false.
        while (i < lines.size()) {

            // "lines.get(i)"
            //   → ArrayList method. Returns the element at position i (0-based index).
            //     Position 0 = first line, position 1 = second line, etc.
            String line = lines.get(i);

            // "line.isEmpty()"
            //   → String method. Returns true if the string has zero characters ("").
            //     We skip blank lines — they are just spacing in the quiz file.
            if (line.isEmpty()) {
                // "i++"   → increment operator. Adds 1 to i. Same as "i = i + 1".
                //            Moves to the next line.
                i++;
                // "continue" → skips the rest of this loop iteration and jumps
                //              back to the "while" condition check at the top.
                continue;
            }

            // "line.startsWith("Section ")"
            //   → String method. Returns true if the string BEGINS with "Section ".
            //     Identifies section header lines like "Section A: Arrays".
            //     We save the full line as currentSection so upcoming questions
            //     inherit this label.
            if (line.startsWith("Section ")) {
                currentSection = line; // update current section
                i++;
                continue; // nothing more to do with this line
            }

            // Detect the start of a 7-line question block.
            // "line.startsWith("Question ")"
            //   → True for lines like "Question 1", "Question 2", etc.
            // "i + 6 <= lines.size() - 1"
            //   → Safety check: makes sure there are at least 6 MORE lines after
            //     the "Question N" line. If not, the block is incomplete — skip it.
            //     This prevents an ArrayIndexOutOfBoundsException (reading past the end).
            if (line.startsWith("Question ") && i + 6 <= lines.size() - 1) {

                // "lines.get(i + 1)"
                //   → The line immediately AFTER "Question N" is the question text.
                //     e.g. "What is the correct way to declare an array in Java?"
                String questionText = lines.get(i + 1);

                // "new String[4]"
                //   → Creates a new String array with exactly 4 slots (indices 0–3).
                //     The 4 slots are for the A, B, C, D answer option texts.
                String[] options = new String[4];

                // "stripOptionPrefix(...)"
                //   → Our private helper method (defined below in THIS file).
                //     Removes the "A. " / "B. " prefix from an option line,
                //     leaving only the answer text.
                //     DEFINED IN: QuizLoader.java line 331 → stripOptionPrefix()
                //     lines.get(i+2) = the "A. ..." line
                //     lines.get(i+3) = the "B. ..." line
                //     lines.get(i+4) = the "C. ..." line
                //     lines.get(i+5) = the "D. ..." line
                options[0] = stripOptionPrefix(lines.get(i + 2)); // option A
                options[1] = stripOptionPrefix(lines.get(i + 3)); // option B
                options[2] = stripOptionPrefix(lines.get(i + 4)); // option C
                options[3] = stripOptionPrefix(lines.get(i + 5)); // option D

                // lines.get(i+6) = the "Correct Answer: B" line.
                String answerLine = lines.get(i + 6);

                // "parseCorrectAnswer(...)"
                //   → Our private helper method (defined below in THIS file).
                //     Extracts the single letter ('A','B','C','D') from the answer line.
                //     DEFINED IN: QuizLoader.java line 367 → parseCorrectAnswer()
                // "char correctAnswer"
                //   → Local variable. "char" = single character type.
                char correctAnswer = parseCorrectAnswer(answerLine);

                // Validate the parsed answer letter. If it is not A/B/C/D, the line
                // was malformed — skip this question block with a warning.
                // "!=" → "not equal to"
                // "&&" → logical AND (all four conditions must be true to enter the if)
                if (correctAnswer != 'A' && correctAnswer != 'B'
                        && correctAnswer != 'C' && correctAnswer != 'D') {
                    // "System.err.println(...)"
                    //   → Prints a warning message to the ERROR output stream.
                    //     System.err is like System.out but intended for error/warning messages.
                    //     The text appears in the console in red (in most IDEs).
                    // "+" → string concatenation: joins strings together into one string.
                    System.err.println("WARNING: Invalid correct answer '" + correctAnswer
                            + "' for question at line " + (i + 1) + " — question skipped.");
                    i += 7; // skip the entire 7-line block (i = i + 7)
                    continue;
                }

                // "new Question(currentSection, questionText, options, correctAnswer)"
                //   → Creates a NEW Question object using the data we just parsed.
                //     Calls the CONSTRUCTOR of the Question class.
                //     DEFINED IN: Question.java line 111 → public Question(...) constructor
                //
                // "questions.add(...)"
                //   → ArrayList method. Appends the new Question object to our list.
                questions.add(new Question(currentSection, questionText, options, correctAnswer));

                // "i += 7" → shorthand for "i = i + 7".
                //   Jump past all 7 lines of this question block to the next block.
                i += 7;
                continue;
            }

            // Any other line (file title, stray text) does not match any pattern above.
            // Just move past it.
            i++; // move to the next line
        }

        // "return questions"
        //   → "return" sends a value back to the caller.
        //     We hand the fully populated List of Question objects back to
        //     QuizApp.java → loadAllQuestions() which stores it in allQuestions.
        return questions;
    }

    // stripOptionPrefix(String optionLine)
    // "private"
    //   → Only code inside QuizLoader.java can call this method.
    //     It is an internal helper — the outside world doesn't need to know it exists.
    // "static"
    //   → No QuizLoader instance needed. Called directly inside loadQuestions().
    // "String"
    //   → Return type: sends back a String to the caller.
    // "stripOptionPrefix"
    //   → Method name. "strip" = remove. "OptionPrefix" = the "A. " label at the start.
    // "String optionLine"
    //   → Parameter: one raw line like "A. A variable that holds many values".
    //
    // PURPOSE: Remove the "A. " / "B. " / "C. " / "D. " label from the start
    //          of an option line so only the answer text remains.
    // Example:
    //   Input : "A. A variable that holds many values"
    //   Output: "A variable that holds many values"
    //   Called from: QuizLoader.java line 111 → loadQuestions() (4 times per question block)
    private static String stripOptionPrefix(String optionLine) {
        // "optionLine.length() >= 2"
        //   → .length() returns the number of characters in the String.
        //     We need at least 2 characters before we can safely check index 1.
        //     This prevents a StringIndexOutOfBoundsException on a very short/empty line.
        // "optionLine.charAt(1) == '.'"
        //   → .charAt(index) returns the character at the given position (0-based).
        //     Index 1 is the SECOND character. For "A. text", charAt(1) is '.'.
        //     "==" checks if it equals the dot character '.'.
        //     This confirms the line starts with the "X." option format.
        // "&&"
        //   → Logical AND: BOTH conditions must be true to enter the if block.
        if (optionLine.length() >= 2 && optionLine.charAt(1) == '.') {
            // "optionLine.substring(2)"
            //   → .substring(startIndex) returns everything FROM that index to the end.
            //     Index 2 is the third character (after "A."), so this skips "A.".
            // ".trim()"
            //   → Removes any leading space left after "A." (e.g. "A. text" → "text").
            return optionLine.substring(2).trim();
        }
        // If the line doesn't match the "X." format, return it as-is (no change).
        return optionLine;
    }

    // parseCorrectAnswer(String answerLine)
    // "private"  → internal helper, only used inside QuizLoader.java.
    // "static"   → no instance needed.
    // "char"     → returns a single character: 'A', 'B', 'C', 'D', or '?' on error.
    // "parseCorrectAnswer" → "parse" = analyse/extract data from text.
    // "String answerLine"  → e.g. "Correct Answer: B"
    //
    // PURPOSE: Extract the answer letter from the "Correct Answer: X" line.
    // Example:
    //   Input : "Correct Answer: b"
    //   Output: 'B'
    //   Called from: QuizLoader.java line 111 → loadQuestions() (once per question block)
    private static char parseCorrectAnswer(String answerLine) {
        // "answerLine.indexOf(':')"
        //   → .indexOf(char) searches the string for the given character and returns
        //     its position (index). Returns -1 if the character is not found.
        //     For "Correct Answer: B", the colon ':' is at some index.
        //     We need this index to know where the letter part starts.
        int colonIndex = answerLine.indexOf(':');

        // Ternary operator: "condition ? valueIfTrue : valueIfFalse"
        //   → A compact if-else that produces a value.
        // "colonIndex >= 0"
        //   → true if a colon was found (indexOf returns >= 0 when found, -1 when not).
        // "answerLine.substring(colonIndex + 1)"
        //   → Everything AFTER the colon. "+1" skips the colon itself.
        //     For "Correct Answer: B", this gives " B".
        // If no colon found, treat the whole line as the letter part (fallback).
        String letterPart = (colonIndex >= 0)
                ? answerLine.substring(colonIndex + 1)
                : answerLine;

        // ".trim()"
        //   → Remove surrounding whitespace. " B " → "B".
        letterPart = letterPart.trim();

        // "letterPart.isEmpty()"
        //   → If nothing came after the colon, return '?' as a sentinel value
        //     signalling "something went wrong". loadQuestions() will then skip
        //     this question with a warning.
        // "Character.toUpperCase(...)"
        //   → Converts the first character to uppercase so "b" and "B" both work.
        //     .charAt(0) → gets the first (index 0) character of the String.
        //     "char" returned by toUpperCase is what this method returns.
        return letterPart.isEmpty() ? '?' : Character.toUpperCase(letterPart.charAt(0));
    }
}
