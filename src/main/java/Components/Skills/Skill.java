package Components.Skills;

import Components.Element;
import Components.ElementEffect;
import Components.Characters.Student;

import java.util.List;

// Interface && Inheritance
public abstract class Skill implements ElementEffect {

    // Access Modifiers
    protected String name;
    protected String description;
    protected Element element;
    protected int coolDown;
    protected int currentCoolDown = 0;


    public Skill(String name, String description, Element element, int coolDown) {
        this.name = name;
        this.description = description;
        this.element = element;
        this.coolDown = coolDown;
    }

    @Override
    public double calculateElementBonusAgainst(Element targetElement) {
        Element skillElement = element;
        if(targetElement == Element.Normie || skillElement == Element.Normie)return 1;

        if(skillElement == Element.Bully && targetElement == Element.Nerd) return 2;
        if(skillElement == Element.Nerd && targetElement == Element.BrainRotted) return 1.5; // Yapping educated session for brainrotted
        if(skillElement == Element.BrainRotted && targetElement == Element.Bully) return 2; // Pro ragebait

        if(skillElement == Element.Nerd && targetElement == Element.Bully) return 0.5;
        if(skillElement == Element.BrainRotted && targetElement == Element.Nerd) return 0; // Nerd immune to brainrotted
        if(skillElement == Element.Bully && targetElement == Element.BrainRotted) return 0.25; // Brain too rotted to feel the punch

        return 1;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public Element getElement() {
        return element;
    }

    public int getCoolDown() {
        return coolDown;
    }

    public int getCurrentCoolDown() {
        return currentCoolDown;
    }

    public boolean isReady() {
        return currentCoolDown == 0;
    }

    public void use() {
        currentCoolDown = coolDown;
    }

    public void tickCoolDown() {
        if (currentCoolDown > 0) currentCoolDown--;
    }

    /** Whether this skill uses element multipliers and should log effectiveness per target. */
    public boolean usesElementMultiplier() {
        return false;
    }

    public abstract TargetSide getTargetSide();

    public abstract TargetMode getTargetMode();

    /**
     * Execute the skill effect. Implementations should mutate Students (damage/heal/buffs)
     * and return log lines describing what happened (one or more lines).
     */
    public abstract List<String> execute(Student caster, List<Student> targets);

}
