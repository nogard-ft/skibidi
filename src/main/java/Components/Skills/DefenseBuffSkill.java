package Components.Skills;

import Components.Student;
import Components.Element;

import java.util.ArrayList;
import java.util.List;

/**
 * A buff skill that permanently raises the defense stat of one or all allies.
 */
public class DefenseBuffSkill extends Skill {

    /** Amount added to each target's defense stat. */
    private final int amount;

    /** {@code true} → hits all living allies; {@code false} → single ally. */
    private final boolean aoe;

    /**
     * @param name        display name
     * @param description tooltip text
     * @param element     elemental type (usually Normie for buff skills)
     * @param coolDown    turns unavailable after use
     * @param amount      defense points added to each target
     * @param aoe         {@code true} to buff the whole team
     */
    public DefenseBuffSkill(String name, String description, Element element,
                            int coolDown, int amount, boolean aoe) {
        super(name, description, element, coolDown);
        this.amount = amount;
        this.aoe = aoe;
    }

    /** @return {@link TargetSide#ALLY} */
    @Override
    public TargetSide getTargetSide() { return TargetSide.ALLY; }

    /** @return {@link TargetMode#AOE} if {@code aoe} is true, else {@link TargetMode#SINGLE} */
    @Override
    public TargetMode getTargetMode() { return aoe ? TargetMode.AOE : TargetMode.SINGLE; }

    /**
     * Adds {@code amount} to each living target's defense stat.
     *
     * @param caster  the student using this skill
     * @param targets ally targets to buff
     * @return log lines listing the defense gain per target
     */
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