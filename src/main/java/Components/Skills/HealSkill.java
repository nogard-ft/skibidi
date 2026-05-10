package Components.Skills;

import Components.Student;
import Components.Element;

import java.util.ArrayList;
import java.util.List;

/**
 * A support skill that restores HP to one or all living allies.
 * Dead students (HP = 0) are skipped and cannot be revived.
 */
public class HealSkill extends Skill {

    /** Fixed HP restored to each target. */
    private final int healAmount;

    /** {@code true} → heals all living allies; {@code false} → single ally. */
    private final boolean aoe;

    /**
     * @param name        display name
     * @param description tooltip text
     * @param element     elemental type (usually Normie for heal skills)
     * @param coolDown    turns unavailable after use
     * @param healAmount  HP restored per target
     * @param aoe         {@code true} to heal the whole team
     */
    public HealSkill(String name, String description, Element element,
                     int coolDown, int healAmount, boolean aoe) {
        super(name, description, element, coolDown);
        this.healAmount = healAmount;
        this.aoe = aoe;
    }

    /** @return the fixed HP restored to each target */
    public int getHealAmount() { return healAmount; }

    /** @return {@link TargetSide#ALLY} */
    @Override
    public TargetSide getTargetSide() { return TargetSide.ALLY; }

    /** @return {@link TargetMode#AOE} if {@code aoe} is true, else {@link TargetMode#SINGLE} */
    @Override
    public TargetMode getTargetMode() { return aoe ? TargetMode.AOE : TargetMode.SINGLE; }

    /**
     * Heals each living target by {@code healAmount} (capped at their max HP).
     *
     * @param caster  the student using this skill
     * @param targets ally targets to heal
     * @return log lines showing HP gained and current HP per target
     */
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