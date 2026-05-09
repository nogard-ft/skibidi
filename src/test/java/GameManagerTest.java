import Components.Element;
import Components.Student;
import Logic.GameManager;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameManagerTest {

    @Test
    void addStudentToTeam_capsAtThree() {
        GameManager gm = new GameManager();
        for (int i = 0; i < 5; i++) {
            gm.addStudentToTeam(new Student("P1-" + i, "x", Element.Normie, 10, 1, 0, 1), 1);
            gm.addStudentToTeam(new Student("P2-" + i, "x", Element.Normie, 10, 1, 0, 1), 2);
        }
        assertEquals(3, gm.getPlayer1Team().size());
        assertEquals(3, gm.getPlayer2Team().size());
        assertTrue(gm.isDraftFinished());
    }

    @Test
    void isGameOver_whenOneSideAllDead() {
        GameManager gm = new GameManager();
        Student alive = new Student("Alive", "x", Element.Normie, 10, 1, 0, 1);
        Student dead = new Student("Dead", "x", Element.Normie, 10, 1, 0, 1);
        dead.takeDamage(999);

        gm.addStudentToTeam(alive, 1);
        gm.addStudentToTeam(alive, 1);
        gm.addStudentToTeam(alive, 1);

        gm.addStudentToTeam(dead, 2);
        gm.addStudentToTeam(dead, 2);
        gm.addStudentToTeam(dead, 2);

        assertTrue(gm.isGameOver());
    }
}

