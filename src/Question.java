// ============================================================
// FILE        : Question.java
// PURPOSE     : Data model for a single quiz question.
//               One Question object = one question from Quiz_file.txt.
//               This class does NOT display anything — it only holds
//               data and provides one logic check (isCorrect).
// CLASSES     : 1 total → Question
// USED BY     : QuizLoader.java — creates Question objects
//               QuizApp.java    — reads Question objects to display them
// TABLE OF CONTENTS (exact line numbers):
//   class Question          : line 32
//   Fields (section etc.)   : lines 58-90
//   Constructor Question()  : line 111
//   getSection()            : line 156
//   getQuestionText()       : line 168
//   getOptions()            : line 181
//   isCorrect()             : line 206
// ============================================================

// "public"
//   → Visibility modifier. Makes this class accessible from ANY other
//     class in the project (QuizLoader, QuizApp, Main can all use it).
//     Without "public", only classes in the same folder/package could use it.
// "class"
//   → Keyword that declares a new class. A class is a BLUEPRINT (template).
//     You cannot use a blueprint directly — you must create an OBJECT from it
//     by writing "new Question(...)". Think of a class like a cookie cutter
//     and objects like the actual cookies.
// "Question"
//   → The name of this class. Must exactly match the filename (Question.java).
//     Every object created from this class is called "a Question object".
public class Question {

    // ================================================================
    // FIELDS  (also called "instance variables" or "attributes")
    // ================================================================
    // A field is a variable that belongs to each OBJECT created from this class.
    // Every time QuizLoader writes "new Question(...)", Java allocates memory
    // and creates a fresh copy of ALL four fields for that specific question.
    // ================================================================

    // "private"
    //   → Visibility modifier. Means ONLY code inside this file (Question.java)
    //     can directly read or change this field. Code in QuizLoader.java or
    //     QuizApp.java CANNOT touch it directly — they must call the getter
    //     methods below. This protection is called ENCAPSULATION.
    // "final"
    //   → Modifier that means "set once, never changed". The value is assigned
    //     in the constructor and is locked forever after. This makes Question
    //     objects IMMUTABLE — their data never changes after creation.
    // "String"
    //   → A built-in Java type that holds a sequence of characters (text).
    //     Examples: "Section A:", "What is an array?", "A variable".
    // "section"
    //   → The variable name for this field. Stores which topic section this
    //     question belongs to. Example value: "Section A: Arrays".
    //     Read by QuizApp.java → startQuiz() to filter questions by topic.
    private final String section;

    // "private" → same as above: only Question.java can access directly.
    // "final"   → same as above: set once in constructor, never changed.
    // "String"  → text type.
    // "questionText"
    //   → The actual question sentence shown to the player on screen.
    //     Example: "Which keyword is used to create an array in Java?"
    //     Read by QuizApp.java → showQuestion() to update the question label.
    private final String questionText;

    // "private" → protected from outside access.
    // "final"   → assigned once, never reassigned.
    // "String[]"
    //   → An ARRAY of Strings. The square brackets "[]" mean "array of".
    //     This array holds exactly 4 elements: the text for options A, B, C, D.
    //     Index 0 = option A text, index 1 = option B, index 2 = option C, index 3 = option D.
    // "options"
    //   → The variable name. Stores the four answer choices for this question.
    //     Read by QuizApp.java → showQuestion() to fill the radio buttons.
    private final String[] options; // index 0=A, 1=B, 2=C, 3=D

    // "private" → protected from outside access.
    // "final"   → set once, never changed.
    // "char"
    //   → A primitive Java type that holds exactly ONE character.
    //     Unlike String (which can hold many characters), char holds just one.
    //     We store 'A', 'B', 'C', or 'D' here — the letter of the correct answer.
    //     Note: char literals use SINGLE quotes ('A'), String literals use DOUBLE quotes ("A").
    // "correctAnswer"
    //   → The variable name. Stores the letter of the right answer.
    //     Used internally by isCorrect() to check the player's choice.
    private final char correctAnswer; // always 'A', 'B', 'C', or 'D'

    // ================================================================
    // CONSTRUCTOR
    // ================================================================
    // A constructor is a SPECIAL METHOD that runs automatically when
    // someone writes "new Question(...)". Its job is to receive data
    // from the caller and store it in the fields above.
    // Rules: same name as the class, NO return type (not even void).
    // Called by: QuizLoader.java → loadQuestions() method
    // ================================================================

