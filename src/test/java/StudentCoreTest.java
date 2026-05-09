import Components.Element;
import Components.Student;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class StudentCoreTest {

    @Test
    void takeDamage_appliesDefenseReductionAndDoesNotGoBelowZero() {
        Student s = new Student("A", "D", Element.Normie, 100, 10, 20, 50);

        // defense/2 = 10
        assertEquals(40, s.takeDamage(50));
        assertEquals(60, s.getCurrentHp());

        // Overkill clamps at 0
        assertEquals(60, s.takeDamage(999));
        assertEquals(0, s.getCurrentHp());
    }

    @Test
    void heal_capsAtMaxHp() {
        Student s = new Student("A", "D", Element.Normie, 100, 10, 0, 50);
        s.takeDamage(60); // no defense => 60 dealt
        assertEquals(40, s.getCurrentHp());

        assertEquals(30, s.heal(30));
        assertEquals(70, s.getCurrentHp());

        assertEquals(30, s.heal(999)); // heals only up to max
        assertEquals(100, s.getCurrentHp());
    }

    @Test
    void gaugeBar_readinessDependsOnSpeedAndHp() {
        Student s = new Student("A", "D", Element.Normie, 100, 10, 0, 100);

        assertFalse(s.isTurnReady());
        for (int i = 0; i < 34; i++) s.tickGaugeBar(); // 34 * 3 = 102
        assertTrue(s.isTurnReady());

        s.takeDamage(999);
        assertFalse(s.isTurnReady());
    }
}

