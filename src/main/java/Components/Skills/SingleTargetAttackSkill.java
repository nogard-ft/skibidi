package Components.Skills;

import Components.Student;
import Components.Element;

import java.util.ArrayList;
import java.util.List;

/**
 * An attack skill that deals element-modified damage to a single enemy target.
 *
 * <p>Raw damage = ({@code caster.attack} + {@code baseDamage}) × element multiplier.
 * The target's defense reduction is applied inside {@link Components.Student#takeDamage}.
 */
public class SingleTargetAttackSkill extends Skill {

    /** Flat damage bonus added on top of the caster's attack stat. */
    private final int baseDamage;

    /**
     * @param name        display name
     * @param description tooltip text
     * @param element     element used for type-effectiveness
     * @param coolDown    turns unavailable after use
     * @param baseDamage  flat damage added to caster's attack
     */
    public SingleTargetAttackSkill(String name, String description, Element element,
                                   int coolDown, int baseDamage) {
        super(name, description, element, coolDown);
        this.baseDamage = baseDamage;
    }

    /** @return the flat damage component of this skill */
    public int getBaseDamage() { return baseDamage; }

    /** @return {@code true} — attack skills always apply element multipliers */
    @Override
    public boolean usesElementMultiplier() { return true; }

    /** @return {@link TargetSide#ENEMY} */
    @Override
    public TargetSide getTargetSide() { return TargetSide.ENEMY; }

    /** @return {@link TargetMode#SINGLE} */
    @Override
    public TargetMode getTargetMode() { return TargetMode.SINGLE; }

    /**
     * Deals damage to each provided target (immune targets are silently skipped).
     *
     * @param caster  the attacking student
     * @param targets the list containing the chosen target(s)
     * @return log lines describing HP lost per target
     */
    @Override
    public List<String> execute(Student caster, List<Student> targets) {
        List<String> lines = new ArrayList<>();
        for (Student target : targets) {
            if (target.getCurrentHp() <= 0) continue;
            double mult = calculateElementBonusAgainst(target.getElement());
            int rawDmg = (int) ((caster.getAttack() + baseDamage) * mult);
            int dealt = target.takeDamage(rawDmg);
            if (mult > 0) {
                lines.add("   " + target.getName() + " took " + dealt + " dmg"
                    + "  [" + target.getCurrentHp() + "/" + target.getMaxHp() + " HP]");
            }
        }
        return lines;
    }
}