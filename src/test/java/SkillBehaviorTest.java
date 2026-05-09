import Components.Element;
import Components.Student;
import Components.Skills.*;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class SkillBehaviorTest {

    @Test
    void cooldown_useAndTick() {
        Skill s = new SingleTargetAttackSkill("Hit", "x", Element.Normie, 3, 10);
        assertTrue(s.isReady());
        assertEquals(0, s.getCurrentCoolDown());

        s.use();
        assertFalse(s.isReady());
        assertEquals(3, s.getCurrentCoolDown());

        s.tickCoolDown();
        assertEquals(2, s.getCurrentCoolDown());
        s.tickCoolDown();
        s.tickCoolDown();
        assertEquals(0, s.getCurrentCoolDown());
        assertTrue(s.isReady());
    }

    @Test
    void attackBuff_increasesAttackStat() {
        Student target = new Student("T", "x", Element.Normie, 100, 50, 0, 50);
        Skill buff = new AttackBuffSkill("Buff", "x", Element.Normie, 0, 10, false);

        buff.execute(target, Collections.singletonList(target));
        assertEquals(60, target.getAttack());
    }

    @Test
    void defenseBuff_increasesDefenseStat() {
        Student target = new Student("T", "x", Element.Normie, 100, 10, 20, 50);
        Skill buff = new DefenseBuffSkill("Buff", "x", Element.Normie, 0, 10, false);

        buff.execute(target, Collections.singletonList(target));
        assertEquals(30, target.getDefense());
    }

    @Test
    void speedBuff_increasesSpeedStatAndGaugeGain() {
        Student target = new Student("T", "x", Element.Normie, 100, 10, 0, 50);
        double before = target.getGaugeBar();
        target.tickGaugeBar();
        double gainAt50 = target.getGaugeBar() - before;

        Skill buff = new SpeedBuffSkill("Buff", "x", Element.Normie, 0, 50, false);
        buff.execute(target, Collections.singletonList(target));
        assertEquals(100, target.getSpeed());

        before = target.getGaugeBar();
        target.tickGaugeBar();
        double gainAt100 = target.getGaugeBar() - before;

        assertTrue(gainAt100 > gainAt50);
    }

    @Test
    void healSkill_restoresHp() {
        Student target = new Student("T", "x", Element.Normie, 100, 10, 0, 50);
        target.takeDamage(60); // 60 dealt
        assertEquals(40, target.getCurrentHp());

        Skill heal = new HealSkill("Heal", "x", Element.Normie, 0, 30, false);
        heal.execute(target, Collections.singletonList(target));
        assertEquals(70, target.getCurrentHp());
    }

    @Test
    void aoeAttack_hitsMultipleTargets() {
        Student a = new Student("A", "x", Element.Normie, 100, 20, 0, 50);
        Student t1 = new Student("T1", "x", Element.Normie, 100, 10, 0, 50);
        Student t2 = new Student("T2", "x", Element.Normie, 100, 10, 0, 50);

        Skill aoe = new AoeAttackSkill("AoE", "x", Element.Normie, 0, 10);
        aoe.execute(a, java.util.List.of(t1, t2));

        assertTrue(t1.getCurrentHp() < 100);
        assertTrue(t2.getCurrentHp() < 100);
    }
}

