// ============================================================
// FILE        : QuizApp.java
// PURPOSE     : The main GUI window. Builds all visual panels,
//               handles all button clicks, filters questions by topic,
//               tracks the score, and shows the result at the end.
// CLASSES     : 1 total → QuizApp (extends JFrame → IS a window)
// USES:
//   Question.java      → data objects read to display on screen
//   QuizLoader.java    → loads all questions from disk at startup
//   ResultManager.java → saves the result to disk when quiz ends
// TABLE OF CONTENTS (exact line numbers):
//   class QuizApp              : line 175
//   Constant  QUESTIONS_FILE   : line 200
//   resolveQuestionsFile()     : line 230
//   Constant  SECTIONS         : line 350
//   Field     allQuestions     : line 371
//   Field     currentQuestions : line 376
//   Field     currentIndex     : line 383
//   Field     score            : line 388
//   Field     playerName       : line 393
//   Field     currentTopicName : line 398
//   Field     cardLayout       : line 411
//   Field     mainPanel        : line 416
//   Field     sectionLabel     : line 421
//   Field     questionLabel    : line 426
//   Field     optionButtons    : line 434
//   Field     optionGroup      : line 439
//   Field     nextButton       : line 445
//   Field     progressLabel    : line 449
//   Constructor QuizApp()      : line 463
//   buildMenuPanel()           : line 720
//   loadAllQuestions()         : line 808
//   startQuiz()                : line 864
//   escapeHtml()               : line 958
//   showQuestion()             : line 981
//   handleNext()               : line 1077
//   getSelectedAnswer()        : line 1141
//   finishQuiz()               : line 1173
// CROSS-FILE REFERENCES:
//   → QuizLoader.loadQuestions()  : QuizLoader.java    line 111  (called at QuizApp line 822)
//   → ResultManager.saveResult()  : ResultManager.java line 179  (called at QuizApp line 1193)
//   → Question.getSection()       : Question.java      line 156  (called at QuizApp line 915)
//   → Question.getQuestionText()  : Question.java      line 168  (called at QuizApp line 1012)
//   → Question.getOptions()       : Question.java      line 181  (called at QuizApp line 1024)
//   → Question.isCorrect()        : Question.java      line 206  (called at QuizApp line 1108)
// ============================================================

// --- IMPORTS ---
// Each "import" line makes one class from Java's library available
// in this file using its short name (e.g. "JButton" instead of
// "javax.swing.JButton"). Without imports we'd need the full path every time.

// "javax.swing.BorderFactory"
//   → A factory class that creates Border objects used for padding/decoration
//     around panels. We use createEmptyBorder() to add invisible spacing.
import javax.swing.BorderFactory;

// "javax.swing.ButtonGroup"
//   → Groups multiple JRadioButton objects together so that selecting one
//     AUTOMATICALLY deselects all others in the same group.
//     Does not draw anything — it is purely a logical grouping mechanism.
import javax.swing.ButtonGroup;

// "javax.swing.JButton"
//   → A clickable push button (rectangular). Used for: Next, Finish,
//     Back to Menu, topic buttons in the menu, and Exit.
//     "J" prefix = Swing component (all visible Swing components start with J).
import javax.swing.JButton;

// "javax.swing.JFrame"
//   → The TOP-LEVEL WINDOW class in Swing. Provides the window frame,
//     title bar, minimize/maximize/close buttons, and a content area.
//     QuizApp EXTENDS JFrame, meaning QuizApp IS a window.
import javax.swing.JFrame;

// "javax.swing.JLabel"
//   → A NON-INTERACTIVE text display component. The user can read it
//     but cannot click or type into it. Used for: question text,
//     section name, and the progress counter ("Question 3 of 10").
import javax.swing.JLabel;

// "javax.swing.JOptionPane"
//   → Provides ready-made POP-UP DIALOGS without building them manually.
//     showInputDialog()  → text-input dialog (used for player name)
//     showConfirmDialog()→ Yes/No dialog (used for "quit quiz?" confirmation)
//     showMessageDialog()→ informational/error message (used for result + errors)
import javax.swing.JOptionPane;

// "javax.swing.JPanel"
//   → A general-purpose CONTAINER that holds and arranges other components.
//     Think of it as a transparent rectangle. Almost every visible "area"
//     of the window is a JPanel with a layout manager applied to it.
import javax.swing.JPanel;

// "javax.swing.JRadioButton"
//   → A circular toggle button (○ / ●). Four of these represent the
//     A / B / C / D answer choices. When grouped in a ButtonGroup,
//     clicking one automatically unchecks the previously selected one.
import javax.swing.JRadioButton;

// "javax.swing.SwingConstants"
//   → An interface that defines integer constants for alignment.
//     SwingConstants.LEFT   → align text to the left inside a label.
//     SwingConstants.RIGHT  → align text to the right inside a label.
//     SwingConstants.CENTER → centre the text horizontally.
import javax.swing.SwingConstants;

// "java.awt.BorderLayout"
//   → A LAYOUT MANAGER that divides a panel into 5 named regions:
//     NORTH (top), SOUTH (bottom), WEST (left), EAST (right), CENTER (middle).
//     The CENTER region stretches to fill whatever space the other four leave.
//     "java.awt" = Java's older Abstract Window Toolkit graphics package.
import java.awt.BorderLayout;

// "java.awt.CardLayout"
//   → A LAYOUT MANAGER that stacks multiple panels like a deck of cards.
//     Only ONE panel is visible at a time. We use it to switch between
//     the "menu" card and the "quiz" card with cardLayout.show().
import java.awt.CardLayout;

// "java.awt.Font"
//   → Describes a text style: family name, style (BOLD/PLAIN/ITALIC), and size.
//     Applied to JLabel and JButton via .setFont() to control how text looks.
//     Font.BOLD  = bold text.   Font.PLAIN = normal (not bold, not italic).
import java.awt.Font;

// "java.awt.GridLayout"
//   → A LAYOUT MANAGER that arranges components in a grid of rows × columns.
//     Every cell is the same size. Used for the 4 option radio buttons
//     and the 5 topic buttons + subtitle + exit in the menu.
import java.awt.GridLayout;

// "java.awt.event.ActionEvent"
//   → An object Swing creates AUTOMATICALLY when a button is clicked.
//     It carries information about the event (which button, when, modifiers).
//     We receive it in actionPerformed() but usually don't need its data here.
import java.awt.event.ActionEvent;

// "java.awt.event.ActionListener"
//   → An INTERFACE with one method: actionPerformed(ActionEvent e).
//     We implement it (anonymously, inline) for every button to define
//     what happens when that button is clicked. This is the EVENT LISTENER pattern.
import java.awt.event.ActionListener;

// "java.io.File"
//   → Represents a file path on disk. Not a file reader — just an address.
//     We use it to point to the questions file path.
import java.io.File;

