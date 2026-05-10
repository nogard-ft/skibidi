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

        // =========================================================
        // TEST ROSTER (covers all skill types)
        // =========================================================

        // Bully damage testers
        r.add(new Student("Bully Striker", "Single-target attacker", Element.Bully, 320, 85, 30, 60,
                new SingleTargetAttackSkill("Sucker Punch", "Single target hit", Element.Bully, 0, 45),
                new SingleTargetAttackSkill("Power Punch", "Heavy single target hit", Element.Bully, 2, 95),
                new DefenseBuffSkill("Brace Up", "Buff team defense", Element.Normie, 3, 10, true)));

        r.add(new Student("Bully Sweeper", "AoE attacker", Element.Bully, 300, 78, 25, 55,
                new AoeAttackSkill("Shove Wave", "Hits all enemies", Element.Bully, 0, 35),
                new AoeAttackSkill("Crowd Slam", "Big AoE hit", Element.Bully, 2, 75),
                new AttackBuffSkill("Hype Up", "Buff ally attack", Element.Normie, 3, 12, false)));

        // Nerd support + mixed
        r.add(new Student("Nerd Medic", "Heals + single attack", Element.Nerd, 260, 55, 20, 80,
                new HealSkill("First Aid", "Heals one ally", Element.Normie, 0, 55, false),
                new HealSkill("Group Study", "Heals all allies", Element.Normie, 3, 35, true),
                new SingleTargetAttackSkill("Fact Check", "Light single target hit", Element.Nerd, 0, 30)));

        r.add(new Student("Nerd Buffer", "AoE buff tester", Element.Nerd, 270, 60, 22, 72,
                new AttackBuffSkill("Motivational Speech", "Buff all allies' attack", Element.Normie, 2, 15, true),
                new DefenseBuffSkill("Safety Protocol", "Buff all allies' defense", Element.Normie, 2, 15, true),
                new AoeAttackSkill("Lecture", "AoE chip damage", Element.Nerd, 0, 28)));

        // BrainRotted mixed tools
        r.add(new Student("Rot Assassin", "Fast single-target attacker", Element.BrainRotted, 280, 72, 18, 92,
                new SingleTargetAttackSkill("Ratio", "Quick single hit", Element.BrainRotted, 0, 34),
                new SingleTargetAttackSkill("No Cap Strike", "Hard single hit", Element.BrainRotted, 2, 82),
                new DefenseBuffSkill("Delulu Shield", "Buff one ally defense", Element.Normie, 3, 18, false)));

        r.add(new Student("Rot Blaster", "AoE + support mix", Element.BrainRotted, 310, 76, 26, 58,
                new AoeAttackSkill("Brainworm", "AoE attack", Element.BrainRotted, 0, 38),
                new AttackBuffSkill("Grindset", "Buff all allies attack", Element.Normie, 3, 10, true),
                new HealSkill("Touch Grass", "Heals one ally", Element.Normie, 2, 45, false)));

        // Extra bodies so draft feels normal
        r.add(new Student("Normie Guard", "DEF buff + heal", Element.Normie, 360, 60, 38, 45,
                new DefenseBuffSkill("Cover", "Buff one ally defense", Element.Normie, 0, 25, false),
                new SingleTargetAttackSkill("Bonk", "Simple hit", Element.Normie, 0, 25),
                new HealSkill("Snack Break", "Small heal", Element.Normie, 2, 35, false)));

        r.add(new Student("Normie Captain", "AoE buffs + AoE attack", Element.Normie, 330, 68, 28, 55,
                new AttackBuffSkill("Rally", "Buff all allies attack", Element.Normie, 0, 12, true),
                new DefenseBuffSkill("Hold The Line", "Buff all allies defense", Element.Normie, 2, 12, true),
                new AoeAttackSkill("Teamwork", "AoE chip hit", Element.Normie, 2, 40)));

        r.add(new Student("Nerd Cannon", "Big AoE tester", Element.Nerd, 240, 70, 12, 78,
                new AoeAttackSkill("Gravity Well", "AoE hit", Element.Nerd, 0, 40),
                new AoeAttackSkill("Logic Bomb", "Bigger AoE hit", Element.Nerd, 3, 90),
                new HealSkill("Peer Review", "Heals one ally", Element.Normie, 2, 40, false)));

        r.add(new Student("Bully Tank", "AoE DEF buff + single attack", Element.Bully, 380, 65, 45, 35,
                new DefenseBuffSkill("Intimidating Stance", "Buff team defense", Element.Normie, 0, 15, true),
                new SingleTargetAttackSkill("Headlock", "Single target hit", Element.Bully, 0, 32),
                new AttackBuffSkill("Trash Talk", "Buff one ally attack", Element.Normie, 2, 18, false)));

        r.add(new Student("Rot Support", "Single buff + heal mix", Element.BrainRotted, 295, 62, 22, 62,
                new HealSkill("Vibe Check", "Heals one ally", Element.Normie, 0, 50, false),
                new AttackBuffSkill("Glow Up", "Buff one ally attack", Element.Normie, 2, 20, false),
                new DefenseBuffSkill("Aura Shield", "Buff one ally defense", Element.Normie, 2, 20, false)));

        r.add(new Student("Normie Cleric", "AoE heal tester", Element.Normie, 275, 52, 20, 70,
                new HealSkill("Bandage", "Heals one ally", Element.Normie, 0, 60, false),
                new HealSkill("Cafeteria Feast", "Heals all allies", Element.Normie, 3, 40, true),
                new SingleTargetAttackSkill("Slap", "Light single hit", Element.Normie, 0, 20)));

        r.add(new Student("Normie Coach", "Speed buff tester", Element.Normie, 260, 50, 18, 65,
                new SpeedBuffSkill("Warm Up", "Buff one ally speed", Element.Normie, 0, 20, false),
                new SpeedBuffSkill("Team Sprint", "Buff all allies speed", Element.Normie, 3, 12, true),
                new SingleTargetAttackSkill("Whistle Bonk", "Light hit", Element.Normie, 0, 18)));

        r.add(new Student("Bully Berserker", "High ATK, low DEF brawler", Element.Bully, 290, 95, 10, 70,
                new SingleTargetAttackSkill("Haymaker", "Massive single hit", Element.Bully, 0, 110),
                new AoeAttackSkill("Rampage", "Hits all enemies hard", Element.Bully, 3, 80),
                new AttackBuffSkill("Bloodlust", "Boost one ally attack", Element.Normie, 2, 22, false)));

        r.add(new Student("Nerd Sniper", "Long-range single striker", Element.Nerd, 250, 80, 14, 85,
                new SingleTargetAttackSkill("Targeted Analysis", "Precise single hit", Element.Nerd, 0, 70),
                new SingleTargetAttackSkill("Critical Theory", "High-damage single hit", Element.Nerd, 2, 105),
                new SpeedBuffSkill("Focus Mode", "Boost one ally speed", Element.Normie, 3, 18, false)));

        r.add(new Student("Rot Jester", "Chaotic AoE spammer", Element.BrainRotted, 270, 68, 16, 88,
                new AoeAttackSkill("Meme Bomb", "Hits all enemies", Element.BrainRotted, 0, 42),
                new AoeAttackSkill("Sigma Wave", "Big AoE burst", Element.BrainRotted, 2, 78),
                new SpeedBuffSkill("Riz Rush", "Boost all allies speed", Element.Normie, 3, 10, true)));

        r.add(new Student("Normie Sentinel", "Pure tank with taunt aura", Element.Normie, 420, 45, 50, 38,
                new DefenseBuffSkill("Iron Wall", "Buff all allies defense", Element.Normie, 0, 20, true),
                new SingleTargetAttackSkill("Shield Bash", "Slow but solid hit", Element.Normie, 0, 30),
                new HealSkill("Patch Up", "Small self heal", Element.Normie, 2, 40, false)));

        r.add(new Student("Bully Provocateur", "Debuff + attack hybrid", Element.Bully, 305, 74, 22, 62,
                new AttackBuffSkill("Taunt Flex", "Boost self attack", Element.Normie, 0, 25, false),
                new AoeAttackSkill("Wedgie Spin", "Hits all enemies", Element.Bully, 2, 50),
                new DefenseBuffSkill("Gang Up", "Buff all allies defense", Element.Normie, 3, 14, true)));

        r.add(new Student("Nerd Archivist", "Full support specialist", Element.Nerd, 255, 48, 24, 68,
                new HealSkill("Encyclopedia Heal", "Heals all allies", Element.Normie, 0, 30, true),
                new AttackBuffSkill("Research Boost", "Buff all allies attack", Element.Normie, 2, 14, true),
                new SpeedBuffSkill("Efficiency Protocol", "Buff all allies speed", Element.Normie, 3, 10, true)));

        r.add(new Student("Rot Phantom", "Speedy assassin with sustain", Element.BrainRotted, 285, 78, 15, 98,
                new SingleTargetAttackSkill("Ghost Hit", "Quick precise strike", Element.BrainRotted, 0, 60),
                new HealSkill("Cope Heal", "Heals one ally", Element.Normie, 2, 48, false),
                new SingleTargetAttackSkill("Delete Post", "Heavy finisher hit", Element.BrainRotted, 3, 100)));

        return r;
    }
}

