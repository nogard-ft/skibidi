package Components;

import Components.Skills.Skill;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a playable character in the game.
 *
 * <p>Each student has base combat stats (HP, ATK, DEF, SPD), an {@link Element},
 * a list of {@link Components.Skills.Skill}s, and a gauge bar that fills over time based on speed.
 * When the gauge reaches 100 the student becomes turn-ready.
 */
public class Student{

    // Access Modifiers
    protected String name;
    protected String description;
    protected Element element;

    protected int currentHp;
    protected int maxHp;
    protected int attack;
    protected int defense; // no getter needed : Encapsulation
    protected int speed; // no getter needed : Encapsulation

    protected double gaugeBar = 0; // ranges between 0,100
    protected List<Skill> skills = new ArrayList<Skill>(); // A form of Polymorphism (ArrayList -> List)


    /**
     * Creates a student with no skills.
     *
     * @param name        display name
     * @param description flavour text shown in the UI
     * @param element     the student's elemental type
     * @param maxHp       maximum (and starting) hit points
     * @param attack      base attack stat used in damage calculations
     * @param defense     base defense stat; halved and subtracted from incoming damage
     * @param speed       determines how quickly the gauge bar fills each tick
     */
    public Student (String name , String description, Element element, int maxHp, int attack, int defense, int speed) {
        this.name = name;
        this.description = description;
        this.element = element;
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
    }

    /**
     * Creates a student and pre-loads skills.
     *
     * @param name        display name
     * @param description flavour text shown in the UI
     * @param element     the student's elemental type
     * @param maxHp       maximum hit points
     * @param attack      base attack stat
     * @param defense     base defense stat
     * @param speed       gauge-fill speed
     * @param skillList   one or more skills to add immediately
     */
    public Student (String name , String description, Element element, int maxHp, int attack, int defense, int speed,
                    Skill... skillList) {
        this(name, description, element, maxHp, attack, defense, speed);
        for (Skill s : skillList) this.skills.add(s);
    }

    /**
     * Applies damage after subtracting the defense reduction ({@code defense / 2}).
     * HP is clamped to 0 (cannot go negative).
     *
     * @param rawDamage incoming damage before defense reduction
     * @return the actual HP lost (0 if defense absorbs everything)
     */
    public int takeDamage(int rawDamage){
        int hpBefore = currentHp;
        int actualDamage = rawDamage - (this.defense / 2);
        if (actualDamage < 0) actualDamage = 0;
        this.currentHp -= actualDamage;
        if (this.currentHp < 0) this.currentHp = 0;
        return hpBefore - currentHp;
    }

    /**
     * Restores HP by {@code amount}, capped at {@code maxHp}.
     *
     * @param amount the number of HP to restore
     * @return the actual HP gained (may be less than {@code amount} if near full)
     */
    public int heal(int amount) {
        int hpBefore = currentHp;
        this.currentHp += amount;
        if (this.currentHp > this.maxHp) this.currentHp = this.maxHp;
        return currentHp-hpBefore;
    }

    /**
     * Advances the gauge bar by {@code speed × 0.03} each call.
     * Called every game-loop tick for all living students.
     */
    public void tickGaugeBar(){
        this.gaugeBar += this.speed*0.03;
    }

    /**
     * Returns {@code true} when the gauge has reached 100 and the student is alive.
     *
     * @return {@code true} if this student should take their turn
     */
    public boolean isTurnReady() {
        return this.gaugeBar >= 100 && this.currentHp > 0;
    }

    /** Resets the gauge bar to 0 after the student has taken their turn. */
    public void resetAttackBar() {
        this.gaugeBar = 0;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Element getElement() {
        return element;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getAttack() {
        return attack;
    }

    public int getDefense() {
        return defense;
    }

    public int getSpeed() {
        return speed;
    }

    public double getGaugeBar() {
        return gaugeBar;
    }

    /**
     * Permanently adds {@code amount} to the attack stat (clamped at 0).
     *
     * @param amount positive to buff, negative to debuff
     */
    public void applyAttackBuff(int amount) {
        this.attack = Math.max(0, this.attack + amount);
    }

    /**
     * Permanently adds {@code amount} to the defense stat (clamped at 0).
     *
     * @param amount positive to buff, negative to debuff
     */
    public void applyDefenseBuff(int amount) {
        this.defense = Math.max(0, this.defense + amount);
    }

    /**
     * Permanently adds {@code amount} to the speed stat (clamped at 0).
     * Affects how fast the gauge fills from the next tick onward.
     *
     * @param amount positive to buff, negative to debuff
     */
    public void applySpeedBuff(int amount) {
        this.speed = Math.max(0, this.speed + amount);
    }

    public List<Skill> getSkills() {
        return skills;
    }
}