// "java.io.IOException"
//   → Checked exception for file I/O failures. We catch it in two places:
//     loadAllQuestions() and finishQuiz().
import java.io.IOException;

// "java.util.ArrayList"
//   → A resizable list. We use it to hold all questions and the filtered subset.
import java.util.ArrayList;

// "java.util.List"
//   → The interface that ArrayList implements. We declare variables as List
//     (the interface) rather than ArrayList (the concrete class) — best practice.
import java.util.List;

// "public"
//   → This class is accessible from Main.java and any other class.
// "class"
//   → Declares a class blueprint.
// "QuizApp"
//   → The class name (matches filename: QuizApp.java).
// "extends JFrame"
//   → INHERITANCE keyword. QuizApp inherits ALL behaviour from JFrame.
//     This means QuizApp IS a window — it gets setTitle(), setSize(),
//     setVisible(), add(), setDefaultCloseOperation(), etc. for free.
//     We only need to ADD quiz-specific behaviour on top of what JFrame already does.
public class QuizApp extends JFrame {

    // ================================================================
    // CONSTANTS
    // ================================================================

    // "private"  → only QuizApp.java needs to know this value.
    // "static"   → belongs to the CLASS, not to any object instance.
    //              There is only one questions file, so one shared constant makes sense.
    // "final"    → value is set here and can NEVER be changed at runtime. A constant.
    //              Convention: constant names are written in ALL_CAPS_WITH_UNDERSCORES.
    // "private static final"
    //   → "private" : only code inside QuizApp.java can access this constant.
    //     "static"  : belongs to the CLASS itself, not to any specific object.
    //                 It exists before any QuizApp window is created.
    //     "final"   : the reference cannot be reassigned after it is set.
    //                 Constants are named in ALL_CAPS_WITH_UNDERSCORES by convention.
    // "File"
    //   → Type: a java.io.File object. Represents a path on disk.
    //     It does NOT open or read the file — it is just an address (like a street address).
    // "QUESTIONS_FILE"
    //   → The constant name. Holds the path to the quiz question file.
    //     Used in loadAllQuestions() to tell QuizLoader which file to open.
    //     DEFINED BY: resolveQuestionsFile() below, which searches several locations
    //     to find the file regardless of which folder the IDE uses as working directory.
    private static final File QUESTIONS_FILE = resolveQuestionsFile();

    // resolveQuestionsFile()
    // ---------------------------------------------------------------
    // PURPOSE : Finds the quiz question file (Quiz_file.txt) at runtime,
    //           even when the IDE or operating system sets the working
    //           directory to a parent folder rather than the QuizApp/ folder.
    //
    // PROBLEM : Java resolves relative paths (e.g. "questions/Quiz_file.txt")
    //           from the working directory — the folder the JVM was launched from.
    //           Different IDEs set this differently, so a hard-coded relative
    //           path would fail on some machines.
    //
    // SOLUTION: Try several candidate paths in order and return the first one
    //           that actually exists on disk. Fall back to the plain relative
    //           path only if nothing is found (so the error message still shows
    //           a meaningful path).
    //
    // RETURNS : File → the File object pointing to Quiz_file.txt.
    //           Called once at class-load time to initialise QUESTIONS_FILE.
    // ---------------------------------------------------------------
    // "private"
    //   → Only used inside QuizApp. External classes have no reason to call this.
    // "static"
    //   → Called at class-load time (before any QuizApp object exists) to initialise
    //     the static constant QUESTIONS_FILE, so this method must also be static.
    // "File"
    //   → Return type. This method hands back a java.io.File object.
    // "resolveQuestionsFile()"
    //   → No parameters needed — it derives every path from the runtime environment.
    private static File resolveQuestionsFile() {

        // "String[]"
        //   → A one-dimensional array of String objects.
        // "candidates"
        //   → The variable name. Holds every relative path we want to try, in order.
        //     Element 0: standard case — IDE working dir is already QuizApp/.
        //     Element 1: VS Code / IntelliJ case — working dir is the project root,
        //                one level above QuizApp/, so we must include "QuizApp/" prefix.
        String[] candidates = {
            "questions/Quiz_file.txt",
            "QuizApp/questions/Quiz_file.txt",
        };

        // "for (String path : candidates)"
        //   → An ENHANCED FOR loop (also called "for-each").
        //     Iterates over every element in the candidates array one by one.
        //     "String path" → loop variable; holds the current element each iteration.
        for (String path : candidates) {

            // "new File(path)"
            //   → Creates a File object pointing to the current candidate path.
            //     Does NOT open or read the file — just describes the location.
            // "File f"
            //   → Local variable. Lives only inside this loop iteration.
            File f = new File(path);

            // "f.exists()"
            //   → Returns true if a file (or folder) actually exists at that path on disk.
            //     Returns false if the path points to nothing.
            // "return f"
            //   → Immediately exits the method and hands back this File object.
            //     The loop stops as soon as a real file is found.
            if (f.exists()) return f;
        }

        // If neither working-directory candidate was found, try locating the file
        // relative to the folder that contains the compiled .class files (or the .jar).
        // This covers cases where the IDE places compiled output in a temp folder
        // several levels away from the project root.
        //
        // "try { ... } catch (Exception ignored) { }"
        //   → "try"     : attempt the block; if any exception is thrown, jump to catch.
        //     "catch"   : intercept any Exception (broad catch — covers URI errors,
        //                 security denials, null pointers, etc.).
        //     "ignored" : the exception variable name. We deliberately do nothing with it —
        //                 if this fallback fails we simply continue to the final return.
        try {
            // "QuizApp.class.getProtectionDomain().getCodeSource().getLocation()"
            //   → A chain of calls that returns a URL pointing to the folder (or .jar file)
            //     that contains the compiled QuizApp.class bytecode.
            //     .getProtectionDomain() → security domain that "owns" this class.
            //     .getCodeSource()       → where the class was loaded FROM (folder or jar).
            //     .getLocation()         → that location as a java.net.URL.
            // "java.net.URL loc"
            //   → Local variable holding the URL of the class source location.
            //     Written with the full package path (java.net.URL) so no extra import is needed.
            java.net.URL loc = QuizApp.class.getProtectionDomain().getCodeSource().getLocation();

            // "new File(loc.toURI())"
            //   → Converts the URL (e.g. file:/Users/.../out/) into a java.io.File object
            //     so we can use standard file-navigation methods like getParentFile().
            //     .toURI() is needed because File's constructor does not accept a URL directly —
            //     it needs a URI (Uniform Resource Identifier).
            // "File base"
            //   → Starting point for our upward directory search.
            File base = new File(loc.toURI());

            // "!base.isDirectory()"
            //   → isDirectory() returns true if "base" is a folder, false if it is a file
            //     (e.g. a .jar archive). "!" is the NOT operator.
            //     If base is a .jar file we step up to its PARENT folder, because
            //     the questions/ folder sits beside the jar, not inside it.
            // "base.getParentFile()"
            //   → Returns the parent directory of base as a new File object.
            if (!base.isDirectory()) base = base.getParentFile();

            // Walk up the directory tree up to 4 levels, checking each level for
            // a "questions/Quiz_file.txt" sub-path.
            // "int i = 0; i < 4; i++"
            //   → Standard counting for-loop. "i" starts at 0 and increments by 1
            //     each iteration until it reaches 4 (exclusive). Maximum 4 parent levels.
            for (int i = 0; i < 4; i++) {

                // "new File(base, "questions/Quiz_file.txt")"
                //   → Two-argument File constructor: first argument is the PARENT directory,
                //     second is the CHILD path. Equivalent to base + "/" + "questions/Quiz_file.txt".
                File f = new File(base, "questions/Quiz_file.txt");
                if (f.exists()) return f;

                // "base.getParentFile()"
                //   → Move one level UP in the directory tree and try again next iteration.
                base = base.getParentFile();

                // "base == null"
                //   → getParentFile() returns null when we have already reached the
                //     filesystem root (e.g. "/" on macOS/Linux, "C:\" on Windows).
                //     If we hit the root without finding the file, stop searching.
                // "break"
                //   → Exits the for-loop immediately. Execution continues after the loop.
                if (base == null) break;
            }
        } catch (Exception ignored) {}

        // Last resort: return the plain relative path.
        // The file will not be found here, but the path string is used in the
        // error dialog (loadAllQuestions → catch block) to tell the user what
        // the program was looking for.
        return new File("questions/Quiz_file.txt");
    }

