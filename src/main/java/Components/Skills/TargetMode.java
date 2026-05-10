package Components.Skills;

/**
 * Describes how many units a skill affects when executed.
 */
public enum TargetMode {

    /** Hits exactly one chosen unit. */
    SINGLE,

    /** Hits all living units on the target side simultaneously. */
    AOE,

    /** Affects only the caster. */
    SELF
}

