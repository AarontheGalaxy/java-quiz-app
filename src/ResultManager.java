// ============================================================
// FILE        : ResultManager.java
// PURPOSE     : Saves the player's quiz result to a text file on disk.
//               This is the ONLY class responsible for WRITING files.
//               It appends each new result to the end of the file so
//               previous results are never overwritten.
// CLASSES     : 1 total → ResultManager
// USED BY     : QuizApp.java → finishQuiz() calls ResultManager.saveResult()
// WRITES TO   : results/quiz_result.txt
// TABLE OF CONTENTS (exact line numbers):
//   class ResultManager    : line 77
//   Constant  RESULT_FILE  : line 94
//   resolveResultFile()    : line 125
//   saveResult()           : line 179
//   Called from: QuizApp.java line 1193 → finishQuiz() (method itself at line 1173)
// ============================================================

// "import"
//   → Keyword that tells Java "I want to use a class from another package."
//     Java's standard library is split into packages (folders of related classes).
//     Without import, you would have to write the full path every time, e.g.
//     java.io.File instead of just File. import lets us use the short name.

// "java.io.File"
//   → Represents a FILE PATH on disk. It does NOT open or read the file —
//     it is just a description of WHERE the file is (like an address).
//     Example: new File("results/quiz_result.txt") points to that path.
import java.io.File;

// "java.io.FileOutputStream"
//   → Opens a file for WRITING raw bytes. The second argument in the constructor
//     controls append mode: true = add to the end, false = overwrite from start.
//     We always pass true so old results are kept.
import java.io.FileOutputStream;

// "java.io.IOException"
//   → A "checked exception" that Java FORCES us to handle whenever we do file I/O.
//     "Checked" means the compiler will not compile the code unless we either
//     catch it (try/catch) or declare we throw it (throws IOException).
//     It fires when: file not found, disk full, permission denied, etc.
import java.io.IOException;

// "java.io.OutputStreamWriter"
//   → A BRIDGE that converts text (characters) into bytes using a specific encoding.
//     We wrap FileOutputStream with this so we can write Strings instead of raw bytes.
//     Think of it as a translator: text → bytes → file.
import java.io.OutputStreamWriter;

// "java.io.Writer"
//   → An INTERFACE (a contract) that OutputStreamWriter implements.
//     Declaring our variable as "Writer" (the interface) instead of
//     "OutputStreamWriter" (the concrete class) is best practice —
//     our code depends on the contract, not the specific implementation.
import java.io.Writer;

// "java.nio.charset.StandardCharsets"
//   → Provides ready-made encoding constants. We use StandardCharsets.UTF_8
//     which is the most universal text encoding — supports all languages and symbols.
import java.nio.charset.StandardCharsets;

// "java.text.SimpleDateFormat"
//   → Formats a Date object into a human-readable String using a pattern.
//     Pattern "yyyy-MM-dd HH:mm:ss" → "2024-06-01 14:35:22"
//     yyyy=4-digit year, MM=month, dd=day, HH=hour(24h), mm=minutes, ss=seconds.
import java.text.SimpleDateFormat;

// "java.util.Date"
//   → Represents a specific moment in time. "new Date()" captures RIGHT NOW.
//     We pass it to SimpleDateFormat.format() to get a timestamp string.
import java.util.Date;

// "public"  → This class is accessible from other classes (QuizApp uses it).
// "class"   → Declares a new class blueprint.
// "ResultManager" → The name of this class. Contains only static methods —
//                   no object of ResultManager is ever created. It is a
//                   "utility class": you call its methods directly on the class name.
public class ResultManager {

    // "private static final"
    //   → "private" : only code inside ResultManager.java can access this constant.
    //     "static"  : belongs to the CLASS itself, not to any specific object.
    //                 It exists before any ResultManager method is called.
    //     "final"   : the reference cannot be reassigned after it is set.
    //                 Constants are named in ALL_CAPS_WITH_UNDERSCORES by convention.
    // "File"
    //   → Type: a java.io.File object (imported above). Represents a path on disk.
    //     It does NOT open or write the file — it is just an address (like a street address).
    // "RESULT_FILE"
    //   → The constant name. Holds the path where quiz results are saved.
    //     Used in saveResult() to open the file for appending.
    //     DEFINED BY: resolveResultFile() below, which checks whether the IDE's
    //     working directory is the project root or the QuizApp/ subfolder,
    //     so the file is always written to the correct location.
    private static final File RESULT_FILE = resolveResultFile();

