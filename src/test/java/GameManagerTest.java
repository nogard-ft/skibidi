import Components.Element;
import Components.Student;
import Logic.GameManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameManagerTest {

    private GameManager gm;

    @BeforeEach
    void setUp() {
        gm = new GameManager();
    }

    private Student alive() {
        return new Student("Alive", "x", Element.Normie, 100, 10, 0, 50);
    }

    private Student dead() {
        Student s = new Student("Dead", "x", Element.Normie, 100, 10, 0, 50);
        s.takeDamage(9999);
        return s;
    }

    // --- addStudentToTeam ---

    @Test
    void addStudentToTeam_capsAtThree() {
        for (int i = 0; i < 5; i++) {
            gm.addStudentToTeam(new Student("P1-" + i, "x", Element.Normie, 10, 1, 0, 1), 1);
            gm.addStudentToTeam(new Student("P2-" + i, "x", Element.Normie, 10, 1, 0, 1), 2);
        }
        assertEquals(3, gm.getPlayer1Team().size());
        assertEquals(3, gm.getPlayer2Team().size());
    }

    @Test
    void addStudentToTeam_invalidPlayerIgnored() {
        gm.addStudentToTeam(alive(), 3);
        gm.addStudentToTeam(alive(), 0);
        gm.addStudentToTeam(alive(), -1);
        assertEquals(0, gm.getPlayer1Team().size());
        assertEquals(0, gm.getPlayer2Team().size());
    }

    @Test
    void addStudentToTeam_player1AndPlayer2AreIndependent() {
        gm.addStudentToTeam(alive(), 1);
        gm.addStudentToTeam(alive(), 1);
        assertEquals(2, gm.getPlayer1Team().size());
        assertEquals(0, gm.getPlayer2Team().size());
    }

    // --- isDraftFinished ---

    @Test
    void isDraftFinished_falseWhenIncomplete() {
        assertFalse(gm.isDraftFinished());

        gm.addStudentToTeam(alive(), 1);
        gm.addStudentToTeam(alive(), 1);
        gm.addStudentToTeam(alive(), 1);
        assertFalse(gm.isDraftFinished()); // only p1 full
    }

    @Test
    void isDraftFinished_trueWhenBothTeamsHaveThree() {
        for (int i = 0; i < 3; i++) {
            gm.addStudentToTeam(alive(), 1);
            gm.addStudentToTeam(alive(), 2);
        }
        assertTrue(gm.isDraftFinished());
    }

    // --- isStalemate / incrementTurn ---

    @Test
    void isStalemate_falseBeforeMaxTurns() {
        assertFalse(gm.isStalemate());
        for (int i = 0; i < 199; i++) gm.incrementTurn();
        assertFalse(gm.isStalemate());
    }

    @Test
    void isStalemate_trueAtMaxTurns() {
        for (int i = 0; i < 200; i++) gm.incrementTurn();
        assertTrue(gm.isStalemate());
    }

    @Test
    void isStalemate_trueWhenExceedingMaxTurns() {
        for (int i = 0; i < 300; i++) gm.incrementTurn();
        assertTrue(gm.isStalemate());
    }

    // --- isGameOver ---

    @Test
    void isGameOver_falseWhenBothTeamsAlive() {
        gm.addStudentToTeam(alive(), 1);
        gm.addStudentToTeam(alive(), 2);
        assertFalse(gm.isGameOver());
    }

    @Test
    void isGameOver_trueWhenPlayer2AllDead() {
        gm.addStudentToTeam(alive(), 1);
        gm.addStudentToTeam(alive(), 1);
        gm.addStudentToTeam(alive(), 1);
        gm.addStudentToTeam(dead(), 2);
        gm.addStudentToTeam(dead(), 2);
        gm.addStudentToTeam(dead(), 2);
        assertTrue(gm.isGameOver());
    }

    @Test
    void isGameOver_trueWhenPlayer1AllDead() {
        gm.addStudentToTeam(dead(), 1);
        gm.addStudentToTeam(dead(), 1);
        gm.addStudentToTeam(dead(), 1);
        gm.addStudentToTeam(alive(), 2);
        gm.addStudentToTeam(alive(), 2);
        gm.addStudentToTeam(alive(), 2);
        assertTrue(gm.isGameOver());
    }

    @Test
    void isGameOver_trueWhenOneMemberRemainsAlive() {
        Student survivor = alive();
        gm.addStudentToTeam(survivor, 1);
        gm.addStudentToTeam(dead(), 1);
        gm.addStudentToTeam(dead(), 1);
        gm.addStudentToTeam(dead(), 2);
        gm.addStudentToTeam(dead(), 2);
        gm.addStudentToTeam(dead(), 2);

        // p1 has one survivor, p2 all dead => game over
        assertTrue(gm.isGameOver());
    }

    @Test
    void isGameOver_survivalCheckOnCurrentHp() {
        Student s = alive();
        gm.addStudentToTeam(s, 1);
        gm.addStudentToTeam(alive(), 2);
        assertFalse(gm.isGameOver());

        s.takeDamage(9999); // kill the only p1 member
        assertTrue(gm.isGameOver());
    }
}