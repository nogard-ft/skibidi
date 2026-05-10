import Components.Element;
import Components.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class StudentTest {

    private Student s;

    @BeforeEach
    void setUp() {
        // name, desc, element, maxHp, atk, def, spd
        s = new Student("Test", "x", Element.Normie, 100, 50, 20, 60);
    }

    // ── Constructor ──────────────────────────────────────────────

    @Test
    void constructor_setsAllStats() {
        assertEquals("Test",         s.getName());
        assertEquals(Element.Normie, s.getElement());
        assertEquals(100,            s.getMaxHp());
        assertEquals(100,            s.getCurrentHp());   // starts at full
        assertEquals(50,             s.getAttack());
        assertEquals(20,             s.getDefense());
        assertEquals(60,             s.getSpeed());
        assertEquals(0.0,            s.getGaugeBar(), 1e-9);
    }

    @Test
    void constructor_withSkills_addsSkillsToList() {
        var skill = new Components.Skills.SingleTargetAttackSkill("Hit", "x", Element.Normie, 0, 10);
        Student t = new Student("T", "x", Element.Normie, 100, 10, 0, 50, skill);
        assertEquals(1, t.getSkills().size());
    }

    // ── takeDamage ───────────────────────────────────────────────

    @Test
    void takeDamage_defenseReducesDamage() {
        // def=20 → reduction = 20/2 = 10; raw=50 → actual=40
        int dealt = s.takeDamage(50);
        assertEquals(40, dealt);
        assertEquals(60, s.getCurrentHp());
    }

    @Test
    void takeDamage_returnsActualDamageDealt() {
        assertEquals(40, s.takeDamage(50));
    }

    @Test
    void takeDamage_cannotGoBelowZero() {
        s.takeDamage(9999);
        assertEquals(0, s.getCurrentHp());
    }

    @Test
    void takeDamage_overkillReturnsRemainingHp() {
        // HP=100, def=20, raw=9999 → actual=9989 but clamped to 100
        int dealt = s.takeDamage(9999);
        assertEquals(100, dealt);   // all HP was consumed
        assertEquals(0,   s.getCurrentHp());
    }

    @Test
    void takeDamage_negativeActualDamageClampedToZero() {
        // raw < defense/2 → actual damage = 0
        int dealt = s.takeDamage(5);   // 5 - 10 = -5 → 0
        assertEquals(0, dealt);
        assertEquals(100, s.getCurrentHp());
    }

    // ── heal ─────────────────────────────────────────────────────

    @Test
    void heal_restoresHp() {
        s.takeDamage(50);   // 50-10=40 dealt → HP=60
        int healed = s.heal(20);
        assertEquals(20, healed);
        assertEquals(80, s.getCurrentHp());
    }

    @Test
    void heal_capsAtMaxHp() {
        s.takeDamage(50);          // HP → 60
        int healed = s.heal(9999);
        assertEquals(40, healed);  // only 40 was missing
        assertEquals(100, s.getCurrentHp());
    }

    @Test
    void heal_returnsAmountActuallyHealed() {
        s.takeDamage(50);   // HP → 60
        assertEquals(10, s.heal(10));
        assertEquals(70, s.getCurrentHp());
    }

    @Test
    void heal_fullHpReturnsZero() {
        assertEquals(0, s.heal(50));
        assertEquals(100, s.getCurrentHp());
    }

    // ── gaugeBar / isTurnReady ────────────────────────────────────

    @Test
    void tickGaugeBar_incrementsBySpeedFactor() {
        s.tickGaugeBar();   // speed=60 → +1.8
        assertEquals(60 * 0.03, s.getGaugeBar(), 1e-9);
    }

    @Test
    void isTurnReady_falseBelow100() {
        for (int i = 0; i < 55; i++) s.tickGaugeBar(); // 55*1.8 = 99
        assertFalse(s.isTurnReady());
    }

    @Test
    void isTurnReady_trueAtOrAbove100() {
        for (int i = 0; i < 56; i++) s.tickGaugeBar(); // 56*1.8 = 100.8
        assertTrue(s.isTurnReady());
    }

    @Test
    void isTurnReady_falseWhenDead() {
        for (int i = 0; i < 60; i++) s.tickGaugeBar();
        assertTrue(s.isTurnReady());
        s.takeDamage(9999);
        assertFalse(s.isTurnReady());
    }

    @Test
    void resetAttackBar_clearsGauge() {
        for (int i = 0; i < 60; i++) s.tickGaugeBar();
        s.resetAttackBar();
        assertEquals(0.0, s.getGaugeBar(), 1e-9);
        assertFalse(s.isTurnReady());
    }

    // ── buffs ─────────────────────────────────────────────────────

    @Test
    void applyAttackBuff_increases() {
        s.applyAttackBuff(10);
        assertEquals(60, s.getAttack());
    }

    @Test
    void applyAttackBuff_negativeClampedAtZero() {
        s.applyAttackBuff(-9999);
        assertEquals(0, s.getAttack());
    }

    @Test
    void applyDefenseBuff_increases() {
        s.applyDefenseBuff(10);
        assertEquals(30, s.getDefense());
    }

    @Test
    void applyDefenseBuff_negativeClampedAtZero() {
        s.applyDefenseBuff(-9999);
        assertEquals(0, s.getDefense());
    }

    @Test
    void applySpeedBuff_increases() {
        s.applySpeedBuff(20);
        assertEquals(80, s.getSpeed());
    }

    @Test
    void applySpeedBuff_negativeClampedAtZero() {
        s.applySpeedBuff(-9999);
        assertEquals(0, s.getSpeed());
    }
}