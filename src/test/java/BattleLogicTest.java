import Components.Element;
import Components.Student;
import Components.Skills.*;
import Logic.GameManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the battle logic that BattleScreen orchestrates:
 * skill execution → cooldown → gauge reset → game-over detection.
 * No JavaFX required — all assertions are on Student / Skill / GameManager state.
 */
public class BattleLogicTest {

    private Student attacker;
    private Student target;

    @BeforeEach
    void setUp() {
        attacker = new Student("Attacker", "x", Element.Normie, 200, 60, 0, 80);
        target   = new Student("Target",   "x", Element.Normie, 200, 60, 0, 80);
    }

    // ── Skill execution changes target state ──────────────────────

    @Test
    void executeAttack_reducesTargetHp() {
        Skill sk = new SingleTargetAttackSkill("Hit", "x", Element.Normie, 2, 30);
        sk.execute(attacker, List.of(target));
        // raw = (60+30)*1 = 90; def=0 → dealt=90
        assertEquals(110, target.getCurrentHp());
    }

    @Test
    void executeHeal_restoresTargetHp() {
        target.takeDamage(80);
        assertEquals(120, target.getCurrentHp());
        Skill heal = new HealSkill("Heal", "x", Element.Normie, 2, 50, false);
        heal.execute(attacker, List.of(target));
        assertEquals(170, target.getCurrentHp());
    }

    @Test
    void executeAttackBuff_raisesTargetAttack() {
        Skill buff = new AttackBuffSkill("Buff", "x", Element.Normie, 2, 20, false);
        buff.execute(attacker, List.of(attacker));
        assertEquals(80, attacker.getAttack());
    }

    // ── After skill use: cooldown is set ─────────────────────────

    @Test
    void afterSkillUse_cooldownIsSet() {
        Skill sk = new SingleTargetAttackSkill("Hit", "x", Element.Normie, 3, 20);
        assertTrue(sk.isReady());
        sk.execute(attacker, List.of(target));
        sk.use();
        assertFalse(sk.isReady());
        assertEquals(3, sk.getCurrentCoolDown());
    }

    @Test
    void afterSkillUse_attackerGaugeResets() {
        for (int i = 0; i < 42; i++) attacker.tickGaugeBar(); // fill gauge
        assertTrue(attacker.isTurnReady());
        attacker.resetAttackBar();
        assertEquals(0.0, attacker.getGaugeBar(), 1e-9);
        assertFalse(attacker.isTurnReady());
    }

    // ── Other skills tick cooldown when one skill is used ─────────

    @Test
    void otherSkillsCooldownTick_onlyForSameStudentTurn() {
        Skill used   = new SingleTargetAttackSkill("A", "x", Element.Normie, 2, 10);
        Skill other1 = new SingleTargetAttackSkill("B", "x", Element.Normie, 3, 10);
        Skill other2 = new HealSkill("C", "x", Element.Normie, 4, 30, false);

        Student actor = new Student("Actor", "x", Element.Normie, 200, 60, 0, 80, used, other1, other2);

        Skill enemySkill = new SingleTargetAttackSkill("Enemy", "x", Element.Normie, 5, 10);
        Student enemy = new Student("Enemy", "x", Element.Normie, 200, 60, 0, 80, enemySkill);

        other1.use();     // cd=3
        other2.use();     // cd=4
        enemySkill.use(); // cd=5

        // intended behaviour (matches BattleScreen):
        // after ACTOR uses "used", only ACTOR's other skills tick.
        for (Skill sk : actor.getSkills()) {
            if (sk != used) sk.tickCoolDown();
        }

        assertEquals(2, other1.getCurrentCoolDown());
        assertEquals(3, other2.getCurrentCoolDown());
        assertEquals(5, enemySkill.getCurrentCoolDown()); // untouched: enemy didn't take a turn
        assertTrue(used.isReady()); // used skill not ticked on the same action
    }

    // ── Element advantage in battle ───────────────────────────────

