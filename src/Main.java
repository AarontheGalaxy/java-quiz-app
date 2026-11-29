// ============================================================
// FILE        : Main.java
// PURPOSE     : Entry point of the entire application.
//               Every Java program starts from the main() method.
//               This file's only job is to safely launch the GUI window.
//               All quiz logic lives in QuizApp.java.
// CLASSES     : 1 total → Main
// CALLS INTO  : QuizApp.java line 463 → public QuizApp() constructor
// TABLE OF CONTENTS (exact line numbers):
//   class Main             : line 36
//   main()                 : line 58
// ============================================================

// "import"
//   → Keyword that lets us use a class from another package by its short name.
//     Without this line we would have to write "javax.swing.SwingUtilities"
//     every single time we use it in this file.
// "javax.swing.SwingUtilities"
//   → A helper class inside Java's Swing GUI library.
//     "javax" = Java extension package (GUI libraries live here).
//     "swing" = the name of Java's built-in GUI framework.
//     "SwingUtilities" = a class of static utility methods for Swing programs.
//     We use ONE method from it: invokeLater().
import javax.swing.SwingUtilities;

// "public"
//   → Visibility modifier. Makes this class accessible from anywhere.
//     The Java Virtual Machine (JVM) needs to access this class to start the program,
//     so it MUST be public.
// "class"
//   → Keyword that declares a new class (a blueprint).
//     In Java, ALL code must live inside a class — you cannot write code outside one.
// "Main"
//   → The class name. By convention this is the entry-point class.
//     Must match the file name exactly: Main → Main.java.
public class Main {

    // main(String[] args)
    // "public"
    //   → The JVM calls this method when the program starts, so it must be public.
    // "static"
    //   → Belongs to the CLASS itself, not to any object (instance).
    //     The JVM calls main() WITHOUT creating a "new Main()" object first.
    //     Static methods can be called directly on the class: Main.main(args).
    // "void"
    //   → The RETURN TYPE. "void" means this method returns NOTHING to its caller.
    //     Other return types (int, String, boolean, etc.) would send a value back.
    //     main() just runs and exits — no return value needed.
    // "main"
    //   → The METHOD NAME. The JVM specifically looks for a method with EXACTLY
    //     this name to start the program. Any other name would be ignored.
    // "String[] args"
    //   → PARAMETER: an array ("[]") of Strings passed from the command line.
    //     If you run: java Main hello world
    //     then args[0] = "hello", args[1] = "world".
    //     This program does not use command-line arguments, but the parameter
    //     must be declared — the JVM requires it.
    public static void main(String[] args) {

        // "SwingUtilities.invokeLater(...)"
        //   → A static method of SwingUtilities (imported above).
        //     Schedules the Runnable task to run on the EVENT DISPATCH THREAD (EDT).
        //
        //     WHY EDT?
        //     Swing is NOT thread-safe. All GUI creation and updates must happen
        //     on one special thread called the EDT. If we create windows on the
        //     main thread instead, we may get random freezes, flickers, or crashes.
        //     invokeLater() hands the task to the EDT and returns immediately.
        //
        // "new Runnable() { ... }"
        //   → Creates an ANONYMOUS INNER CLASS that implements the Runnable interface.
        //     "Runnable" is a built-in Java interface with exactly one method: run().
        //     "Anonymous" = it has no separate name/file — it is defined right here inline.
        //     "Inner class" = a class defined inside another class (or method).
        //     Think of it as a "task envelope" — we put the work inside run()
        //     and hand the envelope to invokeLater(), which opens it on the EDT.
        SwingUtilities.invokeLater(new Runnable() {

            // "@Override"
            //   → An ANNOTATION (starts with @). Tells the compiler:
            //     "I am intentionally overriding / implementing a method
            //      declared in a parent class or interface."
            //     Here we implement Runnable's run() method.
            //     Benefit: the compiler will give an ERROR if we misspell the method name,
            //     catching the mistake immediately instead of silently creating a new method.
            @Override
            // "public"  → the Runnable interface requires run() to be public.
            // "void"    → run() returns nothing; it just performs work.
            // "run"     → the method name required by the Runnable interface.
            // "()"      → no parameters.
            public void run() {

                // "new QuizApp()"
                //   → Creates a NEW OBJECT (instance) of the QuizApp class.
                //     This calls the CONSTRUCTOR defined in:
                //     QuizApp.java line 463 → public QuizApp() constructor
                //     The constructor sets up the entire window:
                //     title bar, panels, buttons, labels, and loads all questions.
                // "QuizApp app"
                //   → Declares a local variable named "app" of type QuizApp.
                //     We store the newly created window object in this variable
                //     so we can call methods on it (like setVisible below).
                QuizApp app = new QuizApp();

                // "app.setVisible(true)"
                //   → Calls the setVisible() method ON the app object.
                //     setVisible() is INHERITED from JFrame (QuizApp extends JFrame).
                //     "true"  → makes the window appear on screen.
                //     "false" → hides the window (it still exists in memory, just invisible).
                //     Without this line, the window is built but never shown to the user.
                app.setVisible(true);
            }
        });
    }
}