    // resolveResultFile()
    // ---------------------------------------------------------------
    // PURPOSE : Determines the correct path for "results/quiz_result.txt"
    //           at runtime, regardless of which folder the IDE uses as the
    //           working directory when the program is launched.
    //
    // PROBLEM : Java resolves relative paths from the working directory —
    //           the folder the JVM was launched from. Different IDEs set
    //           this differently. If the working directory is the project
    //           root (one level above QuizApp/), writing to "results/..."
    //           would create a results folder in the wrong location.
    //
    // SOLUTION: Check whether a "QuizApp" subfolder exists in the working
    //           directory. If it does, the working dir is the project root,
    //           so prefix the path with "QuizApp/". Otherwise the working
    //           dir is already QuizApp/, and the plain relative path works.
    //
    // RETURNS : File → the File object pointing to quiz_result.txt.
    //           Called once at class-load time to initialize RESULT_FILE.
    // ---------------------------------------------------------------
    // "private"
    //   → Only used inside ResultManager. No other class needs to call this.
    // "static"
    //   → Called at class-load time (before any method is invoked) to
    //     initialize the static constant RESULT_FILE, so it must be static.
    // "File"
    //   → Return type. This method hands back a java.io.File object.
    // "resolveResultFile()"
    //   → No parameters needed — it derives the path from the runtime environment.
    private static File resolveResultFile() {

        // "new File("QuizApp")"
        //   → Creates a File object pointing to a folder named "QuizApp" relative
        //     to the current working directory. Does NOT create anything on disk.
        // "File quizAppDir"
        //   → Local variable. Used only to check whether this folder exists.
        File quizAppDir = new File("QuizApp");

        // "quizAppDir.isDirectory()"
        //   → Returns true if "QuizApp" exists on disk AND is a folder (not a file).
        //     If true, the working directory is the project root (one level above QuizApp/).
        //     We must therefore include "QuizApp/" in the result path so the file
        //     is written inside the correct project subfolder.
        if (quizAppDir.isDirectory()) {

            // "new File(quizAppDir, "results/quiz_result.txt")"
            //   → Two-argument File constructor.
            //     First argument  : parent directory (the QuizApp/ folder).
            //     Second argument : child path inside that directory.
            //     Result          : QuizApp/results/quiz_result.txt — the correct location
            //                       when the working dir is the project root.
            // "return"
            //   → Exits the method immediately and hands back this File object.
            return new File(quizAppDir, "results/quiz_result.txt");
        }

        // Working directory is already QuizApp/, so the plain relative path is correct.
        // saveResult() will create the "results/" subfolder automatically if it does
        // not yet exist (via resultsDir.mkdirs() further down in saveResult()).
        return new File("results/quiz_result.txt");
    }

