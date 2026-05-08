package Components.Characters;

import Components.Element;
import Components.Skills.Skill;

public class GenericStudent extends Student {

    public GenericStudent(String name, String description, Element element,
                          int maxHp, int attack, int defense, int speed,
                          Skill... skillList) {
        super(name, description, element, maxHp, attack, defense, speed);
        for (Skill s : skillList) this.skills.add(s);
    }

    public double getGaugeBar() { return gaugeBar; }
}