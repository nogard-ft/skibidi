package GUI;

import Components.Student;
import Components.Element;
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

        r.add(new Student("Speed Coach", "Speed buff tester", Element.Normie, 260, 50, 18, 65,
            new SpeedBuffSkill("Warm Up", "Buff one ally speed", Element.Normie, 0, 20, false),
            new SpeedBuffSkill("Team Sprint", "Buff all allies speed", Element.Normie, 3, 12, true),
            new SingleTargetAttackSkill("Whistle Bonk", "Light hit", Element.Normie, 0, 18)));

        return r;

        /* Original roster commented out (kept for reference)

        // ── BULLY (6) ──────────────────────────────────────────────────
        r.add(new GenericStudent("Chad", "The archetypal alpha bully", Element.Bully, 300, 80, 30, 60,
            new BasicSkill("Intimidate",    "Strikes fear into one enemy",   Element.Bully, 0, 40, false),
            new BasicSkill("Body Slam",     "Crashes into all enemies",      Element.Bully, 2, 80, true)));

        r.add(new GenericStudent("Kyle", "Locker-room menace", Element.Bully, 280, 70, 25, 70,
            new BasicSkill("Wedgie",        "Classic humiliation move",      Element.Bully, 0, 35, false),
            new BasicSkill("Lunch Theft",   "Steals enemy's lunch money",    Element.Bully, 3, 75, false)));

        r.add(new GenericStudent("Brutus", "Built like a fridge", Element.Bully, 350, 90, 40, 40,
            new BasicSkill("Knuckle Sand.", "Heavy punch to one target",     Element.Bully, 1, 60, false),
            new BasicSkill("Dominate",      "Overwhelming force on one foe", Element.Bully, 2, 100, false)));

        r.add(new GenericStudent("Rex", "Crowd favourite bully", Element.Bully, 260, 75, 20, 80,
            new BasicSkill("Shove",         "Pushes everyone around",        Element.Bully, 0, 30, true),
            new BasicSkill("Trash Talk",    "Destroys morale of all foes",   Element.Bully, 2, 70, true)));

        r.add(new GenericStudent("Vince", "School enforcer", Element.Bully, 320, 85, 35, 50,
            new BasicSkill("Locker Slam",   "Slams target into a locker",    Element.Bully, 1, 55, false),
            new BasicSkill("Power Punch",   "Full-force devastating blow",   Element.Bully, 2, 95, false)));

        r.add(new GenericStudent("Axel", "Quickest fists in school", Element.Bully, 290, 72, 28, 65,
            new BasicSkill("Sucker Punch",  "Surprise hit, strikes first",   Element.Bully, 0, 50, false),
            new BasicSkill("Headlock",      "Locks down a single target",    Element.Bully, 1, 45, false)));

        // ── NERD (7) ───────────────────────────────────────────────────
        r.add(new GenericStudent("Albert", "Genius with a grudge", Element.Nerd, 250, 65, 20, 75,
            new BasicSkill("Lecture",       "Bores all enemies to death",    Element.Nerd, 0, 35, true),
            new BasicSkill("Logic Bomb",    "Irrefutable argument, one foe", Element.Nerd, 2, 85, false)));

        r.add(new GenericStudent("Percy", "Debate-team captain", Element.Nerd, 240, 60, 15, 85,
            new BasicSkill("Debate",        "Verbal assault on one enemy",   Element.Nerd, 0, 30, false),
            new BasicSkill("Expose Fallacy","Destroys all enemy arguments",  Element.Nerd, 2, 70, true)));

        r.add(new GenericStudent("Eliza", "Top of every class", Element.Nerd, 270, 70, 25, 70,
            new BasicSkill("Study Notes",   "Paper-cut barrage, one target", Element.Nerd, 0, 40, false),
            new BasicSkill("Brain Blast",   "Mental overload, one target",   Element.Nerd, 3, 90, false)));

        r.add(new GenericStudent("Newton", "Apple-drop veteran", Element.Nerd, 280, 75, 30, 60,
            new BasicSkill("Theorem Proof", "Unbeatable logic on one foe",   Element.Nerd, 0, 45, false),
            new BasicSkill("Gravity Well",  "Pulls all enemies down hard",   Element.Nerd, 2, 80, true)));

        r.add(new GenericStudent("Darwin", "Survival of the nerdiest", Element.Nerd, 260, 68, 22, 72,
            new BasicSkill("Evolve Theory", "Adapts and strikes one foe",    Element.Nerd, 0, 50, false),
            new BasicSkill("Natural Sel.",  "Eliminates the weakest link",   Element.Nerd, 3, 95, false)));

        r.add(new GenericStudent("Ada", "Codes her way to victory", Element.Nerd, 245, 62, 18, 88,
            new BasicSkill("Code Bug",      "Corrupts one enemy's mind",     Element.Nerd, 0, 38, false),
            new BasicSkill("Algorithm",     "Calculated AoE strike",         Element.Nerd, 2, 78, true)));

        r.add(new GenericStudent("Turing", "Passes every test", Element.Nerd, 255, 67, 20, 78,
            new BasicSkill("Turing Test",   "Confuses a single target",      Element.Nerd, 0, 42, false),
            new BasicSkill("Encrypt",       "Unreadable strike on one foe",  Element.Nerd, 2, 82, false)));

        // ── BRAINROTTED (7) ────────────────────────────────────────────
        r.add(new GenericStudent("Sigma", "No-cap grindset only", Element.BrainRotted, 310, 78, 32, 55,
            new BasicSkill("Rizz Wave",     "AoE rizz attack on all foes",   Element.BrainRotted, 0, 40, true),
            new BasicSkill("No Cap Strike", "Absolutely factual single hit", Element.BrainRotted, 2, 85, false)));

        r.add(new GenericStudent("Skibidi", "Ohio final boss", Element.BrainRotted, 300, 75, 30, 58,
            new BasicSkill("Ohio Rizz",     "W Ohio single target attack",   Element.BrainRotted, 0, 38, false),
            new BasicSkill("Slay Attack",   "Slay moment hits all foes",     Element.BrainRotted, 2, 80, true)));

        r.add(new GenericStudent("Mewing", "Jawline maximalist", Element.BrainRotted, 290, 72, 28, 62,
            new BasicSkill("Looksmax",      "Confident strike on one foe",   Element.BrainRotted, 0, 42, false),
            new BasicSkill("Grindset",      "Hustle damage on one target",   Element.BrainRotted, 2, 78, false)));

        r.add(new GenericStudent("Based", "Totally unfiltered", Element.BrainRotted, 320, 80, 35, 50,
            new BasicSkill("Bing Chilling", "Ice cold strike on one foe",    Element.BrainRotted, 0, 45, false),
            new BasicSkill("W Rizz",        "Maximum W AoE hits everyone",   Element.BrainRotted, 2, 88, true)));

        r.add(new GenericStudent("Gyat", "Built different fr fr", Element.BrainRotted, 280, 70, 25, 68,
            new BasicSkill("Ratio",         "Gets everyone, AoE damage",     Element.BrainRotted, 0, 36, true),
            new BasicSkill("Delulu Strike", "Manifestation hit on one foe",  Element.BrainRotted, 2, 76, false)));

        r.add(new GenericStudent("Rizzy", "Slay era protagonist", Element.BrainRotted, 295, 76, 30, 60,
            new BasicSkill("Slay Era",      "Iconic single target moment",   Element.BrainRotted, 0, 44, false),
            new BasicSkill("Touch Grass?",  "Refuses reality, hits everyone",Element.BrainRotted, 3, 90, true)));

        r.add(new GenericStudent("Fanum", "Tax the whole team", Element.BrainRotted, 305, 79, 33, 55,
            new BasicSkill("Tax Steal",     "Takes what's yours, one foe",   Element.BrainRotted, 0, 40, false),
            new BasicSkill("Brainworm",     "Corrupts all minds, AoE hit",   Element.BrainRotted, 2, 82, true)));

        return r;
        */
    }
}
