package Components;

import Components.Skills.Skill;

import java.util.ArrayList;
import java.util.List;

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

    public Student (String name , String description, Element element, int maxHp, int attack, int defense, int speed,
                    Skill... skillList) {
        this(name, description, element, maxHp, attack, defense, speed);
        for (Skill s : skillList) this.skills.add(s);
    }

    // Polymorphism
    // return how much damage dealt
    public int takeDamage(int rawDamage){
        int hpBefore = currentHp;
        int actualDamage = rawDamage - (this.defense / 2);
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

    public int getDefense() {
        return defense;
    }

    public int getSpeed() {
        return speed;
    }

    public double getGaugeBar() {
        return gaugeBar;
    }

    public void applyAttackBuff(int amount) {
        this.attack = Math.max(0, this.attack + amount);
    }

    public void applyDefenseBuff(int amount) {
        this.defense = Math.max(0, this.defense + amount);
    }

    public void applySpeedBuff(int amount) {
        this.speed = Math.max(0, this.speed + amount);
    }

    public List<Skill> getSkills() {
        return skills;
    }
}
