package Components.Characters;

import Components.Element;
import Components.Skills.Skill;

import java.util.ArrayList;
import java.util.List;

// Inheritance
public abstract class Student{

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

    // Temporary buffs (flat bonuses) with durations measured in "actions" (one action = one skill use by anyone).
    protected int atkBuff = 0;
    protected int atkBuffTurns = 0;
    protected int defBuff = 0;
    protected int defBuffTurns = 0;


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

    // Polymorphism
    // return how much damage dealt
    public int takeDamage(int rawDamage){
        int hpBefore = currentHp;
        int actualDamage = rawDamage - (getEffectiveDefense() / 2);
        if (actualDamage < 0) actualDamage = 0;
        this.currentHp -= actualDamage;
        if (this.currentHp < 0) this.currentHp = 0;
        return hpBefore - currentHp;
    }

    // return how much damage healed
    public int heal(int amount) {
        int hpBefore = currentHp;
        this.currentHp += amount;
        if (this.currentHp > this.maxHp) this.currentHp = this.maxHp;
        return currentHp-hpBefore;
    }

    public void tickGaugeBar(){
        this.gaugeBar += this.speed*0.03;
    }

    public boolean isTurnReady() {
        return this.gaugeBar >= 100 && this.currentHp > 0;
    }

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

    public int getEffectiveAttack() {
        return Math.max(0, attack + (atkBuffTurns > 0 ? atkBuff : 0));
    }

    public int getEffectiveDefense() {
        return Math.max(0, defense + (defBuffTurns > 0 ? defBuff : 0));
    }

    public void applyAttackBuff(int amount, int turns) {
        this.atkBuff = amount;
        this.atkBuffTurns = Math.max(0, turns);
    }

    public void applyDefenseBuff(int amount, int turns) {
        this.defBuff = amount;
        this.defBuffTurns = Math.max(0, turns);
    }

    public void tickStatusEffects() {
        if (atkBuffTurns > 0) atkBuffTurns--;
        if (defBuffTurns > 0) defBuffTurns--;
        if (atkBuffTurns == 0) atkBuff = 0;
        if (defBuffTurns == 0) defBuff = 0;
    }

    public List<Skill> getSkills() {
        return skills;
    }
}
