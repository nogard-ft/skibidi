package GUI;

import Components.Element;
import Components.Student;
import Components.Skills.AoeAttackSkill;
import Components.Skills.AttackBuffSkill;
import Components.Skills.DefenseBuffSkill;
import Components.Skills.HealSkill;
import Components.Skills.SingleTargetAttackSkill;
import Components.Skills.SpeedBuffSkill;

import java.util.ArrayList;
import java.util.List;

public class StudentRoster {

    public static List<Student> createAllStudents() {
        List<Student> r = new ArrayList<>();

        // Roster spec:
        // - Each character has at least 1 quick attack of its own element with 0 cooldown.
        // - Each element has: Tank, Buffer, DPS Sniper, DPS Sweeper, Healer
        // - Character descriptions are blank ("") and all skill names/descriptions are blank ("") for you to fill in.

        // =========================
        // Bully
        // =========================
        r.add(new Student("Biff", "Bully Tank", Element.Bully, 460, 68, 55, 32,
            new SingleTargetAttackSkill("", "", Element.Bully, 0, 28),
            new DefenseBuffSkill("", "", Element.Normie, 2, 18, false),
            new HealSkill("", "", Element.Normie, 3, 45, false)));

        r.add(new Student("George", "Bully Buffer", Element.Bully, 320, 42, 28, 88,
            new SingleTargetAttackSkill("", "", Element.Bully, 0, 24),
            new AttackBuffSkill("", "", Element.Normie, 1, 18, false),
            new SpeedBuffSkill("", "", Element.Normie, 2, 16, false)));

        r.add(new Student("Rex", "Bully Sniper", Element.Bully, 270, 112, 18, 34,
            new SingleTargetAttackSkill("", "", Element.Bully, 0, 22),
            new SingleTargetAttackSkill("", "", Element.Bully, 4, 140),
            new DefenseBuffSkill("", "", Element.Normie, 3, 15, false)));

        r.add(new Student("Troy", "Bully Sweeper", Element.Bully, 310, 92, 22, 62,
            new SingleTargetAttackSkill("", "", Element.Bully, 0, 24),
            new AoeAttackSkill("", "", Element.Bully, 0, 34),
            new AoeAttackSkill("", "", Element.Bully, 2, 78)));

        r.add(new Student("Brock", "Bully Healer", Element.Bully, 390, 30, 15, 55,
            new SingleTargetAttackSkill("", "", Element.Bully, 0, 18),
            new HealSkill("", "", Element.Normie, 0, 55, false),
            new DefenseBuffSkill("", "", Element.Normie, 2, 14, false)));

        // =========================
        // Nerd
        // =========================
        r.add(new Student("Eugene", "Nerd Tank", Element.Nerd, 440, 66, 52, 34,
            new SingleTargetAttackSkill("", "", Element.Nerd, 0, 26),
            new DefenseBuffSkill("", "", Element.Normie, 2, 18, false),
            new HealSkill("", "", Element.Normie, 3, 45, false)));

        r.add(new Student("Stewie", "Nerd Buffer", Element.Nerd, 330, 40, 26, 92,
            new SingleTargetAttackSkill("", "", Element.Nerd, 0, 22),
            new AttackBuffSkill("", "", Element.Normie, 1, 18, false),
            new SpeedBuffSkill("", "", Element.Normie, 2, 16, false)));

        r.add(new Student("Timmy", "Nerd Sniper", Element.Nerd, 260, 108, 18, 36,
            new SingleTargetAttackSkill("", "", Element.Nerd, 0, 20),
            new SingleTargetAttackSkill("", "", Element.Nerd, 4, 135),
            new HealSkill("", "", Element.Normie, 3, 40, false)));

        r.add(new Student("Jimmy", "Nerd Sweeper", Element.Nerd, 300, 88, 22, 64,
            new SingleTargetAttackSkill("", "", Element.Nerd, 0, 22),
            new AoeAttackSkill("", "", Element.Nerd, 0, 32),
            new AoeAttackSkill("", "", Element.Nerd, 2, 74)));

        r.add(new Student("Sarah", "Nerd Healer", Element.Nerd, 380, 28, 14, 56,
            new SingleTargetAttackSkill("", "", Element.Nerd, 0, 16),
            new HealSkill("", "", Element.Normie, 0, 55, false),
            new HealSkill("", "", Element.Normie, 3, 35, true)));

        // =========================
        // BrainRotted
        // =========================
        r.add(new Student("Tung Tung Sahur", "BrainRotted Tank", Element.BrainRotted, 450, 67, 54, 33,
            new SingleTargetAttackSkill("", "", Element.BrainRotted, 0, 26),
            new DefenseBuffSkill("", "", Element.Normie, 2, 18, false),
            new HealSkill("", "", Element.Normie, 3, 45, false)));

        r.add(new Student("Mewing master", "BrainRotted Buffer", Element.BrainRotted, 325, 40, 26, 90,
            new SingleTargetAttackSkill("", "", Element.BrainRotted, 0, 22),
            new AttackBuffSkill("", "", Element.Normie, 1, 18, false),
            new SpeedBuffSkill("", "", Element.Normie, 2, 16, false)));

        r.add(new Student("Skibidi", "BrainRotted Sniper", Element.BrainRotted, 265, 110, 18, 35,
            new SingleTargetAttackSkill("", "", Element.BrainRotted, 0, 20),
            new SingleTargetAttackSkill("", "", Element.BrainRotted, 4, 138),
            new DefenseBuffSkill("", "", Element.Normie, 3, 15, false)));

        r.add(new Student("That 67 guy", "BrainRotted Sweeper", Element.BrainRotted, 267, 76, 67, 67,
            new SingleTargetAttackSkill("", "", Element.BrainRotted, 0, 22),
            new AoeAttackSkill("", "", Element.BrainRotted, 0, 32),
            new AoeAttackSkill("", "", Element.BrainRotted, 2, 76)));

        r.add(new Student("Chopped chat", "BrainRotted Healer", Element.BrainRotted, 385, 28, 14, 56,
            new SingleTargetAttackSkill("", "", Element.BrainRotted, 0, 16),
            new HealSkill("", "", Element.Normie, 0, 55, false),
            new SpeedBuffSkill("", "", Element.Normie, 2, 14, false)));

        // =========================
        // Normie
        // =========================
        r.add(new Student("Normie Tank", "", Element.Normie, 470, 66, 58, 30,
            new SingleTargetAttackSkill("", "", Element.Normie, 0, 24),
            new DefenseBuffSkill("", "", Element.Normie, 2, 18, false),
            new HealSkill("", "", Element.Normie, 3, 45, false)));

        r.add(new Student("Normie Buffer", "", Element.Normie, 340, 38, 28, 90,
            new SingleTargetAttackSkill("", "", Element.Normie, 0, 22),
            new AttackBuffSkill("", "", Element.Normie, 1, 18, false),
            new SpeedBuffSkill("", "", Element.Normie, 2, 16, false)));

        r.add(new Student("Normie Sniper", "", Element.Normie, 275, 106, 18, 34,
            new SingleTargetAttackSkill("", "", Element.Normie, 0, 20),
            new SingleTargetAttackSkill("", "", Element.Normie, 4, 132),
            new HealSkill("", "", Element.Normie, 3, 40, false)));

        r.add(new Student("Normie Sweeper", "", Element.Normie, 315, 86, 22, 62,
            new SingleTargetAttackSkill("", "", Element.Normie, 0, 22),
            new AoeAttackSkill("", "", Element.Normie, 0, 30),
            new AoeAttackSkill("", "", Element.Normie, 2, 72)));

        r.add(new Student("Normie Healer", "", Element.Normie, 400, 26, 14, 55,
            new SingleTargetAttackSkill("", "", Element.Normie, 0, 16),
            new HealSkill("", "", Element.Normie, 0, 55, false),
            new DefenseBuffSkill("", "", Element.Normie, 2, 14, false)));

        return r;
    }
}

