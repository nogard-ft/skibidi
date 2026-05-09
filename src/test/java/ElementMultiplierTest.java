import Components.Element;
import Components.Skills.SingleTargetAttackSkill;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ElementMultiplierTest {

    @Test
    void elementMultiplier_matrixMatchesRules() {
        SingleTargetAttackSkill bully = new SingleTargetAttackSkill("x", "x", Element.Bully, 0, 0);
        SingleTargetAttackSkill nerd = new SingleTargetAttackSkill("x", "x", Element.Nerd, 0, 0);
        SingleTargetAttackSkill rot = new SingleTargetAttackSkill("x", "x", Element.BrainRotted, 0, 0);
        SingleTargetAttackSkill normie = new SingleTargetAttackSkill("x", "x", Element.Normie, 0, 0);

        // Normie always neutral
        assertEquals(1.0, normie.calculateElementBonusAgainst(Element.Bully));
        assertEquals(1.0, bully.calculateElementBonusAgainst(Element.Normie));

        // Bully
        assertEquals(2.0, bully.calculateElementBonusAgainst(Element.Nerd));
        assertEquals(0.25, bully.calculateElementBonusAgainst(Element.BrainRotted));
        assertEquals(1.0, bully.calculateElementBonusAgainst(Element.Bully));

        // Nerd
        assertEquals(1.5, nerd.calculateElementBonusAgainst(Element.BrainRotted));
        assertEquals(0.5, nerd.calculateElementBonusAgainst(Element.Bully));
        assertEquals(1.0, nerd.calculateElementBonusAgainst(Element.Nerd));

        // BrainRotted
        assertEquals(2.0, rot.calculateElementBonusAgainst(Element.Bully));
        assertEquals(0.0, rot.calculateElementBonusAgainst(Element.Nerd));
        assertEquals(1.0, rot.calculateElementBonusAgainst(Element.BrainRotted));
    }
}