    // "String[][]"
    //   → A TWO-DIMENSIONAL array of Strings (a table / array of arrays).
    //     Each row = one topic. Each row has 2 columns:
    //       column 0 → display name shown on the menu button   (e.g. "Arrays")
    //       column 1 → section prefix used to filter questions (e.g. "Section A:")
    // "SECTIONS"
    //   → The constant name. Used in buildMenuPanel() to create the topic buttons
    //     and in startQuiz() to know which prefix to filter by.
    // "private static final" → same reasons as QUESTIONS_FILE above.
    private static final String[][] SECTIONS = {
        {"Arrays",                              "Section A:"},
        {"Loops",                               "Section B:"},
        {"Conditional Statements",              "Section C:"},
        {"Functions / Methods",                 "Section D:"},
        {"Object-Oriented Programming Basics",  "Section E:"}
    };

    // ================================================================
    // INSTANCE FIELDS  (the "state" of the running quiz)
    // ================================================================
    // Unlike static fields (which are shared), instance fields belong to
    // each QuizApp OBJECT. Since we create only one QuizApp, there is only
    // one copy of each field.

    // "private"        → only QuizApp.java methods can access these directly.
    // "List<Question>" → a list that can hold only Question objects.
    //                    The "<Question>" part is a GENERIC TYPE — it tells Java
    //                    at compile time what type of objects the list contains.
    // "allQuestions"   → holds EVERY question loaded from Quiz_file.txt (all sections).
    //                    Populated once in loadAllQuestions() at startup.
    private List<Question> allQuestions;

    // "currentQuestions"
    //   → The FILTERED subset of questions for the currently chosen topic.
    //     Repopulated each time the player starts a new quiz in startQuiz().
    private List<Question> currentQuestions;

    // "int"
    //   → Integer type. Holds whole numbers (no decimal point): ...-2, -1, 0, 1, 2...
    // "currentIndex"
    //   → Which question is currently on screen (0 = first question, 1 = second, etc.).
    //     Incremented in handleNext() each time the player clicks Next.
    private int currentIndex;

    // "score"
    //   → Number of questions the player has answered correctly so far.
    //     Starts at 0, incremented in handleNext() when isCorrect() returns true.
    private int score;

    // "String"    → text type.
    // "playerName"→ the name the player typed in the input dialog before starting.
    //               Stored here so ResultManager.saveResult() can use it later.
    private String playerName;

    // "currentTopicName"
    //   → The display name of the chosen topic (e.g. "Arrays").
    //     Shown in the quiz header label and written to the result file.
    private String currentTopicName;

    // ================================================================
    // GUI COMPONENT FIELDS
    // These fields are declared here (not inside a method) so that
    // every method in QuizApp can access and update them.
    // "final" = set once in the constructor, never reassigned afterwards.
    // ================================================================

    // "CardLayout"   → the layout manager type (imported above).
    // "cardLayout"   → our instance of CardLayout. Controls which panel is visible.
    //                  cardLayout.show(mainPanel, "menu") → show menu.
    //                  cardLayout.show(mainPanel, "quiz") → show quiz screen.
    private final CardLayout cardLayout;

    // "JPanel"    → a Swing container (imported above).
    // "mainPanel" → the single root panel that holds BOTH the menu panel and quiz panel.
    //               Uses cardLayout to show only one at a time (like flipping a card).
    private final JPanel mainPanel;

    // "JLabel"       → non-interactive text component (imported above).
    // "sectionLabel" → displays the current topic name in the top-left of the quiz screen.
    //                  Updated in showQuestion() each time a new question is shown.
    private final JLabel sectionLabel;

    // "questionLabel" → displays the actual question text below the section name.
    //                   Updated in showQuestion(). Text is wrapped in <html> tags
    //                   so long questions word-wrap instead of being cut off.
    private final JLabel questionLabel;

    // "JRadioButton[]"
    //   → An ARRAY of JRadioButton objects. The "[]" means array.
    //     Size 4: one radio button for each answer choice A, B, C, D.
    // "optionButtons"
    //   → The 4 radio buttons shown on screen. Their text is updated in showQuestion().
    //     The player clicks one of these to select their answer.
    private final JRadioButton[] optionButtons;

    // "ButtonGroup"   → logical grouping (imported above). No visual appearance.
    // "optionGroup"   → groups all 4 radio buttons so only one can be selected at a time.
    //                   When the player clicks option B, option A automatically deselects.
    private final ButtonGroup optionGroup;

    // "JButton"     → clickable push button (imported above).
    // "nextButton"  → the "Next" / "Finish" button at the bottom right.
    //                 Label changes to "Finish" when the last question is displayed.
    //                 Declared as a field (not local var) so showQuestion() can update its text.
    private final JButton nextButton;

    // "progressLabel" → shows "Question X of Y" at the top right of the quiz screen.
    //                   Updated in showQuestion() each time we move to a new question.
    private final JLabel progressLabel;

    // ================================================================
    // CONSTRUCTOR
    // ================================================================
    // Called by: Main.java line 103 → "new QuizApp()" inside the run() method
    // Sets up the entire window: title, layout, all panels, all components,
    // and loads questions from disk. After this runs, the window is ready
    // but hidden until Main calls app.setVisible(true).
    // ================================================================

