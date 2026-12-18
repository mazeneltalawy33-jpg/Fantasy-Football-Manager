import javax.swing.SwingUtilities;

/**
 * Fantasy Football Management System - Data Structures project (GUI version).
 *
 * Files:
 *   Player.java            -> the data
 *   PlayerLinkedList.java  -> custom Linked List (Mazen)
 *   ActionStack.java + Action.java -> custom Stack for change log / Undo (Mohamed)
 *   PendingQueue.java      -> custom Queue for pending buy requests (Mohamed)
 *   Sorter.java            -> Insertion Sort + Merge Sort (Youssef)
 *   GameManager.java       -> all the game logic (no GUI code)
 *   Theme.java, PitchPanel.java, ComparePanel.java, MainFrame.java -> the GUI
 *   Main.java              -> starts the application
 *
 * Run:  javac *.java   then   java Main
 */
public class Main {

    /** Program entry point: loads the data and opens the window. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            GameManager gm = new GameManager();
            gm.load();
            new MainFrame(gm).setVisible(true);
        });
    }
}