    // saveResult(...)
    // "public"
    //   → QuizApp can call this method from outside this class.
    // "static"
    //   → Called directly on the class: ResultManager.saveResult(...)
    //     No object (instance) of ResultManager is needed.
    // "void"
    //   → Return type. "void" means this method does NOT return any value.
    //     It just performs an action (writing to file) and finishes.
    // "saveResult"
    //   → The method name. Describes what it does: saves a quiz result.
    // Parameters:
    //   "String playerName" → the name the user typed before the quiz
    //   "String topic"      → the topic chosen (e.g. "Arrays")
    //   "int score"         → number of correct answers
    //                         "int" = integer type, holds whole numbers (no decimals)
    //   "int total"         → total number of questions in the quiz
    // "throws IOException"
    //   → Declares that this method might throw an IOException if writing fails.
    //     The caller (QuizApp → finishQuiz()) must catch it with try/catch.
    //     Called from: QuizApp.java → finishQuiz() method
    public static void saveResult(String playerName, String topic, int score, int total)
            throws IOException {

        // "RESULT_FILE.getParentFile()"
        //   → getParentFile() returns the PARENT DIRECTORY of the file as a File object.
        //     For "results/quiz_result.txt", the parent is the "results" folder.
        //     We need this so we can check if the folder exists and create it if not.
        File resultsDir = RESULT_FILE.getParentFile();

        // "resultsDir != null"
        //   → Safety check. getParentFile() returns null if the File has no parent
        //     (e.g. if it were just "quiz_result.txt" with no folder prefix).
        //     "!=" means "is NOT equal to". We only proceed if resultsDir is not null.
        // "&&"
        //   → The logical AND operator. BOTH conditions must be true for the block to run.
        //     Left side: the parent directory exists as a non-null value.
        //     Right side: it does not yet exist on disk.
        // "!resultsDir.exists()"
        //   → .exists() returns true if the folder already exists on disk.
        //     "!" is the NOT operator — flips true to false and vice versa.
        //     So "!resultsDir.exists()" means "the folder does NOT exist yet".
        if (resultsDir != null && !resultsDir.exists()) {
            // "resultsDir.mkdirs()"
            //   → Creates the "results" folder on disk (and any missing parent folders).
            //     mkdirs() (plural s) vs mkdir() (no s):
            //       mkdir()  → creates ONE folder, fails if parent folders are missing.
            //       mkdirs() → creates the folder AND any missing parent folders. Safer.
            resultsDir.mkdirs();
        }

        // Calculate wrong answers: total questions minus correct answers.
        // "int" → integer type. Stores whole numbers (no decimal point).
        // "wrong" → local variable (lives only inside this method).
        int wrong = total - score;

        // "new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")"
        //   → Creates a formatter with the given date/time pattern.
        //     yyyy = 4-digit year, MM = 2-digit month, dd = 2-digit day
        //     HH   = hour in 24h format, mm = minutes, ss = seconds
        // ".format(new Date())"
        //   → new Date() captures the CURRENT date and time at this exact moment.
        //     .format() converts that Date object into a String using the pattern above.
        //     Example result: "2024-06-01 14:35:22"
        // "String timestamp"
        //   → Local variable that stores the formatted date/time text.
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        // Building the writer chain (two layers):
        // INNER: "new FileOutputStream(RESULT_FILE, true)"
        //   → Opens RESULT_FILE for writing raw bytes.
        //     Second argument "true" = APPEND MODE: new data is added to the END
        //     of the file. If "false", every save would erase all previous results.
        // OUTER: "new OutputStreamWriter(..., StandardCharsets.UTF_8)"
        //   → Wraps the FileOutputStream. Converts Strings (text) into UTF-8 bytes
        //     before sending them to the FileOutputStream.
        // "Writer writer"
        //   → We declare the variable type as "Writer" (the interface) for flexibility.
        //     The actual object is an OutputStreamWriter, but we only need Writer's methods.
        Writer writer = new OutputStreamWriter(
                new FileOutputStream(RESULT_FILE, true), StandardCharsets.UTF_8);

        // "try { ... } finally { ... }"
        //   → try   : run the code inside and catch any errors.
        //     finally: ALWAYS runs, even if an exception (error) was thrown.
        //     Purpose: guarantee that writer.close() is called no matter what.
        //     If we skip close(), the file may stay locked or the last bytes
        //     may never actually reach the disk (they could be stuck in a buffer).
        try {
            // "writer.write(String)"
            //   → Writes a String to the file. The string goes into an internal
            //     buffer first; it is flushed to disk when the writer is closed.
            // "System.lineSeparator()"
            //   → Returns the correct newline character(s) for the current OS.
            //     Windows: "\r\n"   macOS/Linux: "\n"
            //     Using this instead of hard-coding "\n" keeps the result file
            //     readable on any operating system.
            // The "+" operator on Strings: called STRING CONCATENATION.
            //   Joins two strings into one. "Name: " + "Alice" → "Name: Alice".
            writer.write("Date: "            + timestamp             + System.lineSeparator());
            writer.write("Name: "            + playerName            + System.lineSeparator());
            writer.write("Topic: "           + topic                 + System.lineSeparator());
            writer.write("Total Questions: " + total                 + System.lineSeparator());
            writer.write("Correct Answers: " + score                 + System.lineSeparator());
            writer.write("Wrong Answers: "   + wrong                 + System.lineSeparator());
            writer.write("Final Score: "     + score + " / " + total + System.lineSeparator());
            // A visual separator line so each result block is easy to read in the file.
            writer.write("----------------------------------------"  + System.lineSeparator());
        } finally {
            // "writer.close()"
            //   → Flushes any data still sitting in the internal buffer out to disk,
            //     then releases the file handle (tells the OS we are done with the file).
            //     Without this, the last lines written might never appear in the file.
            writer.close();
        }
    }
}