    // "public"   → Main.java can call this constructor.
    // "QuizApp"  → MUST match the class name (constructor rule in Java).
    // "()"       → no parameters. Main creates the window without passing any data.
    public QuizApp() {

        // "super("Java Quiz Application")"
        //   → "super" calls the PARENT class constructor (JFrame's constructor).
        //     QuizApp extends JFrame, so JFrame's constructor runs first.
        //     We pass the window title string — this sets the title bar text.
        //     Without calling super(), the window would have no title.
        super("Java Quiz Application");

        // "new CardLayout()"
        //   → Creates a CardLayout instance. This object will manage which panel
        //     is currently visible inside mainPanel.
        cardLayout = new CardLayout();

        // "new JPanel(cardLayout)"
        //   → Creates a JPanel that uses cardLayout to arrange its children.
        //     "cardLayout" inside the parentheses = the LAYOUT MANAGER argument.
        //     Every component added to mainPanel gets stacked as a "card".
        mainPanel = new JPanel(cardLayout);

        // "buildMenuPanel()"
        //   → Calls our private method (defined later in THIS file) that builds
        //     and returns the complete menu JPanel.
        //     DEFINED IN: QuizApp.java line 720 → buildMenuPanel()
        // "mainPanel.add(panel, "menu")"
        //   → Adds the menu panel to the card stack with the name "menu".
        //     Later, cardLayout.show(mainPanel, "menu") will make it visible.
        mainPanel.add(buildMenuPanel(), "menu");

        // --- Build quiz screen components ---

        // "new JLabel("", SwingConstants.LEFT)"
        //   → Creates an empty label aligned to the LEFT.
        //     First arg ""           = initial text (empty; filled later in showQuestion).
        //     Second arg LEFT        = horizontal alignment of the text inside the label.
        // "SwingConstants.LEFT"
        //   → The constant integer value for left alignment (from SwingConstants interface).
        // ".setFont(new Font("SansSerif", Font.BOLD, 14))"
        //   → Sets the text style.
        //     "SansSerif" = font family (clean, no decorative strokes — good for UI).
        //     Font.BOLD   = bold style (a constant integer defined in the Font class).
        //     14          = font size in POINTS (a unit for text size).
        sectionLabel = new JLabel("", SwingConstants.LEFT);
        sectionLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        // "Font.PLAIN"
        //   → Normal style constant (not bold, not italic). Defined in the Font class.
        // 16 → larger font size than section label so the question stands out.
        questionLabel = new JLabel("", SwingConstants.LEFT);
        questionLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

        // "new JRadioButton[4]"
        //   → Allocates an array with 4 slots. All slots are null at this point.
        //     We fill them in the loop below.
        optionButtons = new JRadioButton[4];

        // "new ButtonGroup()"
        //   → Creates the logical group. No appearance, just enforces single-selection.
        optionGroup = new ButtonGroup();

        // "new GridLayout(4, 1, 5, 5)"
        //   → GridLayout arguments: (rows, columns, hgap, vgap)
        //     4 rows    = 4 radio buttons stacked vertically.
        //     1 column  = single column.
        //     5px hgap  = 5 pixel horizontal gap between cells.
        //     5px vgap  = 5 pixel vertical gap between cells.
        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 5, 5));

        // "for (int i = 0; i < optionButtons.length; i++)"
        //   → A FOR LOOP. Runs the block 4 times (i = 0, 1, 2, 3).
        //     "int i = 0"             → initialise: start at index 0.
        //     "i < optionButtons.length" → condition: keep going while i < 4.
        //                                  .length = the size of the array (4).
        //     "i++"                   → update: add 1 to i after each iteration.
        for (int i = 0; i < optionButtons.length; i++) {
            // "new JRadioButton()"
            //   → Creates one radio button with no text yet. Text is set later
            //     in showQuestion() once we know the actual answer options.
            optionButtons[i] = new JRadioButton();
            // Set the same plain 14pt font on every radio button.
            optionButtons[i].setFont(new Font("SansSerif", Font.PLAIN, 14));

            // "optionGroup.add(optionButtons[i])"
            //   → Registers this button into the ButtonGroup. Once all 4 are added,
            //     clicking any one of them deselects the other three automatically.
            optionGroup.add(optionButtons[i]);

            // "optionsPanel.add(optionButtons[i])"
            //   → Adds the radio button into the grid panel so it appears on screen.
            optionsPanel.add(optionButtons[i]);
        }

        // "SwingConstants.RIGHT"
        //   → Right-aligns the text inside the label (progress text appears on the right).
        progressLabel = new JLabel("", SwingConstants.RIGHT);

        // "new JButton("Next")"
        //   → Creates a push button with the label "Next". Label changes to "Finish"
        //     on the last question (done in showQuestion()).
        nextButton = new JButton("Next");

        // "nextButton.addActionListener(new ActionListener() { ... })"
        //   → "addActionListener" = registers a click handler on the button.
        //     "new ActionListener() { ... }" = creates an ANONYMOUS INNER CLASS
        //     that implements the ActionListener interface.
        //     ActionListener has one method: actionPerformed(ActionEvent e).
        //     This method is called AUTOMATICALLY by Swing when the button is clicked.
        nextButton.addActionListener(new ActionListener() {
            // "@Override" → we are implementing the actionPerformed method
            //               declared in the ActionListener interface.
            @Override
            // "public"       → required by the ActionListener interface.
            // "void"         → returns nothing; just performs an action.
            // "ActionEvent e"→ Swing passes this object when the button is clicked.
            //                  Contains info about the click (which button, timestamp, etc.).
            //                  We don't use "e" here — we just call handleNext().
            public void actionPerformed(ActionEvent e) {
                // "handleNext()"
                //   → Calls our private method defined later in THIS file.
                //     DEFINED IN: QuizApp.java line 1077 → handleNext()
                //     Checks the selected answer and advances to the next question.
                handleNext();
            }
        });

        // "backButton" → local variable (only this constructor needs it).
        //   Takes the player back to the menu mid-quiz after a confirmation dialog.
        JButton backButton = new JButton("Back to Menu");
        backButton.setFont(new Font("SansSerif", Font.PLAIN, 12));
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // "JOptionPane.showConfirmDialog(...)"
                //   → Shows a YES / NO pop-up dialog. Returns an integer constant
                //     indicating which button the user clicked.
                //     JOptionPane is from javax.swing.JOptionPane (imported above).
                // Arguments:
                //   "QuizApp.this"
                //     → The parent window for the dialog (centers it over the window).
                //       We write "QuizApp.this" (not just "this") because we are inside
                //       an anonymous inner class — "this" inside the anonymous class
                //       refers to the anonymous object, not the QuizApp window.
                //       "QuizApp.this" explicitly refers to the OUTER QuizApp instance.
                //   Second arg → the message text shown in the dialog.
                //   Third arg  → the dialog title bar text.
                //   "JOptionPane.YES_NO_OPTION"
                //     → Shows a "Yes" button and a "No" button.
                //   "JOptionPane.WARNING_MESSAGE"
                //     → Shows a yellow warning triangle icon in the dialog.
                int choice = JOptionPane.showConfirmDialog(
                        QuizApp.this,
                        "Are you sure you want to quit this quiz and return to the main menu?\nYour progress will be lost.",
                        "Quit Quiz",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                // "JOptionPane.YES_OPTION"
                //   → The integer constant returned when the user clicks "Yes".
                // "==" → equality operator. Checks if choice equals YES_OPTION.
                if (choice == JOptionPane.YES_OPTION) {
                    // "cardLayout.show(mainPanel, "menu")"
                    //   → Switches the visible card to the "menu" panel.
                    //     cardLayout was declared as a field above.
                    //     "mainPanel" = the container holding all cards.
                    //     "menu"      = the name we gave the menu panel when we added it.
                    cardLayout.show(mainPanel, "menu");
                }
            }
        });

        // --- Assemble the quiz screen from nested panels ---

        // "new BorderLayout()"
        //   → No gap arguments here: 0px horizontal, 0px vertical gap by default.
        // "BorderFactory.createEmptyBorder(top, left, bottom, right)"
        //   → Creates an invisible border that adds PADDING (breathing room) around
        //     the panel's contents. Values are in pixels.
        //     (10, 15, 10, 15) → 10px top, 15px left, 10px bottom, 15px right.
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(sectionLabel,  BorderLayout.WEST);  // section name on the left
        topPanel.add(progressLabel, BorderLayout.EAST);  // progress counter on the right
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // "new BorderLayout(10, 10)"
        //   → 10px horizontal gap, 10px vertical gap between regions.
        // "BorderLayout.NORTH" → places questionLabel at the TOP of centerPanel.
        // "BorderLayout.CENTER"→ places optionsPanel in the MIDDLE (fills remaining space).
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        centerPanel.add(questionLabel, BorderLayout.NORTH);
        centerPanel.add(optionsPanel,  BorderLayout.CENTER);

        // "bottomRight" → a plain JPanel (default FlowLayout) to hold the Next button.
        //   The default layout of a plain new JPanel() is FlowLayout (centres components).
        //   We wrap nextButton in bottomRight so it stays right-aligned inside bottomPanel.
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));
        JPanel bottomRight = new JPanel();
        bottomRight.add(nextButton);
        bottomPanel.add(backButton,   BorderLayout.WEST);  // "Back" button on the left
        bottomPanel.add(bottomRight,  BorderLayout.EAST);  // "Next" button on the right

        // "quizPanel" → assembles the full quiz screen from the three sub-panels.
        //   NORTH   = topPanel    (section name + progress counter)
        //   CENTER  = centerPanel (question text + 4 radio button options)
        //   SOUTH   = bottomPanel (Back button + Next button)
        JPanel quizPanel = new JPanel(new BorderLayout());
        quizPanel.add(topPanel,    BorderLayout.NORTH);
        quizPanel.add(centerPanel, BorderLayout.CENTER);
        quizPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Add the quiz panel to the card stack with the name "quiz".
        // cardLayout.show(mainPanel, "quiz") will make it visible when a quiz starts.
        mainPanel.add(quizPanel, "quiz");

        // "add(mainPanel)"
        //   → JFrame.add() (inherited from JFrame via extends).
        //     Places mainPanel as the content of this window.
        //     Every component visible to the user lives inside mainPanel.
        add(mainPanel);

        // "setSize(640, 480)"
        //   → Sets the initial window size: 640 pixels wide, 480 pixels tall.
        //     Inherited from JFrame.
        setSize(640, 480);

        // "setLocationRelativeTo(null)"
        //   → Centres the window on the screen.
        //     "null" means "relative to the whole screen" (not relative to another window).
        //     Inherited from JFrame via Window.
        setLocationRelativeTo(null);

        // "setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE)"
        //   → Defines what happens when the user clicks the window's X button.
        //     JFrame.EXIT_ON_CLOSE → calls System.exit(0), closing the entire program.
        //     Without this, closing the window would hide it but keep the program running.
        //     Inherited from JFrame.
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // "loadAllQuestions()"
        //   → Calls our private method defined later in THIS file.
        //     DEFINED IN: QuizApp.java line 808 → loadAllQuestions()
        //     Reads the quiz file and stores all questions in allQuestions.
        //     If the file is missing or empty, shows an error dialog and exits.
        loadAllQuestions();
    }

    // ================================================================
    // buildMenuPanel()
    // "private" → only the constructor (inside this class) calls this.
    // "JPanel"  → return type: this method hands back a fully built JPanel.
    // "buildMenuPanel" → method name. Describes what it does: builds the menu panel.
    // "()"      → no parameters needed.
    //
    // PURPOSE: Construct and return the main menu screen panel.
    //          Called ONCE from the constructor to create the "menu" card.
    // ================================================================
    private JPanel buildMenuPanel() {

        // "new BorderLayout(10, 15)"
        //   → 10px horizontal gap, 15px vertical gap between regions.
        // "createEmptyBorder(25, 60, 25, 60)"
        //   → 25px top & bottom padding, 60px left & right padding — gives the menu room to breathe.
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 60, 25, 60));

        // "SwingConstants.CENTER" → centres the title text horizontally.
        // "Font.BOLD, 18"         → 18pt bold — the largest text in the whole app (stands out as title).
        JLabel titleLabel = new JLabel("Welcome to the Java Quiz Application", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        // "BorderLayout.NORTH" → places the title at the very top of the panel.
        panel.add(titleLabel, BorderLayout.NORTH);

        // "new GridLayout(7, 1, 5, 10)"
        //   → 7 rows (1 subtitle + 5 topic buttons + 1 exit button), 1 column,
        //     5px horizontal gap, 10px vertical gap between buttons.
        JPanel topicPanel = new JPanel(new GridLayout(7, 1, 5, 10));

        JLabel subtitleLabel = new JLabel("Select a Quiz Topic:", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        topicPanel.add(subtitleLabel);

        // "for (final String[] section : SECTIONS)"
        //   → ENHANCED FOR LOOP (also called "for-each"). Iterates over every row
        //     in the SECTIONS 2D array. Each iteration, "section" holds one row
        //     (an array of 2 Strings: [topicName, sectionPrefix]).
        //   "final"
        //     → The "section" variable is marked final because it is used inside
        //       the anonymous ActionListener below. Java requires variables captured
        //       by anonymous inner classes to be final (or effectively final).
        for (final String[] section : SECTIONS) {
            // "section[0]" → the first element of the row: the display name (e.g. "Arrays").
            JButton btn = new JButton(section[0]);
            btn.setFont(new Font("SansSerif", Font.PLAIN, 14));

            // Anonymous ActionListener for this topic button.
            // When clicked: calls startQuiz() with the topic name and section prefix.
            btn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // "section[0]" → display name   e.g. "Arrays"
                    // "section[1]" → section prefix  e.g. "Section A:"
                    // "startQuiz(...)"
                    //   → Calls our private method defined later in THIS file.
                    //     DEFINED IN: QuizApp.java line 864 → startQuiz()
                    startQuiz(section[0], section[1]);
                }
            });
            topicPanel.add(btn);
        }

        // Exit button: terminates the program cleanly.
        JButton exitBtn = new JButton("Exit");
        exitBtn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        exitBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // "System.exit(0)"
                //   → Immediately terminates the entire Java program.
                //     "System" = built-in Java class with system-level utilities.
                //     ".exit(0)" = shut down the JVM. The argument is an EXIT CODE:
                //       0  = normal / successful exit (no error).
                //       Non-zero (e.g. 1) = abnormal exit (signals an error to the OS).
                System.exit(0);
            }
        });
        topicPanel.add(exitBtn);

        // "BorderLayout.CENTER" → topic buttons fill the centre area of the menu panel.
        panel.add(topicPanel, BorderLayout.CENTER);

        // "return panel"
        //   → Sends the finished JPanel back to the constructor which called this method.
        //     "return" exits the method immediately and hands the value to the caller.
        return panel;
    }

    // ================================================================
    // loadAllQuestions()
    // "private" → only called by the constructor (inside this class).
    // "void"    → returns nothing.
    //
    // PURPOSE: Delegates file reading to QuizLoader, stores the result in
    //          allQuestions. Shows an error dialog and exits if loading fails.
    // ================================================================
    private void loadAllQuestions() {
        // "try { ... } catch (IOException ex) { ... }"
        //   → try   : run the code inside; if an IOException is thrown, jump to catch.
        //     catch : run this block if the specific exception type (IOException) occurs.
        //     "IOException ex" → the caught exception object. "ex" is the variable name.
        //     ".getMessage()"  → returns the human-readable description of the error.
        try {
            // "QuizLoader.loadQuestions(QUESTIONS_FILE)"
            //   → Static call to QuizLoader's loadQuestions method.
            //     "QuizLoader" = the class name (no object needed — static method).
            //     "loadQuestions" = the method name.
            //     "QUESTIONS_FILE" = the File constant pointing to Quiz_file.txt.
            //     Returns a List<Question> which we store in allQuestions.
            //     DEFINED IN: QuizLoader.java line 111 → public static List<Question> loadQuestions()
            allQuestions = QuizLoader.loadQuestions(QUESTIONS_FILE);

        } catch (IOException ex) {
            // "JOptionPane.showMessageDialog(...)"
            //   → Shows a simple message pop-up with one "OK" button.
            // "this"              → the QuizApp window (parent for the dialog).
            // "QUESTIONS_FILE.getPath()" → returns the file path as a String for the message.
            // "JOptionPane.ERROR_MESSAGE" → displays a red error icon in the dialog.
            JOptionPane.showMessageDialog(this,
                    "Could not load questions from " + QUESTIONS_FILE.getAbsolutePath()
                            + "\n" + ex.getMessage()
                            + "\n[working dir: " + System.getProperty("user.dir") + "]",
                    "Error loading quiz", JOptionPane.ERROR_MESSAGE);
            // Exit with code 1 → signals to the OS that the program ended with an error.
            System.exit(1);
        }

        // "allQuestions.isEmpty()"
        //   → List method. Returns true if the list contains zero elements.
        //     Could happen if the file exists but has no valid question blocks.
        // "!" → NOT operator. Flips true→false, false→true.
        //       So "!allQuestions.isEmpty()" means "the list is NOT empty".
        //       Here we check isEmpty() (without !) to catch the empty case.
        if (allQuestions.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No questions were found in " + QUESTIONS_FILE.getPath(),
                    "Empty quiz", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    // ================================================================
    // startQuiz(String topicName, String sectionPrefix)
    // "private" → only called from button ActionListeners inside this class.
    // "void"    → returns nothing.
    // "topicName"     → e.g. "Arrays"      (shown in the quiz header)
    // "sectionPrefix" → e.g. "Section A:"  (used to filter allQuestions)
    //
    // PURPOSE: Ask for the player's name, filter questions for the chosen
    //          topic, reset score/index, and switch to the quiz screen.
    //          Called from: QuizApp.java line 720 → buildMenuPanel() topic button listeners
    // ================================================================
    private void startQuiz(String topicName, String sectionPrefix) {

        // "JOptionPane.showInputDialog(...)"
        //   → Shows a text-input dialog with an OK and Cancel button.
        //     Returns the String the user typed, or null if they cancelled.
        //     "this"                    → parent window for the dialog.
        //     "JOptionPane.PLAIN_MESSAGE" → no icon in the dialog (clean look).
        playerName = JOptionPane.showInputDialog(this, "Enter your name:", "Welcome",
                JOptionPane.PLAIN_MESSAGE);

        // "== null"
        //   → "==" is the equality operator. Comparing to "null" checks if the variable
        //     holds no object (user clicked Cancel or closed the dialog).
        if (playerName == null) {
            // "return" with no value → exits this void method immediately.
            //   We stay on the menu — nothing else happens.
            return;
        }

        // Sanitise the player name string:
        // ".replace("\r", "")"  → removes carriage-return characters (Windows line endings).
        // ".replace("\n", " ")" → replaces newline characters with a space so the name
        //                         stays on one line in the result file.
        // ".trim()"             → removes leading and trailing whitespace.
        playerName = playerName.replace("\r", "").replace("\n", " ").trim();

        // "playerName.isEmpty()"
        //   → True if the user submitted a blank name (just hit OK with no text).
        //     We fall back to "Anonymous" so the result file always has a name.
        if (playerName.isEmpty()) {
            playerName = "Anonymous";
        }

        // Store the topic name for use in the header label and result file.
        currentTopicName = topicName;

        // Build the filtered question list for this topic.
        // "new ArrayList<Question>()" → start with an empty list.
        currentQuestions = new ArrayList<Question>();

        // "for (Question q : allQuestions)"
        //   → Enhanced for-loop over every Question in allQuestions.
        //     "q" holds one Question object per iteration.
        for (Question q : allQuestions) {
            // "q.getSection()"
            //   → Calls getSection() on the Question object "q".
            //     DEFINED IN: Question.java line 156 → public String getSection()
            //     Returns the section label string (e.g. "Section A: Arrays").
            // ".startsWith(sectionPrefix)"
            //   → Returns true if the section string begins with sectionPrefix
            //     (e.g. "Section A:" matches the start of "Section A: Arrays").
            if (q.getSection().startsWith(sectionPrefix)) {
                // "currentQuestions.add(q)"
                //   → Add the matching question to the filtered list.
                currentQuestions.add(q);
            }
        }

        // Guard: if no questions match the chosen topic, warn and stay on menu.
        // "JOptionPane.WARNING_MESSAGE" → yellow warning triangle icon.
        if (currentQuestions.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No questions found for: " + topicName,
                    "No questions", JOptionPane.WARNING_MESSAGE);
            return; // stay on the menu
        }

        // Reset quiz state for a fresh session.
        currentIndex = 0; // start from the first question (index 0)
        score = 0;        // no correct answers yet

        // "showQuestion(currentIndex)"
        //   → Load the first question into the GUI components.
        //     DEFINED IN: QuizApp.java line 981 → showQuestion()
        showQuestion(currentIndex);

        // "cardLayout.show(mainPanel, "quiz")"
        //   → Flips the visible card to the quiz screen panel.
        cardLayout.show(mainPanel, "quiz");
    }

    // ================================================================
    // escapeHtml(String text)
    // "private" → only used inside QuizApp.java.
    // "static"  → no instance needed; pure text transformation.
    // "String"  → returns the modified String.
    //
    // PURPOSE: Converts characters that have special meaning in HTML into
    //          their safe HTML equivalents. Required because JLabel renders
    //          text as HTML when it starts with "<html>" — raw '<' or '>'
    //          characters inside the question text would break the rendering.
    // Example: "if (a > b)" → "if (a &gt; b)"   (displays correctly as "if (a > b)")
    //          Called from: QuizApp.java line 1012 → showQuestion()
    // ================================================================
    private static String escapeHtml(String text) {
        // ".replace(oldStr, newStr)"
        //   → String method. Returns a NEW string with every occurrence of
        //     oldStr replaced by newStr. Strings in Java are IMMUTABLE — replace()
        //     does NOT change the original string; it returns a new one.
        // "&" must be replaced FIRST, before the others. Otherwise "&amp;" (which
        //     contains '&') would itself be escaped into "&amp;amp;" — a double-escape bug.
        return text
            .replace("&",  "&amp;")   // & → &amp;   (ampersand)
            .replace("<",  "&lt;")    // < → &lt;    (less-than sign)
            .replace(">",  "&gt;")    // > → &gt;    (greater-than sign)
            .replace("\"", "&quot;"); // " → &quot;  (double-quote)
    }

    // ================================================================
    // showQuestion(int index)
    // "private" → only called by startQuiz() and handleNext() (inside this class).
    // "void"    → returns nothing; updates the GUI directly.
    // "int index" → zero-based position of the question to display.
    //
    // PURPOSE: Update all on-screen components to display question number "index".
    //          Called from: QuizApp.java → startQuiz() and handleNext()
    // ================================================================
    private void showQuestion(int index) {

        // "currentQuestions.get(index)"
        //   → List method. Returns the Question object at position "index".
        //     Index 0 = first question, 1 = second, etc.
        // "Question question"
        //   → Local variable that holds the retrieved Question object.
        //     Type "Question" is our custom class from Question.java.
        Question question = currentQuestions.get(index);

        // Update the top-left section/topic label.
        // ".setText(String)"
        //   → JLabel method. Changes the visible text of the label to the given String.
        sectionLabel.setText(currentTopicName);

        // Build the question text with HTML wrapping.
        // "<html>...</html>"
        //   → JLabel renders HTML when the string starts with "<html>".
        //     This allows WORD WRAPPING for long questions (they won't be cut off).
        // "index + 1"
        //   → Converts from 0-based index to 1-based display number.
        //     index=0 → shows "Q1.", index=1 → shows "Q2.", etc.
        // "escapeHtml(...)"
        //   → Calls our private static method in THIS file to make the question text
        //     safe for HTML rendering (escapes special characters).
        //     DEFINED IN: QuizApp.java line 958 → escapeHtml()
        // "question.getQuestionText()"
        //   → Calls getQuestionText() on the Question object.
        //     DEFINED IN: Question.java line 166 → public String getQuestionText()
        //     Returns the question sentence string.
        questionLabel.setText("<html>Q" + (index + 1) + ". "
                + escapeHtml(question.getQuestionText()) + "</html>");

        // Update the progress counter label.
        // "currentQuestions.size()"
        //   → Returns how many questions are in the filtered list for this topic.
        // Example output: "Question 3 of 10"
        progressLabel.setText("Question " + (index + 1) + " of " + currentQuestions.size());

        // "question.getOptions()"
        //   → Calls getOptions() on the Question object.
        //     DEFINED IN: Question.java line 174 → public String[] getOptions()
        //     Returns a String[] of 4 answer option texts.
        String[] options = question.getOptions();

        // "char[] letters"
        //   → An ARRAY of char primitives holding the four answer labels.
        //     "char[]" = array of char. Used to prefix each radio button with A/B/C/D.
        char[] letters = {'A', 'B', 'C', 'D'};

        // "optionGroup.clearSelection()"
        //   → Deselects all radio buttons in the group.
        //     Required when moving to a new question so no old answer stays selected.
        optionGroup.clearSelection();

        // Loop through all 4 radio buttons and update their text and action command.
        for (int i = 0; i < optionButtons.length; i++) {
            // "i < options.length" → safety check: normally always true (4 options).
            // Ternary: "condition ? valueIfTrue : valueIfFalse"
            //   → If i is within the options array, use the option text; else use "".
            String optionText = (i < options.length) ? options[i] : "";

            // Set the button text to e.g. "A. An array is a..."
            // "letters[i]"  → the char 'A', 'B', 'C', or 'D'.
            // "+ ". " + optionText" → string concatenation joining the letter, dot, and text.
            optionButtons[i].setText(letters[i] + ". " + optionText);

            // "setActionCommand(String)"
            //   → Stores a String on the button that we can retrieve later with getActionCommand().
            //     We store the letter ("A", "B", "C", "D") so getSelectedAnswer() can
            //     read which letter corresponds to the selected button.
            // "String.valueOf(letters[i])"
            //   → Converts the char 'A' (primitive) into the String "A".
            //     String.valueOf() is a static utility method on the String class.
            optionButtons[i].setActionCommand(String.valueOf(letters[i]));
        }

        // Update the Next button label.
        // TERNARY OPERATOR: "condition ? valueIfTrue : valueIfFalse"
        //   → If we are on the LAST question (index == size-1), show "Finish".
        //     Otherwise show "Next".
        // "currentQuestions.size() - 1" → the index of the last question.
        nextButton.setText(index == currentQuestions.size() - 1 ? "Finish" : "Next");
    }

    // ================================================================
    // handleNext()
    // "private" → only called by the nextButton ActionListener (inside this class).
    // "void"    → returns nothing.
    //
    // PURPOSE: Called when the player clicks "Next" or "Finish".
    //          1. Checks that an answer was selected.
    //          2. Checks if the answer is correct; increments score if so.
    //          3. Advances to next question OR ends the quiz if on the last question.
    //          Called from: QuizApp.java line 570 → nextButton ActionListener (in the constructor)
    // ================================================================
    private void handleNext() {

        // "getSelectedAnswer()"
        //   → Calls our private method defined later in THIS file.
        //     DEFINED IN: QuizApp.java line 1141 → getSelectedAnswer()
        //     Returns the letter of the selected radio button ('A','B','C','D'),
        //     or '\0' (the null/empty char) if nothing is selected.
        // "char selected" → local variable storing the result.
        //   "char" = single character primitive type.
        char selected = getSelectedAnswer();

        // "'\0'"
        //   → The NULL CHARACTER in Java — a char with value 0.
        //     We use it as a SENTINEL VALUE meaning "nothing was selected".
        //     "==" checks if "selected" equals '\0'.
        if (selected == '\0') {
            // "JOptionPane.WARNING_MESSAGE" → yellow warning icon.
            JOptionPane.showMessageDialog(this,
                    "Please select an answer before continuing.",
                    "No answer selected", JOptionPane.WARNING_MESSAGE);
            // "return" → exit handleNext() immediately without advancing.
            return;
        }

        // "currentQuestions.get(currentIndex)"
        //   → Gets the Question currently on screen.
        //     "currentIndex" = the field tracking which question we are on.
        // ".isCorrect(selected)"
        //   → Calls isCorrect() on the Question object.
        //     DEFINED IN: Question.java line 194 → public boolean isCorrect(char)
        //     Returns true if "selected" matches the stored correct answer.
        if (currentQuestions.get(currentIndex).isCorrect(selected)) {
            // "++" → increment operator. Adds 1 to score. Same as "score = score + 1".
            score++;
        }

        // "currentQuestions.size() - 1"
        //   → The index of the LAST question (0-based: last index = size minus 1).
        // "==" → equality check: are we on the last question?
        if (currentIndex == currentQuestions.size() - 1) {
            // "finishQuiz()"
            //   → Calls our private method defined later in THIS file.
            //     DEFINED IN: QuizApp.java line 1173 → finishQuiz()
            //     Shows the result dialog and saves the result to disk.
            finishQuiz();
        } else {
            // "++" → advance to the next question.
            currentIndex++;
            // "showQuestion(currentIndex)"
            //   → Update the screen with the new question.
            //     DEFINED IN: QuizApp.java line 981 → showQuestion()
            showQuestion(currentIndex);
        }
    }

    // ================================================================
    // getSelectedAnswer()
    // "private" → only called by handleNext() (inside this class).
    // "char"    → returns a single character: 'A', 'B', 'C', 'D', or '\0'.
    //
    // PURPOSE: Find which radio button is currently selected and return
    //          its associated letter. Returns '\0' if none is selected.
    //          Called from: QuizApp.java line 1077 → handleNext()
    // ================================================================
    private char getSelectedAnswer() {
        // "for (JRadioButton button : optionButtons)"
        //   → Enhanced for-loop over the optionButtons array.
        //     "button" holds one JRadioButton per iteration.
        for (JRadioButton button : optionButtons) {
            // "button.isSelected()"
            //   → JRadioButton method. Returns true if this button is currently checked.
            if (button.isSelected()) {
                // "button.getActionCommand()"
                //   → Returns the String we stored via setActionCommand() in showQuestion().
                //     Will be "A", "B", "C", or "D".
                // ".charAt(0)"
                //   → String method. Returns the character at index 0 (the first character).
                //     "A".charAt(0) → 'A'   (String → char conversion)
                return button.getActionCommand().charAt(0);
            }
        }
        // If the loop finishes without finding a selected button, return the null char.
        // "'\0'" → the null character sentinel (no selection made).
        return '\0';
    }

    // ================================================================
    // finishQuiz()
    // "private" → only called by handleNext() (inside this class).
    // "void"    → returns nothing.
    //
    // PURPOSE: Called after the player answers the last question.
    //          Saves the result to disk, shows a summary dialog,
    //          then returns to the menu screen.
    //          Called from: QuizApp.java line 1077 → handleNext()
    // ================================================================
    private void finishQuiz() {

        // "currentQuestions.size()"
        //   → Total number of questions in this quiz session.
        // "int total" → local variable. "int" = integer type.
        int total = currentQuestions.size();

        // "total - score" → number of wrong answers = total minus correct.
        // "int wrong"     → local variable for wrong answers count.
        int wrong = total - score;

        // "try { ... } catch (IOException ex) { ... }"
        //   → Attempt to save; if it fails, show a warning but do NOT crash.
        //     The player still sees their score even if saving failed.
        try {
            // "ResultManager.saveResult(...)"
            //   → Static call to ResultManager's saveResult method.
            //     "ResultManager" = the class name (no object needed — static method).
            //     Appends the result to results/quiz_result.txt.
            //     DEFINED IN: ResultManager.java line 179 → public static void saveResult()
            ResultManager.saveResult(playerName, currentTopicName, score, total);

        } catch (IOException ex) {
            // Saving failed — warn but continue so the player still sees their result.
            JOptionPane.showMessageDialog(this,
                    "Quiz finished, but the result could not be saved:\n" + ex.getMessage(),
                    "Could not save result", JOptionPane.WARNING_MESSAGE);
        }

        // "String.format(template, arg1, arg2, ...)"
        //   → Builds a formatted String using PLACEHOLDERS in the template.
        //     Placeholders:
        //       "%s"  → replaced by a String argument
        //       "%d"  → replaced by an integer (int) argument
        //       "%n"  → replaced by the OS-specific newline character
        //     Arguments after the template are substituted in order.
        // "JOptionPane.INFORMATION_MESSAGE" → blue "i" icon in the dialog.
        JOptionPane.showMessageDialog(this,
                String.format(
                    "Quiz Completed!%n%n"     +
                    "Topic: %s%n"             +
                    "Total Questions: %d%n"   +
                    "Correct Answers: %d%n"   +
                    "Wrong Answers: %d%n"     +
                    "Final Score: %d / %d",
                    currentTopicName, total, score, wrong, score, total),
                "Quiz Complete", JOptionPane.INFORMATION_MESSAGE);

        // Return to the menu after the player dismisses the result dialog.
        // "cardLayout.show(mainPanel, "menu")"
        //   → Flips the visible card back to the menu panel.
        cardLayout.show(mainPanel, "menu");
    }
}