    // "public"
    //   → Anyone can call this constructor (QuizLoader calls it).
    // "Question"
    //   → Constructor name — MUST match the class name exactly.
    // Parameters (the values inside the parentheses):
    //   "String section"       → receives the section label from QuizLoader
    //   "String questionText"  → receives the question sentence from QuizLoader
    //   "String[] options"     → receives the array of 4 answer strings from QuizLoader
    //   "char correctAnswer"   → receives the correct letter from QuizLoader
    public Question(String section, String questionText, String[] options, char correctAnswer) {

        // "this"
        //   → Refers to the current OBJECT being constructed — the one "new Question()" is creating.
        //     "this.section" = the FIELD declared above (line ~34).
        //     "section"      = the PARAMETER that was passed into this constructor.
        //     We assign the incoming parameter value into the object's field.
        //     Without "this.", Java would think both refer to the same local parameter.
        this.section = section;

        // Same pattern: copy the incoming "questionText" parameter into the "questionText" FIELD.
        // "this.questionText" → the field on the left side of "=".
        // "questionText"      → the constructor parameter on the right side of "=".
        this.questionText = questionText;

        // "options.clone()"
        //   → Creates a COPY of the incoming array, not a reference to the original.
        //     If we just wrote "this.options = options", both variables would point to
        //     the SAME array in memory. If QuizLoader later changed that array,
        //     our stored options would change too — a dangerous bug.
        //     .clone() makes a separate copy so our data is safe. This is called
        //     DEFENSIVE COPYING and is part of good encapsulation practice.
        this.options = options.clone();

        // "char" is a primitive type — primitives are ALWAYS copied by value,
        // never by reference. So no .clone() is needed here. The value 'A' or 'B'
        // etc. is simply copied into the field directly.
        this.correctAnswer = correctAnswer;
    }

    // ================================================================
    // GETTER METHODS
    // ================================================================
    // A "getter" is a public method that returns the value of a private field.
    // They let OTHER classes READ the data without being able to CHANGE it.
    // There are no "setter" methods here, so once a Question is created,
    // its data can never be modified. (Immutable object.)
    // ================================================================

    // getSection()
    // "public"  → Any class can call this method (QuizApp calls it).
    // "String"  → Return type. This method hands back a String to the caller.
    // "getSection" → Method name. Convention: getters start with "get".
    // "()"      → No parameters needed — the method reads internal state only.
    // Called by: QuizApp.java line 915 → startQuiz() — filters questions by section prefix.
    public String getSection() {
        // "return" → sends the value back to whoever called this method.
        //            The caller (QuizApp) receives this String value.
        return section;
    }

    // getQuestionText()
    // "public"  → Any class can call this method (QuizApp calls it).
    // "String"  → Return type. This method hands back a String to the caller.
    // "getQuestionText" → Method name. Convention: getters start with "get".
    // "()"      → No parameters needed — the method reads internal state only.
    // Called by: QuizApp.java line 1012 → showQuestion() — sets the question label text on screen.
    public String getQuestionText() {
        // "return" → sends the value back to whoever called this method.
        //            The caller (QuizApp) receives this String value.
        return questionText; // hand the question sentence back to the caller
    }

    // getOptions()
    // "public"   → Any class can call this method (QuizApp calls it).
    // "String[]" → Return type. This method hands back an ARRAY of Strings (the 4 answer choices).
    //              The "[]" means "array of".
    // "getOptions" → Method name. Convention: getters start with "get".
    // "()"       → No parameters needed — the method reads internal state only.
    // Called by: QuizApp.java line 1024 → showQuestion() — fills the A/B/C/D radio button texts.
    public String[] getOptions() {
        // Return a CLONE (copy) of the array, not the real array itself.
        // Reason: if we returned the real array, the caller could do
        //   options[0] = "hacked!" and change our internal data — a security bug.
        // .clone() returns a fresh copy so the caller can do whatever they want
        // with it without affecting the Question object's stored data.
        // "return" → sends the cloned String[] back to whoever called this method.
        //            The caller (QuizApp) receives this array.
        return options.clone(); // defensive copy — same reason as in the constructor
    }

    // ================================================================
    // LOGIC METHOD
    // ================================================================

    // isCorrect(char chosenLetter)
    // "public"  → QuizApp can call this method.
    // "boolean" → Return type. A boolean holds only two values: true or false.
    //             true  = the player chose the right answer.
    //             false = the player chose a wrong answer.
    // "isCorrect" → Method name. Describes what it does: checks if a chosen letter is correct.
    // "char chosenLetter"
    //   → PARAMETER. "char" = single-character primitive type.
    //     "chosenLetter" = the letter the player selected (e.g. 'B' or 'b').
    // Called by: QuizApp.java line 1108 → handleNext() — decides whether to add a point to the score.
    public boolean isCorrect(char chosenLetter) {
        // "Character"
        //   → A built-in Java class that provides utility methods for working with char values.
        // ".toUpperCase(chosenLetter)"
        //   → Converts the char to uppercase. 'b' becomes 'B', 'A' stays 'A'.
        //     This means the check works whether the player types 'b' or 'B'.
        // "=="
        //   → The equality operator. Returns true if both sides have the same value.
        //     Here: is the (uppercased) chosen letter equal to the stored correct answer?
        // "correctAnswer"
        //   → The private field stored in this object (always 'A', 'B', 'C', or 'D').
        // "return"
        //   → Sends the resulting boolean (true/false) back to whoever called this method.
        //     The caller (QuizApp) receives this true/false value.
        return Character.toUpperCase(chosenLetter) == correctAnswer;
    }
}
