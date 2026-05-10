import Components.Element;
import Components.Student;
import Components.Skills.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SkillTest {

    private Student attacker(Element e) {
        return new Student("Attacker", "x", e, 200, 50, 0, 50);
    }

    private Student target(Element e) {
        return new Student("Target", "x", e, 200, 50, 0, 50);
    }

    // ── Cooldown mechanics ────────────────────────────────────────

    @Test
    void cooldown_startsReady() {
        Skill s = new SingleTargetAttackSkill("x", "x", Element.Normie, 3, 10);
        assertTrue(s.isReady());
        assertEquals(0, s.getCurrentCoolDown());
    }

    @Test
    void cooldown_useSetsCooldown() {
        Skill s = new SingleTargetAttackSkill("x", "x", Element.Normie, 3, 10);
        s.use();
        assertFalse(s.isReady());
        assertEquals(3, s.getCurrentCoolDown());
    }

    @Test
    void cooldown_tickDecrements() {
        Skill s = new SingleTargetAttackSkill("x", "x", Element.Normie, 3, 10);
        s.use();
        s.tickCoolDown();
        assertEquals(2, s.getCurrentCoolDown());
        s.tickCoolDown();
        s.tickCoolDown();
        assertEquals(0, s.getCurrentCoolDown());
        assertTrue(s.isReady());
    }

    @Test
    void cooldown_tickDoesNotGoBelowZero() {
        Skill s = new SingleTargetAttackSkill("x", "x", Element.Normie, 2, 10);
        s.tickCoolDown();
        s.tickCoolDown();
        s.tickCoolDown();   // extra tick
        assertEquals(0, s.getCurrentCoolDown());
    }

    // ── Element multipliers ───────────────────────────────────────

    @Test
    void elementMultiplier_normieAlwaysOne() {
        Skill n = new SingleTargetAttackSkill("x", "x", Element.Normie, 0, 0);
        assertEquals(1.0, n.calculateElementBonusAgainst(Element.Bully),      1e-9);
        assertEquals(1.0, n.calculateElementBonusAgainst(Element.Nerd),       1e-9);
        assertEquals(1.0, n.calculateElementBonusAgainst(Element.BrainRotted),1e-9);
        assertEquals(1.0, n.calculateElementBonusAgainst(Element.Normie),     1e-9);
    }

    @Test
    void elementMultiplier_againstNormieAlwaysOne() {
        assertEquals(1.0, new SingleTargetAttackSkill("x","x",Element.Bully,       0,0).calculateElementBonusAgainst(Element.Normie), 1e-9);
        assertEquals(1.0, new SingleTargetAttackSkill("x","x",Element.Nerd,        0,0).calculateElementBonusAgainst(Element.Normie), 1e-9);
        assertEquals(1.0, new SingleTargetAttackSkill("x","x",Element.BrainRotted, 0,0).calculateElementBonusAgainst(Element.Normie), 1e-9);
    }

    @Test
    void elementMultiplier_bullyVsNerdStrong() {
        Skill b = new SingleTargetAttackSkill("x", "x", Element.Bully, 0, 0);
        assertEquals(2.0,  b.calculateElementBonusAgainst(Element.Nerd),       1e-9);
        assertEquals(0.25, b.calculateElementBonusAgainst(Element.BrainRotted),1e-9);
        assertEquals(1.0,  b.calculateElementBonusAgainst(Element.Bully),      1e-9);
    }

    @Test
    void elementMultiplier_nerdVsBrainRottedStrong() {
        Skill n = new SingleTargetAttackSkill("x", "x", Element.Nerd, 0, 0);
        assertEquals(1.5, n.calculateElementBonusAgainst(Element.BrainRotted), 1e-9);
        assertEquals(0.5, n.calculateElementBonusAgainst(Element.Bully),       1e-9);
        assertEquals(1.0, n.calculateElementBonusAgainst(Element.Nerd),        1e-9);
    }

    @Test
    void elementMultiplier_brainRottedVsBullyStrong() {
        Skill r = new SingleTargetAttackSkill("x", "x", Element.BrainRotted, 0, 0);
        assertEquals(2.0, r.calculateElementBonusAgainst(Element.Bully),       1e-9);
        assertEquals(0.0, r.calculateElementBonusAgainst(Element.Nerd),        1e-9); // immune
        assertEquals(1.0, r.calculateElementBonusAgainst(Element.BrainRotted), 1e-9);
    }

    // ── SingleTargetAttackSkill ───────────────────────────────────

    @Test
    void singleTarget_dealsDamageToTarget() {
        Student a = attacker(Element.Normie); // atk=50
        Student t = target(Element.Normie);   // def=0
        Skill sk = new SingleTargetAttackSkill("x", "x", Element.Normie, 0, 30);
        // raw = (50+30)*1 = 80; def=0 → dealt=80
        sk.execute(a, List.of(t));
        assertEquals(120, t.getCurrentHp());
    }

    @Test
    void singleTarget_appliesElementMultiplier() {
        Student a = attacker(Element.Bully);  // atk=50
        Student t = target(Element.Nerd);     // def=0, Bully vs Nerd = x2
        Skill sk = new SingleTargetAttackSkill("x", "x", Element.Bully, 0, 10);
        // raw = (50+10)*2 = 120
        sk.execute(a, List.of(t));
        assertEquals(80, t.getCurrentHp());
    }

    @Test
    void singleTarget_immunityDealsNoDamage() {
        Student a = attacker(Element.BrainRotted);
        Student t = target(Element.Nerd);   // BrainRotted vs Nerd = x0
        Skill sk = new SingleTargetAttackSkill("x", "x", Element.BrainRotted, 0, 50);
        sk.execute(a, List.of(t));
        assertEquals(200, t.getCurrentHp()); // no damage
    }

    @Test
    void singleTarget_skipsDeadTarget() {
        Student a = attacker(Element.Normie);
        Student t = target(Element.Normie);
        t.takeDamage(9999);
        Skill sk = new SingleTargetAttackSkill("x", "x", Element.Normie, 0, 50);
        sk.execute(a, List.of(t));
        assertEquals(0, t.getCurrentHp()); // unchanged
    }

    @Test
    void singleTarget_usesElementMultiplierReturnsTrue() {
        assertTrue(new SingleTargetAttackSkill("x", "x", Element.Normie, 0, 10).usesElementMultiplier());
    }

    // ── AoeAttackSkill ────────────────────────────────────────────

    @Test
    void aoe_hitsAllAliveTargets() {
        Student a  = attacker(Element.Normie);
        Student t1 = target(Element.Normie);
        Student t2 = target(Element.Normie);
        Skill sk = new AoeAttackSkill("x", "x", Element.Normie, 0, 20);
        sk.execute(a, List.of(t1, t2));
        assertTrue(t1.getCurrentHp() < 200);
        assertTrue(t2.getCurrentHp() < 200);
    }

    @Test
    void aoe_skipsDeadTargets() {
        Student a    = attacker(Element.Normie);
        Student dead = target(Element.Normie);
        Student alive = target(Element.Normie);
        dead.takeDamage(9999);
        int aliveBefore = alive.getCurrentHp();
        Skill sk = new AoeAttackSkill("x", "x", Element.Normie, 0, 20);
        sk.execute(a, List.of(dead, alive));
        assertEquals(0,          dead.getCurrentHp());
        assertTrue(alive.getCurrentHp() < aliveBefore);
    }

    @Test
    void aoe_usesElementMultiplierReturnsTrue() {
        assertTrue(new AoeAttackSkill("x", "x", Element.Normie, 0, 10).usesElementMultiplier());
    }

    // ── HealSkill ─────────────────────────────────────────────────

    @Test
    void heal_restoresTargetHp() {
        Student a = attacker(Element.Normie);
        Student t = target(Element.Normie);
        t.takeDamage(60);   // def=0 → HP=140
        Skill sk = new HealSkill("x", "x", Element.Normie, 0, 40, false);
        sk.execute(a, List.of(t));
        assertEquals(180, t.getCurrentHp());
    }

    @Test
    void heal_skipsDeadTarget() {
        Student a = attacker(Element.Normie);
        Student t = target(Element.Normie);
        t.takeDamage(9999);
        Skill sk = new HealSkill("x", "x", Element.Normie, 0, 50, false);
        sk.execute(a, List.of(t));
        assertEquals(0, t.getCurrentHp()); // dead cannot be healed
    }

    @Test
    void heal_aoeHealsAllAllyTargets() {
        Student a  = attacker(Element.Normie);
        Student t1 = target(Element.Normie);
        Student t2 = target(Element.Normie);
        t1.takeDamage(60);
        t2.takeDamage(40);
        Skill sk = new HealSkill("x", "x", Element.Normie, 0, 30, true);
        sk.execute(a, List.of(t1, t2));
        assertEquals(170, t1.getCurrentHp());
        assertEquals(190, t2.getCurrentHp());
    }

    // ── AttackBuffSkill ───────────────────────────────────────────

    @Test
    void attackBuff_increasesTargetAttack() {
        Student a = attacker(Element.Normie);
        Student t = target(Element.Normie);
        Skill sk = new AttackBuffSkill("x", "x", Element.Normie, 0, 15, false);
        sk.execute(a, List.of(t));
        assertEquals(65, t.getAttack());
    }

    @Test
    void attackBuff_skipsDeadTarget() {
        Student a = attacker(Element.Normie);
        Student t = target(Element.Normie);
        t.takeDamage(9999);
        Skill sk = new AttackBuffSkill("x", "x", Element.Normie, 0, 15, false);
        sk.execute(a, List.of(t));
        assertEquals(50, t.getAttack()); // unchanged
    }

    // ── DefenseBuffSkill ──────────────────────────────────────────

    @Test
    void defenseBuff_increasesTargetDefense() {
        Student a = attacker(Element.Normie);
        Student t = target(Element.Normie);
        Skill sk = new DefenseBuffSkill("x", "x", Element.Normie, 0, 10, false);
        sk.execute(a, List.of(t));
        assertEquals(10, t.getDefense());
    }

    // ── SpeedBuffSkill ────────────────────────────────────────────

    @Test
    void speedBuff_increasesTargetSpeed() {
        Student a = attacker(Element.Normie);
        Student t = target(Element.Normie);
        Skill sk = new SpeedBuffSkill("x", "x", Element.Normie, 0, 30, false);
        sk.execute(a, List.of(t));
        assertEquals(80, t.getSpeed());
    }

    @Test
    void speedBuff_fasterGaugeGainAfterBuff() {
        Student t = target(Element.Normie); // speed=50
        t.tickGaugeBar();
        double before = t.getGaugeBar();

        Skill sk = new SpeedBuffSkill("x", "x", Element.Normie, 0, 50, false);
        sk.execute(target(Element.Normie), List.of(t)); // speed → 100

        t.tickGaugeBar();
        double after = t.getGaugeBar();
        assertTrue((after - before) > before); // second tick gained more
    }
}