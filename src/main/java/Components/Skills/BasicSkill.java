package Components.Skills;

import Components.Element;

public class BasicSkill extends Skill {

    private final int     baseDamage;
    private final boolean aoe;

    public BasicSkill(String name, String description, Element element,
                      int coolDown, int baseDamage, boolean aoe) {
        super(name, description, element, coolDown);
        this.baseDamage = baseDamage;
        this.aoe        = aoe;
    }

    public int     getBaseDamage() { return baseDamage; }
    public boolean isAoe()         { return aoe; }

    public void use()          { currentCoolDown = coolDown; }
    public void tickCoolDown() { if (currentCoolDown > 0) currentCoolDown--; }
}