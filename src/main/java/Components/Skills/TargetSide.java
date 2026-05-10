package Components.Skills;

/**
 * Describes which side of the battlefield a skill targets.
 */
public enum TargetSide {

    /** Targets units on the opposing team. */
    ENEMY,

    /** Targets units on the caster's own team. */
    ALLY,

    /** Targets only the caster. */
    SELF
}

