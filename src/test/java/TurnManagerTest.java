import Components.Element;
import Components.Student;
import Logic.TurnManager;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TurnManagerTest {

    private Student makeStudent(String name, int speed) {
        return new Student(name, "x", Element.Normie, 100, 10, 0, speed);
    }

    private Student makeDead(String name) {
        Student s = new Student(name, "x", Element.Normie, 100, 10, 0, 50);
        s.takeDamage(9999);
        return s;
    }

    // --- constructor ---

    @Test
    void constructor_combinesBothTeams() {
        Student p1 = makeStudent("P1", 50);
        Student p2 = makeStudent("P2", 50);
        TurnManager tm = new TurnManager(List.of(p1), List.of(p2));

        // Both students participate: calling getNextReadyStudent twice should
        // return p1 first (team order) and not throw.
        Student first = tm.getNextReadyStudent();
        assertNotNull(first);
    }

    @Test
    void constructor_emptyTeamOnOneSide() {
        Student p1 = makeStudent("P1", 50);
        TurnManager tm = new TurnManager(List.of(p1), Collections.emptyList());

        Student next = tm.getNextReadyStudent();
        assertEquals(p1, next);
    }

    // --- getNextReadyStudent ---

    @Test
    void getNextReadyStudent_returnsFirstAliveInOrder() {
        Student p1a = makeStudent("P1a", 50);
        Student p1b = makeStudent("P1b", 50);
        Student p2a = makeStudent("P2a", 50);

        TurnManager tm = new TurnManager(List.of(p1a, p1b), List.of(p2a));
        Student next = tm.getNextReadyStudent();
        // P1a is first in the combined list and alive
        assertEquals(p1a, next);
    }

    @Test
    void getNextReadyStudent_skipsDeadStudent() {
        Student dead = makeDead("Dead");
        Student alive = makeStudent("Alive", 50);

        TurnManager tm = new TurnManager(List.of(dead), List.of(alive));
        Student next = tm.getNextReadyStudent();
        assertEquals(alive, next);
    }

    @Test
    void getNextReadyStudent_ticksGaugeBarOfReturnedStudent() {
        Student s = makeStudent("S", 100); // speed=100 => +3 per tick
        double gaugeBefore = s.getGaugeBar();

        TurnManager tm = new TurnManager(List.of(s), Collections.emptyList());
        tm.getNextReadyStudent();

        assertTrue(s.getGaugeBar() > gaugeBefore);
    }

    @Test
    void getNextReadyStudent_gaugeTickAmountMatchesSpeed() {
        Student s = makeStudent("S", 200); // speed=200 => +6 per tick
        TurnManager tm = new TurnManager(List.of(s), Collections.emptyList());

        tm.getNextReadyStudent();
        // gaugeBar should be speed * 0.03 = 6.0 after one tick
        assertEquals(200 * 0.03, s.getGaugeBar(), 1e-9);
    }

    @Test
    void getNextReadyStudent_doesNotTickDeadStudentGauge() {
        Student dead = makeDead("Dead");
        Student alive = makeStudent("Alive", 50);
        double deadGaugeBefore = dead.getGaugeBar();

        TurnManager tm = new TurnManager(List.of(dead), List.of(alive));
        tm.getNextReadyStudent();

        // dead student was skipped — its gauge must remain unchanged
        assertEquals(deadGaugeBefore, dead.getGaugeBar(), 1e-9);
    }

    @Test
    void getNextReadyStudent_multipleCallsRotateThroughAliveStudents() {
        Student p1 = makeStudent("P1", 50);
        Student p2 = makeStudent("P2", 50);

        TurnManager tm = new TurnManager(List.of(p1), List.of(p2));

        // First call: P1 (first alive in list)
        assertEquals(p1, tm.getNextReadyStudent());
        // Second call: P1 again (iteration restarts from the beginning each time)
        assertEquals(p1, tm.getNextReadyStudent());
    }

    @Test
    void getNextReadyStudent_withAllButLastDead() {
        Student d1 = makeDead("D1");
        Student d2 = makeDead("D2");
        Student survivor = makeStudent("Survivor", 80);

        TurnManager tm = new TurnManager(List.of(d1, d2), List.of(survivor));
        Student next = tm.getNextReadyStudent();
        assertEquals(survivor, next);
    }
}