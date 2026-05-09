package Components.Skills;

import Components.Student;
import Components.Element;

import java.util.ArrayList;
import java.util.List;

public class DefenseBuffSkill extends Skill {

    private final int amount;
    private final boolean aoe;

    public DefenseBuffSkill(String name, String description, Element element,
                            int coolDown, int amount, boolean aoe) {
        super(name, description, element, coolDown);
        this.amount = amount;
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
            target.applyDefenseBuff(amount);
            lines.add("   " + target.getName() + " gains DEF +" + amount);
        }
        return lines;
    }
}
