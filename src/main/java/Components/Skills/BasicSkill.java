package Components.Skills;

import Components.Element;
import Components.Characters.Student;

import java.util.ArrayList;
import java.util.List;

public class BasicSkill extends Skill {

    private final int     baseDamage;
    private final boolean aoe;

    public BasicSkill(String name, String description, Element element,
                      int coolDown, int baseDamage, boolean aoe) {
        super(name, description, element, coolDown);
        this.baseDamage = baseDamage;
        this.aoe        = aoe;
    }

    public int     getBaseDamage() { return baseDamage; }
    public boolean isAoe()         { return aoe; }

    @Override
    public TargetSide getTargetSide() {
        return TargetSide.ENEMY;
    }

    @Override
    public TargetMode getTargetMode() {
        return aoe ? TargetMode.AOE : TargetMode.SINGLE;
    }

    @Override
    public boolean usesElementMultiplier() {
        return true;
    }

    @Override
    public List<String> execute(Student caster, List<Student> targets) {
        List<String> lines = new ArrayList<>();
        for (Student target : targets) {
            if (target.getCurrentHp() <= 0) continue;

            double mult   = calculateElementBonusAgainst(target.getElement());
            int rawDmg    = (int) ((caster.getEffectiveAttack() + baseDamage) * mult);
            int dealt     = target.takeDamage(rawDmg);

            // BattleScreen also logs effectiveness; keep this focused on the core result line.
            if (mult > 0) {
                lines.add("   " + target.getName() + " took " + dealt + " dmg"
                    + "  [" + target.getCurrentHp() + "/" + target.getMaxHp() + " HP]");
            }
        }
        return lines;
    }
}
