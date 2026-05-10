package Logic;

import Components.Student;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds and exposes all global game state shared between the draft and battle screens.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Storing each player's drafted team (up to 3 students each).</li>
 *   <li>Signalling when the draft phase is complete ({@link #isDraftFinished()}).</li>
 *   <li>Tracking the number of skill uses and detecting a stalemate ({@link #isStalemate()}).</li>
 *   <li>Detecting end-of-game when an entire team is wiped ({@link #isGameOver()}).</li>
 * </ul>
 */
public class GameManager {

    /** Maximum number of skill uses before the battle is declared a draw. */
    private static final int MAX_TURNS = 200;

    private List<Student> player1Team = new ArrayList<>();
    private List<Student> player2Team = new ArrayList<>();
    private boolean isP1Turn = true;
    private int turnCount = 0;

    /**
     * Adds a student to the specified player's team if the team has fewer than 3 members.
     * Silently ignores the call if the team is already full or {@code player} is not 1 or 2.
     *
     * @param student the student to add
     * @param player  {@code 1} for Player 1, {@code 2} for Player 2
     */
    public void addStudentToTeam(Student student, int player){
        if (player == 1 && player1Team.size() < 3) {
            player1Team.add(student);
        } else if (player == 2 && player2Team.size() < 3) {
            player2Team.add(student);
        }
    }

    /** @return the live reference to Player 1's team list */
    public List<Student> getPlayer1Team() {
        return player1Team;
    }

    /** @return the live reference to Player 2's team list */
    public List<Student> getPlayer2Team() {
        return player2Team;
    }

    /**
     * @return {@code true} when both teams have exactly 3 drafted students and the
     *         battle phase can begin
     */
    public boolean isDraftFinished(){
        return player1Team.size()==3 && player2Team.size()==3;
    }

    /** Records one skill use; call once after every executed skill action. */
    public void incrementTurn() {
        turnCount++;
    }

    /**
     * @return {@code true} when {@link #incrementTurn()} has been called
     *         {@value #MAX_TURNS} or more times, indicating neither side has won
     *         within the turn limit
     */
    public boolean isStalemate() {
        return turnCount >= MAX_TURNS;
    }

    /**
     * @return {@code true} when at least one team has no surviving students
     *         (i.e., all members at 0 HP), signalling the end of the battle
     */
    public boolean isGameOver(){
        boolean p1Alive = player1Team.stream().anyMatch(s -> s.getCurrentHp() > 0);
        boolean p2Alive = player2Team.stream().anyMatch(s -> s.getCurrentHp() > 0);
        return !p1Alive || !p2Alive;
    }

}
