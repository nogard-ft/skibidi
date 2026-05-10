package Components;

/**
 * The four elemental archetypes that determine skill effectiveness.
 *
 * <p>Type chart (attacker → defender):
 * <ul>
 *   <li>Bully   → Nerd        : ×2.0 (super effective)</li>
 *   <li>Nerd    → BrainRotted : ×1.5 (effective)</li>
 *   <li>BrainRotted → Bully   : ×2.0 (super effective)</li>
 *   <li>Bully   → BrainRotted : ×0.25 (resisted)</li>
 *   <li>Nerd    → Bully       : ×0.5  (not effective)</li>
 *   <li>BrainRotted → Nerd    : ×0    (immune)</li>
 *   <li>Normie  → anything    : ×1    (neutral)</li>
 * </ul>
 */
public enum Element {

    /** Strong against {@link #Nerd}, weak against {@link #BrainRotted}. */
    Bully,

    /** Strong against {@link #BrainRotted}, weak against {@link #Bully}. */
    Nerd,

    /** Strong against {@link #Bully}, immune to {@link #Nerd}. */
    BrainRotted,

    /** Neutral — never gains or suffers type modifiers. */
    Normie


}