    @Test
    void elementAdvantage_bullyDealsMoreDamageToNerd() {
        Student bully = new Student("Bully", "x", Element.Bully, 200, 50, 0, 50);
        Student nerd  = new Student("Nerd",  "x", Element.Nerd,  200, 50, 0, 50);
        Student norm  = new Student("Norm",  "x", Element.Normie,200, 50, 0, 50);

        Skill sk = new SingleTargetAttackSkill("Hit", "x", Element.Bully, 0, 20);
        // vs Nerd: (50+20)*2 = 140 damage
        sk.execute(bully, List.of(nerd));
        // vs Normie: (50+20)*1 = 70 damage
        sk.execute(bully, List.of(norm));

        assertTrue(nerd.getCurrentHp() < norm.getCurrentHp());
    }

    @Test
    void elementImmunity_brainRottedVsNerdDealsNothing() {
        Student rot  = new Student("Rot",  "x", Element.BrainRotted, 200, 100, 0, 50);
        Student nerd = new Student("Nerd", "x", Element.Nerd,        200, 50,  0, 50);

        Skill sk = new SingleTargetAttackSkill("Hit", "x", Element.BrainRotted, 0, 80);
        sk.execute(rot, List.of(nerd));
        assertEquals(200, nerd.getCurrentHp()); // immune
    }

    // ── Kill sequence ─────────────────────────────────────────────

    @Test
    void repeatAttack_eventuallKillsTarget() {
        Skill sk = new SingleTargetAttackSkill("Hit", "x", Element.Normie, 0, 50);
        for (int i = 0; i < 10; i++) {
            sk.execute(attacker, List.of(target));
        }
        assertEquals(0, target.getCurrentHp());
    }

    @Test
    void deadTarget_noLongerTurnReady() {
        for (int i = 0; i < 45; i++) target.tickGaugeBar();
        target.takeDamage(9999);
        assertFalse(target.isTurnReady());
    }

    // ── GameManager integration ───────────────────────────────────

    @Test
    void gameOver_detectedAfterAllEnemiesDie() {
        GameManager gm = new GameManager();
        Student alive = new Student("Alive", "x", Element.Normie, 100, 10, 0, 50);
        Student dead  = new Student("Dead",  "x", Element.Normie, 100, 10, 0, 50);
        dead.takeDamage(9999);

        gm.addStudentToTeam(alive, 1);
        gm.addStudentToTeam(alive, 1);
        gm.addStudentToTeam(alive, 1);
        gm.addStudentToTeam(dead, 2);
        gm.addStudentToTeam(dead, 2);
        gm.addStudentToTeam(dead, 2);

        assertTrue(gm.isGameOver());
    }

    @Test
    void stalemate_detectedAfterMaxTurns() {
        GameManager gm = new GameManager();
        for (int i = 0; i < 200; i++) gm.incrementTurn();
        assertTrue(gm.isStalemate());
    }

    @Test
    void turnIncrement_oncePerSkillExecution() {
        GameManager gm = new GameManager();
        assertFalse(gm.isStalemate());

        // simulate 5 skill executions
        for (int i = 0; i < 5; i++) gm.incrementTurn();
        assertFalse(gm.isStalemate());
    }

    // ── AoE in battle ────────────────────────────────────────────

    @Test
    void aoeAttack_damagesEntireEnemyTeam() {
        Student t1 = new Student("T1", "x", Element.Normie, 200, 50, 0, 50);
        Student t2 = new Student("T2", "x", Element.Normie, 200, 50, 0, 50);
        Student t3 = new Student("T3", "x", Element.Normie, 200, 50, 0, 50);
        Skill aoe = new AoeAttackSkill("Wave", "x", Element.Normie, 0, 40);

        aoe.execute(attacker, List.of(t1, t2, t3));

        assertTrue(t1.getCurrentHp() < 200);
        assertTrue(t2.getCurrentHp() < 200);
        assertTrue(t3.getCurrentHp() < 200);
    }

    @Test
    void aoeAttack_skipsAlreadyDeadMembers() {
        Student alive = new Student("Alive", "x", Element.Normie, 200, 50, 0, 50);
        Student dead  = new Student("Dead",  "x", Element.Normie, 200, 50, 0, 50);
        dead.takeDamage(9999);

        Skill aoe = new AoeAttackSkill("Wave", "x", Element.Normie, 0, 30);
        aoe.execute(attacker, List.of(dead, alive));

        assertEquals(0,   dead.getCurrentHp());   // unchanged
        assertTrue(alive.getCurrentHp() < 200);
    }
}
