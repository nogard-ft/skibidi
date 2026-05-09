package Components.Skills;

import Components.Characters.Student;
import Components.Element;

import java.util.ArrayList;
import java.util.List;

public class SingleTargetAttackSkill extends Skill {

    private final int baseDamage;

    public SingleTargetAttackSkill(String name, String description, Element element,
                                   int coolDown, int baseDamage) {
        super(name, description, element, coolDown);
        this.baseDamage = baseDamage;
    }

    public int getBaseDamage() {
        return baseDamage;
    }

    @Override
    public boolean usesElementMultiplier() {
        return true;
    }

    @Override
    public TargetSide getTargetSide() {
        return TargetSide.ENEMY;
    }

    @Override
    public TargetMode getTargetMode() {
        return TargetMode.SINGLE;
    }

    @Override
    public List<String> execute(Student caster, List<Student> targets) {
        List<String> lines = new ArrayList<>();
        for (Student target : targets) {
            if (target.getCurrentHp() <= 0) continue;
            double mult = calculateElementBonusAgainst(target.getElement());
            int rawDmg = (int) ((caster.getEffectiveAttack() + baseDamage) * mult);
            int dealt = target.takeDamage(rawDmg);
            if (mult > 0) {
                lines.add("   " + target.getName() + " took " + dealt + " dmg"
                    + "  [" + target.getCurrentHp() + "/" + target.getMaxHp() + " HP]");
            }
        }
        return lines;
    }
}

