package Components.Skills;

import Components.Characters.Student;
import Components.Element;

import java.util.ArrayList;
import java.util.List;

public class DefenseBuffSkill extends Skill {

    private final int amount;
    private final int turns;
    private final boolean aoe;

    public DefenseBuffSkill(String name, String description, Element element,
                            int coolDown, int amount, int turns, boolean aoe) {
        super(name, description, element, coolDown);
        this.amount = amount;
        this.turns = turns;
        this.aoe = aoe;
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
            target.applyDefenseBuff(amount, turns);
            lines.add("   " + target.getName() + " gains DEF +" + amount + " for " + turns + " action(s)");
        }
        return lines;
    }
}

