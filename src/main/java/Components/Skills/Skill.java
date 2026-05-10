package Components.Skills;

import Components.Element;
import Components.ElementEffect;
import Components.Student;

import java.util.List;

/**
 * Base class for every skill in the game.
 *
 * <p>Each skill has an {@link Element}, a cooldown counter, and an {@link #execute} method
 * that mutates the target {@link Student}s and returns log lines for the battle log.
 * Concrete subclasses define the targeting behaviour
 * ({@link #getTargetSide()}, {@link #getTargetMode()}) and effect.
 */
public abstract class Skill implements ElementEffect {

    protected String name;
    protected String description;
    protected Element element;

    /** The number of turns this skill is unavailable after being used. */
    protected int coolDown;

    /** Turns remaining before the skill can be used again; 0 means ready. */
    protected int currentCoolDown = 0;

    /**
     * @param name        display name of the skill
     * @param description flavour / tooltip text
     * @param element     elemental type used for damage multipliers
     * @param coolDown    turns the skill is locked after use (0 = no cooldown)
     */
    public Skill(String name, String description, Element element, int coolDown) {
        this.name = name;
        this.description = description;
        this.element = element;
        this.coolDown = coolDown;
    }

    /**
     * Computes the type-effectiveness multiplier when this skill's element is used
     * against {@code targetElement}.
     *
     * @param targetElement the element of the defending target
     * @return damage multiplier (e.g. 2.0, 0.5, 0.0)
     */
    @Override
    public double calculateElementBonusAgainst(Element targetElement) {
        Element skillElement = element;
        if(targetElement == Element.Normie || skillElement == Element.Normie)return 1;

        if(skillElement == Element.Bully && targetElement == Element.Nerd) return 2;
        if(skillElement == Element.Nerd && targetElement == Element.BrainRotted) return 1.5;
        if(skillElement == Element.BrainRotted && targetElement == Element.Bully) return 2;

        if(skillElement == Element.Nerd && targetElement == Element.Bully) return 0.5;
        if(skillElement == Element.BrainRotted && targetElement == Element.Nerd) return 0;
        if(skillElement == Element.Bully && targetElement == Element.BrainRotted) return 0.25;

        return 1;
    }

    /** @return the skill's display name */
    public String getName() { return name; }

    /** @return the skill's tooltip / flavour description */
    public String getDescription() { return description; }

    /** @return the elemental type of this skill */
    @Override
    public Element getElement() { return element; }

    /** @return the base cooldown (turns locked after use) */
    public int getCoolDown() { return coolDown; }

    /** @return turns remaining on the current cooldown; 0 when ready */
    public int getCurrentCoolDown() { return currentCoolDown; }

    /**
     * Returns {@code true} if the skill is available to use this turn.
     *
     * @return {@code true} when {@code currentCoolDown == 0}
     */
    public boolean isReady() { return currentCoolDown == 0; }

    /** Sets {@code currentCoolDown} to {@code coolDown}. Called after the skill is executed. */
    public void use() { currentCoolDown = coolDown; }

    /** Decrements {@code currentCoolDown} by one each time another skill is used. */
    public void tickCoolDown() {
        if (currentCoolDown > 0) currentCoolDown--;
    }

    /**
     * Returns {@code true} if this skill applies element multipliers to its damage.
     * Defaults to {@code false}; attack skills override this to {@code true}.
     *
     * @return whether the battle log should display type-effectiveness messages
     */
    public boolean usesElementMultiplier() { return false; }

    /**
     * Declares which side of the field this skill targets.
     *
     * @return {@link TargetSide#ENEMY}, {@link TargetSide#ALLY}, or {@link TargetSide#SELF}
     */
    public abstract TargetSide getTargetSide();

    /**
     * Declares how many units this skill hits.
     *
     * @return {@link TargetMode#SINGLE}, {@link TargetMode#AOE}, or {@link TargetMode#SELF}
     */
    public abstract TargetMode getTargetMode();

    /**
     * Executes the skill effect on the provided targets.
     *
     * <p>Implementations should mutate the target students (deal damage, heal, apply buffs)
     * and return one or more human-readable log lines describing what happened.
     *
     * @param caster  the student using this skill
     * @param targets the list of students to affect (may be filtered by the caller)
     * @return a list of log strings to append to the battle log
     */
    public abstract List<String> execute(Student caster, List<Student> targets);
}