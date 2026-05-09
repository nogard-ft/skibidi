package Components.Skills;

import Components.Characters.Student;
import Components.Element;

import java.util.ArrayList;
import java.util.List;

public class HealSkill extends Skill {

    private final int healAmount;
    private final boolean aoe;

    public HealSkill(String name, String description, Element element,
                     int coolDown, int healAmount, boolean aoe) {
        super(name, description, element, coolDown);
        this.healAmount = healAmount;
        this.aoe = aoe;
    }

    public int getHealAmount() {
        return healAmount;
    }

    @Override
    public TargetSide getTargetSide() {
        return TargetSide.ALLY;
    }

    @Override
    public TargetMode getTargetMode() {
        return aoe ? TargetMode.AOE : TargetMode.SINGLE;
    }

    @Override
    public List<String> execute(Student caster, List<Student> targets) {
        List<String> lines = new ArrayList<>();
        for (Student target : targets) {
            if (target.getCurrentHp() <= 0) continue;
            int healed = target.heal(healAmount);
            lines.add("   " + target.getName() + " healed " + healed + " HP"
                + "  [" + target.getCurrentHp() + "/" + target.getMaxHp() + " HP]");
        }
        return lines;
    }
}

