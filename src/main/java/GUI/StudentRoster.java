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
        r.add(new Student("Biff", "Muscle head\nBully Tank", Element.Bully, 460, 68, 55, 32,
            new SingleTargetAttackSkill("Jab", "I choose you, Biff!!", Element.Bully, 0, 28),
            new DefenseBuffSkill("Bulk Up", "Muscleeeee\nBuff 1 ally's defense", Element.Normie, 2, 18, false),
            new HealSkill("Electrolyte Splash", "Heal UGA UGA\nHeal all ally", Element.Normie, 3, 30, true)));

        r.add(new Student("Troy", "Allegedly good at basketball\nBully Buffer", Element.Bully, 320, 42, 28, 88,
            new SingleTargetAttackSkill("Jab", "I choose you, Trent!!", Element.Bully, 0, 24),
            new AttackBuffSkill("Pep Talk", "Get out there and wreck themmmm!!\nBuff all ally's attack", Element.Normie, 1, 18, false),
            new SpeedBuffSkill("Ahh, Police", "Speed up mann\nBuff all ally's speed", Element.Normie, 3, 15, true)));

        r.add(new Student("Rex", "Baseball Champ\nBully Sniper", Element.Bully, 270, 112, 18, 34,
            new SingleTargetAttackSkill("Jab", "I choose you, Rex!!", Element.Bully, 0, 22),
            new SingleTargetAttackSkill("Punch harder", "What do you expect?", Element.Normie, 2, 60),
            new SingleTargetAttackSkill("Pitch", "Aim at the head", Element.Bully, 4, 120)));

        r.add(new Student("Trent", "That dumb bully stereotype\nBully Sweeper", Element.Bully, 310, 92, 22, 62,
            new SingleTargetAttackSkill("Jab", "I choose you, Troy!!", Element.Bully, 0, 24),
            new SingleTargetAttackSkill("Locker shove", "Just the thing you see in movies", Element.BrainRotted, 0, 35),
            new AoeAttackSkill("Sweep that sh-t up!", "Doesn't the name tell anything??", Element.Bully, 2, 75)));

        r.add(new Student("Brock", "That gym rat\nBully Healer", Element.Bully, 390, 30, 15, 55,
            new SingleTargetAttackSkill("Jab", "I choose you, Brock!!", Element.Bully, 0, 18),
            new HealSkill("Protein Chug", "Chug Chug Chug\nHeal 1 ally", Element.Normie, 0, 60, false),
            new DefenseBuffSkill("Gym spotter mode", "1 MORE SET!!!\nBuff 1 ally's defense", Element.Normie, 2, 14, false)));

        // =========================
        // Nerd
        // =========================
        r.add(new Student("Eugene", "That fat nerd\nNerd Tank", Element.Nerd, 440, 66, 52, 34,
            new SingleTargetAttackSkill("Umm, Actually", "Umm, Actually", Element.Nerd, 0, 26),
            new DefenseBuffSkill("Book shield", "Hide behind a book?\nBuff 1 ally's defense", Element.Normie, 2, 18, false),
            new HealSkill("Eat up", "Wow snacks\nHeal 1 ally", Element.Normie, 3, 45, false)));

        r.add(new Student("Stewie", "Otaku\nNerd Buffer", Element.Nerd, 330, 40, 26, 92,
            new SingleTargetAttackSkill("Umm, Actually", "Umm, Actually", Element.Nerd, 0, 22),
            new AttackBuffSkill("Waifu Praise", "Asuka best girl\nBuff all ally's attack", Element.Normie, 1, 18, true),
            new SpeedBuffSkill("Deodorant maxxing", "Makes everyone wants to run\nBuff 1 ally's speed", Element.Normie, 2, 16, true)));

        r.add(new Student("Timmy", "Jimmy's twin\nNerd Sniper", Element.Nerd, 260, 108, 18, 36,
            new SingleTargetAttackSkill("Umm, Actually", "Umm, Actually", Element.Nerd, 0, 20),
            new SingleTargetAttackSkill("Book throw", "Read the name", Element.Nerd, 4, 135),
            new SpeedBuffSkill("Run", "Run to Jimmy\nBuff 1 ally's speed", Element.Normie, 3, 40, false)));

        r.add(new Student("Jimmy", "Timmy's twin\nNerd Sweeper", Element.Nerd, 300, 88, 22, 64,
            new SingleTargetAttackSkill("Umm, Actually", "Umm, Actually", Element.Nerd, 0, 22),
            new AoeAttackSkill("Cry", "Throw a tantrum", Element.BrainRotted, 0, 32),
            new AoeAttackSkill("Ruler sword", "It's not a sword", Element.Nerd, 2, 74)));

        r.add(new Student("Sarah", "The kind girl\nNerd Healer", Element.Nerd, 380, 28, 14, 56,
            new SingleTargetAttackSkill("Umm, Actually", "Umm, Actually", Element.Nerd, 0, 16),
            new HealSkill("Head pat", "Heal 1 ally", Element.Normie, 0, 55, false),
            new HealSkill("Pre-exam tutor", "Heal all ally", Element.Normie, 3, 35, true)));

        // =========================
        // BrainRotted
        // =========================
        r.add(new Student("Tung Tung Sahur", "BrainRotted Tank", Element.BrainRotted, 450, 67, 54, 33,
            new SingleTargetAttackSkill("Rizz", "Rizz", Element.BrainRotted, 0, 26),
            new DefenseBuffSkill("Brick up", "Buff 1 ally's defense", Element.Normie, 2, 18, false),
            new HealSkill("Bonk", "Heal 1 ally", Element.Normie, 3, 45, false)));

        r.add(new Student("Mewing master", "BrainRotted Buffer", Element.BrainRotted, 325, 40, 26, 90,
            new SingleTargetAttackSkill("Rizz", "Rizz", Element.BrainRotted, 0, 22),
            new AttackBuffSkill("Mew", "Makes people want to punch him\nBuff 1 ally's attack", Element.Normie, 1, 18, false),
            new SpeedBuffSkill("Jawline show", "Everyone wants to run away\nBuff 1 ally's speed", Element.Normie, 2, 16, true)));

        r.add(new Student("Skibidi", "BrainRotted Sniper", Element.BrainRotted, 265, 110, 18, 35,
            new SingleTargetAttackSkill("Rizz", "Rizz", Element.BrainRotted, 0, 20),
            new SingleTargetAttackSkill("DOP DOP", "", Element.BrainRotted, 4, 138),
            new DefenseBuffSkill("YES YES", "Buff 1 ally's defense", Element.Normie, 3, 15, false)));

        r.add(new Student("That 67 guy", "BrainRotted Sweeper", Element.BrainRotted, 267, 76, 67, 67,
            new SingleTargetAttackSkill("Rizz", "Rizz", Element.BrainRotted, 0, 22),
            new AoeAttackSkill("76", "", Element.BrainRotted, 1, 67),
            new AoeAttackSkill("67", "", Element.BrainRotted, 2, 76)));

        r.add(new Student("Chopped chat", "BrainRotted Healer", Element.BrainRotted, 385, 28, 14, 56,
            new SingleTargetAttackSkill("Rizz", "Rizz", Element.BrainRotted, 0, 16),
            new HealSkill("Cap", "Heal 1 ally", Element.Normie, 0, 55, false),
            new SpeedBuffSkill("No Cap", "Buff 1 ally's speed", Element.Normie, 2, 14, false)));

        // =========================
        // Normie
        // =========================
        r.add(new Student("Steve", "Normie Tank", Element.Normie, 470, 66, 58, 30,
            new SingleTargetAttackSkill("Things normie do", "Things normie do", Element.Normie, 0, 24),
            new DefenseBuffSkill("DefenseBuff", "Buff 1 ally's defense", Element.Normie, 2, 18, false),
            new HealSkill("Heal", "Heal 1 ally", Element.Normie, 3, 45, false)));

        r.add(new Student("Amy", "Normie Buffer", Element.Normie, 340, 38, 28, 90,
            new SingleTargetAttackSkill("Things normie do", "Things normie do", Element.Normie, 0, 22),
            new AttackBuffSkill("AttackBuff", "Buff all ally's attack", Element.Normie, 3, 18, true),
            new SpeedBuffSkill("SpeedBuff", "Buff 1 ally's speed", Element.Normie, 2, 16, false)));

        r.add(new Student("Goerge", "Normie Sniper", Element.Normie, 275, 106, 18, 34,
            new SingleTargetAttackSkill("Things normie do", "Things normie do", Element.Normie, 0, 20),
            new SingleTargetAttackSkill("Punch?", "", Element.Normie, 4, 132),
            new HealSkill("Heal", "Heal 1 ally", Element.Normie, 3, 40, false)));

        r.add(new Student("James", "Normie Sweeper", Element.Normie, 315, 86, 22, 62,
            new SingleTargetAttackSkill("Things normie do", "Things normie do", Element.Normie, 0, 22),
            new AoeAttackSkill("Kick", "", Element.Normie, 0, 30),
            new AoeAttackSkill("Kick hard", "", Element.Normie, 2, 72)));

        r.add(new Student("Alice", "Normie Healer", Element.Normie, 400, 26, 14, 55,
            new SingleTargetAttackSkill("Things normie do", "Things normie do", Element.Normie, 0, 16),
            new HealSkill("Heal", "Heal 1 ally", Element.Normie, 0, 55, false),
            new DefenseBuffSkill("DefenseBuff", "Buff 1 ally's defense", Element.Normie, 2, 14, false)));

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

