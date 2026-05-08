package GUI;

import Application.Main;
import Components.Characters.GenericStudent;
import Components.Characters.Student;
import Components.Element;
import Components.Skills.BasicSkill;
import Components.Skills.Skill;
import Logic.GameManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.*;

public class BattleScreen {

    private enum BattleState {
        TICKING, PLAYER_CHOOSING_SKILL, PLAYER_CHOOSING_TARGET, AI_TURN, GAME_OVER
    }

    // ─── Core references ──────────────────────────────────────────────
    private final Main        app;
    private final GameManager gameManager;

    private List<Student> playerTeam;
    private List<Student> enemyTeam;
    private List<Student> allStudents;

    // ─── UI component maps (keyed by Student) ─────────────────────────
    private final Map<Student, VBox>      panelMap     = new LinkedHashMap<>();
    private final Map<Student, Rectangle> hpFillMap    = new HashMap<>();
    private final Map<Student, Rectangle> gaugeFillMap = new HashMap<>();
    private final Map<Student, Label>     hpTextMap    = new HashMap<>();

    // ─── Battle state ─────────────────────────────────────────────────
    private Timeline    gameLoop;
    private BattleState state    = BattleState.TICKING;
    private Student     activeStudent;

    // ─── Shared UI nodes ──────────────────────────────────────────────
    private TextArea battleLog;
    private Label    statusLabel;
    private HBox     skillBar;
    private Label    gameOverHeading;
    private Label    gameOverSub;
    private VBox     gameOverOverlay;

    private static final double BAR_W = 255.0;

    // ─────────────────────────────────────────────────────────────────
    public BattleScreen(Main app, GameManager gameManager) {
        this.app         = app;
        this.gameManager = gameManager;
    }

    /** Returns the root node of the battle scene. */
    public Parent getView() {
        playerTeam  = new ArrayList<>(gameManager.getPlayer1Team());
        enemyTeam   = new ArrayList<>(gameManager.getPlayer2Team());
        allStudents = new ArrayList<>();
        allStudents.addAll(playerTeam);
        allStudents.addAll(enemyTeam);

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #0D0D1A;");
        root.getChildren().addAll(buildBattleLayout(), buildGameOverOverlay());

        logTeams();
        initGameLoop();
        gameLoop.play();

        return root;
    }

    // ═══════════════════════════════════════════════════════════════════
    //  Layout builders
    // ═══════════════════════════════════════════════════════════════════

    private VBox buildBattleLayout() {
        // Enemy section (top)
        Label enemyTitle = sectionHeading("ENEMY TEAM");
        HBox  enemyRow   = buildTeamRow(enemyTeam);
        VBox  enemySec   = new VBox(5, enemyTitle, enemyRow);
        enemySec.setPadding(new Insets(10, 20, 8, 20));
        enemySec.setStyle("-fx-background-color: #100518;");
        enemySec.setPrefHeight(235);

        // Battle log
        battleLog = new TextArea();
        battleLog.setEditable(false);
        battleLog.setWrapText(true);
        battleLog.setPrefHeight(148);
        battleLog.setStyle(
            "-fx-control-inner-background: #080814; -fx-text-fill: #C8C8C8; " +
            "-fx-font-family: 'Monospace'; -fx-font-size: 11.5px; " +
            "-fx-border-color: #2A2A44; -fx-border-width: 1; " +
            "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;"
        );

        // Status bar
        statusLabel = new Label("Battle has begun!");
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        statusLabel.setAlignment(Pos.CENTER);
        statusLabel.setStyle(
            "-fx-text-fill: #FFD700; -fx-font-size: 13px; -fx-font-weight: bold; " +
            "-fx-padding: 5 10; -fx-background-color: #0A0A18;"
        );

        // Player section (bottom)
        Label playerTitle = sectionHeading("YOUR TEAM");
        HBox  playerRow   = buildTeamRow(playerTeam);
        VBox  playerSec   = new VBox(5, playerTitle, playerRow);
        playerSec.setPadding(new Insets(8, 20, 10, 20));
        playerSec.setStyle("-fx-background-color: #050D18;");
        playerSec.setPrefHeight(235);

        // Skill bar (hidden until a player student's turn)
        skillBar = new HBox(14);
        skillBar.setAlignment(Pos.CENTER);
        skillBar.setPadding(new Insets(10, 20, 14, 20));
        skillBar.setPrefHeight(72);
        skillBar.setStyle("-fx-background-color: #0A0A14; " +
                          "-fx-border-color: #FFD700; -fx-border-width: 2 0 0 0;");
        skillBar.setVisible(false);

        VBox layout = new VBox(
            enemySec,
            hRule(),
            battleLog,
            statusLabel,
            hRule(),
            playerSec,
            skillBar
        );
        return layout;
    }

    private HBox buildTeamRow(List<Student> team) {
        HBox row = new HBox(18);
        row.setAlignment(Pos.CENTER);
        row.setPrefHeight(205);
        for (Student s : team) {
            row.getChildren().add(buildStudentPanel(s));
        }
        return row;
    }

    private VBox buildStudentPanel(Student s) {
        // Portrait
        Circle bg    = new Circle(42);
        bg.setFill(Color.web(elemColor(s.getElement())));
        bg.setStroke(Color.web(elemColor(s.getElement())));
        bg.setStrokeWidth(2.5);
        bg.setOpacity(0.85);

        Text initials = new Text(s.getName().substring(0, 1).toUpperCase());
        initials.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-fill: white;");

        StackPane portrait = new StackPane(bg, initials);
        portrait.setPrefSize(88, 88);

        // Labels
        Label nameLabel = new Label(s.getName());
        nameLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #EEEEEE; " +
                           "-fx-font-family: 'Monospace';");

        Label typeLabel = new Label(s.getElement().name());
        typeLabel.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; " +
                           "-fx-text-fill: " + elemColor(s.getElement()) + ";");

        // HP bar
        Rectangle hpBg   = makeBarBg();
        Rectangle hpFill = makeBarFill("#C0392B");
        hpFillMap.put(s, hpFill);
        StackPane hpBar = barPane(hpBg, hpFill);

        Label hpText = new Label(s.getCurrentHp() + " / " + s.getMaxHp() + " HP");
        hpText.setStyle("-fx-font-size: 10px; -fx-text-fill: #999999;");
        hpTextMap.put(s, hpText);

        // Gauge bar
        Rectangle gaugeBg   = makeBarBg();
        Rectangle gaugeFill = makeBarFill("#E67E22");
        gaugeFillMap.put(s, gaugeFill);
        StackPane gaugeBar = barPane(gaugeBg, gaugeFill);

        Label gaugeTitle = new Label("GAUGE");
        gaugeTitle.setStyle("-fx-font-size: 9px; -fx-text-fill: #666677; -fx-font-family: 'Monospace';");

        VBox panel = new VBox(4, portrait, nameLabel, typeLabel, hpBar, hpText, gaugeTitle, gaugeBar);
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setPrefSize(335, 198);
        panel.setPadding(new Insets(10, 8, 10, 8));
        panel.setStyle(panelStyle(s.getElement()));
        panelMap.put(s, panel);

        return panel;
    }

    private VBox buildGameOverOverlay() {
        gameOverHeading = new Label("VICTORY!");
        gameOverHeading.setStyle("-fx-font-size: 62px; -fx-font-weight: bold; -fx-text-fill: #FFD700;");

        gameOverSub = new Label("");
        gameOverSub.setStyle("-fx-font-size: 17px; -fx-text-fill: #CCCCCC;");

        Button playAgain = new Button("Draft Again");
        playAgain.setStyle(
            "-fx-background-color: #FFD700; -fx-text-fill: #0A0A14; " +
            "-fx-font-size: 16px; -fx-font-weight: bold; " +
            "-fx-padding: 10 32; -fx-background-radius: 8; -fx-cursor: hand;"
        );
        playAgain.setOnAction(e -> app.showDraftScreen());

        gameOverOverlay = new VBox(18, gameOverHeading, gameOverSub, playAgain);
        gameOverOverlay.setAlignment(Pos.CENTER);
        gameOverOverlay.setStyle("-fx-background-color: rgba(0,0,0,0.87);");
        gameOverOverlay.setVisible(false);
        return gameOverOverlay;
    }

    // ═══════════════════════════════════════════════════════════════════
    //  Game loop
    // ═══════════════════════════════════════════════════════════════════

    private void initGameLoop() {
        gameLoop = new Timeline(new KeyFrame(Duration.millis(50), e -> gameTick()));
        gameLoop.setCycleCount(Animation.INDEFINITE);
    }

    private void gameTick() {
        // Advance all living students' gauge bars
        for (Student s : allStudents) {
            if (s.getCurrentHp() > 0) s.tickGaugeBar();
        }
        refreshAllPanels();

        // Check if any student's gauge is full
        Student ready = allStudents.stream()
            .filter(Student::isTurnReady)
            .findFirst()
            .orElse(null);

        if (ready != null) {
            gameLoop.stop();
            activeStudent = ready;
            handleTurn(ready);
        }
    }

    private void handleTurn(Student s) {
        refreshAllPanels();
        if (playerTeam.contains(s)) {
            state = BattleState.PLAYER_CHOOSING_SKILL;
            statusLabel.setText(s.getName() + "'s turn!  Choose a skill.");
            populateSkillBar(s);
            skillBar.setVisible(true);
        } else {
            state = BattleState.AI_TURN;
            statusLabel.setText("Enemy " + s.getName() + " is acting...");
            Timeline delay = new Timeline(new KeyFrame(Duration.millis(860), ev -> executeAI(s)));
            delay.play();
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    //  Skill selection & execution
    // ═══════════════════════════════════════════════════════════════════

    private void populateSkillBar(Student s) {
        skillBar.getChildren().clear();

        for (Skill sk : s.getSkills()) {
            if (!(sk instanceof BasicSkill)) continue;
            BasicSkill bs   = (BasicSkill) sk;
            boolean    rdy  = bs.isReady();

            Button btn = new Button(bs.getName() + (rdy ? "" : "  [" + bs.getCurrentCoolDown() + "]"));

            if (rdy) {
                btn.setStyle(skillBtnStyle(bs.getElement()));
                final BasicSkill captured = bs;
                btn.setOnAction(e -> onSkillSelected(s, captured));
            } else {
                btn.setStyle(skillBtnOffStyle());
                btn.setDisable(true);
            }

            // Tooltip shown on hover
            String tt =
                bs.getName()     + "\n" +
                "Damage:  "      + bs.getBaseDamage()                              + "\n" +
                "Type:    "      + bs.getElement().name()                          + "\n" +
                "Target:  "      + (bs.isAoe() ? "All Enemies (AoE)" : "Single Target") +
                (rdy ? "" : "\nCooldown: " + bs.getCurrentCoolDown() + " turn(s)");

            Tooltip tooltip = new Tooltip(tt);
            tooltip.setStyle("-fx-font-size: 12px; -fx-font-family: 'Monospace';");
            tooltip.setShowDelay(Duration.millis(150));
            btn.setTooltip(tooltip);

            skillBar.getChildren().add(btn);
        }
    }

    private void onSkillSelected(Student attacker, BasicSkill skill) {
        skillBar.setVisible(false);

        if (skill.isAoe()) {
            List<Student> targets = new ArrayList<>();
            for (Student e : enemyTeam) if (e.getCurrentHp() > 0) targets.add(e);
            executeSkill(attacker, skill, targets);
        } else {
            state = BattleState.PLAYER_CHOOSING_TARGET;
            statusLabel.setText("Click an enemy to target!");

            for (Student enemy : enemyTeam) {
                if (enemy.getCurrentHp() <= 0) continue;
                VBox panel = panelMap.get(enemy);
                final Student t = enemy;
                panel.setOnMouseClicked(ev -> {
                    clearTargetMode();
                    executeSkill(attacker, skill, Collections.singletonList(t));
                });
            }
            refreshAllPanels();
        }
    }

    private void clearTargetMode() {
        for (Student enemy : enemyTeam) panelMap.get(enemy).setOnMouseClicked(null);
    }

    private void executeAI(Student attacker) {
        List<Skill> readySkills = new ArrayList<>();
        for (Skill sk : attacker.getSkills()) if (sk.isReady()) readySkills.add(sk);

        List<Student> aliveTargets = new ArrayList<>();
        for (Student t : playerTeam) if (t.getCurrentHp() > 0) aliveTargets.add(t);

        if (readySkills.isEmpty() || aliveTargets.isEmpty()) {
            attacker.resetAttackBar();
            activeStudent = null;
            state = BattleState.TICKING;
            gameLoop.play();
            return;
        }

        Skill chosen = readySkills.get((int) (Math.random() * readySkills.size()));
        if (!(chosen instanceof BasicSkill)) {
            attacker.resetAttackBar();
            state = BattleState.TICKING;
            gameLoop.play();
            return;
        }
        BasicSkill bs = (BasicSkill) chosen;

        List<Student> targets;
        if (bs.isAoe()) {
            targets = aliveTargets;
        } else {
            targets = Collections.singletonList(
                aliveTargets.get((int) (Math.random() * aliveTargets.size())));
        }
        executeSkill(attacker, bs, targets);
    }

    private void executeSkill(Student attacker, BasicSkill skill, List<Student> targets) {
        String aoeTag = skill.isAoe() ? " [AoE]" : "";
        log(">> " + attacker.getName() + " uses [" + skill.getName() + "]" + aoeTag);

        for (Student target : targets) {
            if (target.getCurrentHp() <= 0) continue;

            double bonus   = skill.calculateElementBonusAgainst(target.getElement());
            int    rawDmg  = (int) ((attacker.getAttack() + skill.getBaseDamage()) * bonus);
            int    dealt   = target.takeDamage(rawDmg);

            // Type-advantage messages
            if (bonus >= 2.0) {
                log("   SUPER EFFECTIVE!  " + attacker.getElement() + " > " + target.getElement()
                    + "  (x" + bonus + ")");
            } else if (bonus == 0.0) {
                log("   " + target.getName() + " is IMMUNE!  ("
                    + target.getElement() + " negates " + attacker.getElement() + ")");
            } else if (bonus < 1.0) {
                log("   Not very effective  (" + attacker.getElement() + " vs " + target.getElement()
                    + "  x" + bonus + ")");
            }

            if (bonus > 0) {
                log("   " + target.getName() + " took " + dealt + " dmg"
                    + "  [" + target.getCurrentHp() + "/" + target.getMaxHp() + " HP]");
                if (target.getCurrentHp() == 0) {
                    log("   " + target.getName() + " has been DEFEATED!");
                }
            }
        }

        // Apply cooldown and reset gauge
        skill.use();
        for (Skill sk : attacker.getSkills()) {
            if (sk instanceof BasicSkill && sk != skill) {
                ((BasicSkill) sk).tickCoolDown();
            }
        }
        attacker.resetAttackBar();

        activeStudent = null;
        skillBar.setVisible(false);
        clearTargetMode();
        state = BattleState.TICKING;
        refreshAllPanels();

        if (gameManager.isGameOver()) {
            showGameOver();
        } else {
            gameLoop.play();
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    //  UI refresh
    // ═══════════════════════════════════════════════════════════════════

    private void refreshAllPanels() {
        for (Student s : allStudents) {
            boolean dead = s.getCurrentHp() == 0;

            // HP bar
            double hpRatio = s.getMaxHp() > 0 ? (double) s.getCurrentHp() / s.getMaxHp() : 0;
            hpFillMap.get(s).setWidth(Math.max(0, BAR_W * hpRatio));
            hpTextMap.get(s).setText(s.getCurrentHp() + " / " + s.getMaxHp() + " HP");

            // Gauge bar
            // GenericStudent exposes getGaugeBar(); other subclasses fall back to binary display.
            double gaugeRatio;
            if (s instanceof GenericStudent) {
                gaugeRatio = Math.min(1.0, ((GenericStudent) s).getGaugeBar() / 100.0);
            } else {
                gaugeRatio = s.isTurnReady() ? 1.0 : 0.0;
            }
            gaugeFillMap.get(s).setWidth(Math.max(0, BAR_W * gaugeRatio));

            // Panel border / highlight
            VBox panel = panelMap.get(s);
            if (dead) {
                panel.setStyle(panelDeadStyle());
                panel.setOpacity(0.42);
            } else if (s == activeStudent) {
                panel.setStyle(panelActiveStyle());
                panel.setOpacity(1.0);
            } else if (state == BattleState.PLAYER_CHOOSING_TARGET && enemyTeam.contains(s)) {
                panel.setStyle(panelTargetStyle());
                panel.setOpacity(1.0);
            } else {
                panel.setStyle(panelStyle(s.getElement()));
                panel.setOpacity(1.0);
            }
        }
    }

    private void showGameOver() {
        state = BattleState.GAME_OVER;
        gameLoop.stop();

        boolean playerWon = enemyTeam.stream().allMatch(s -> s.getCurrentHp() == 0);

        gameOverHeading.setText(playerWon ? "VICTORY!" : "DEFEAT...");
        gameOverHeading.setStyle("-fx-font-size: 62px; -fx-font-weight: bold; -fx-text-fill: "
            + (playerWon ? "#FFD700" : "#E74C3C") + ";");
        gameOverSub.setText(playerWon ? "Your team conquered the enemy!" : "Your team has fallen...");

        log(playerWon ? "=== PLAYER WINS ===" : "=== ENEMY WINS ===");
        gameOverOverlay.setVisible(true);
    }

    private void log(String msg) {
        battleLog.appendText(msg + "\n");
    }

    private void logTeams() {
        log("=== BATTLE START ===");
        StringJoiner pj = new StringJoiner(", ");
        for (Student s : playerTeam) pj.add(s.getName());
        log("Your team:   " + pj);

        StringJoiner ej = new StringJoiner(", ");
        for (Student s : enemyTeam) ej.add(s.getName());
        log("Enemy team:  " + ej);
        log("---");
    }

    // ═══════════════════════════════════════════════════════════════════
    //  Style helpers
    // ═══════════════════════════════════════════════════════════════════

    private String panelStyle(Element e) {
        return "-fx-background-color: #10102A; " +
               "-fx-border-color: " + elemColor(e) + "66; " +
               "-fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;";
    }

    private String panelActiveStyle() {
        return "-fx-background-color: #1A1800; " +
               "-fx-border-color: #FFD700; -fx-border-width: 3; " +
               "-fx-border-radius: 10; -fx-background-radius: 10; " +
               "-fx-effect: dropshadow(gaussian, #FFD700AA, 14, 0.45, 0, 0);";
    }

    private String panelTargetStyle() {
        return "-fx-background-color: #1A0808; " +
               "-fx-border-color: #FF3333; -fx-border-width: 3; " +
               "-fx-border-radius: 10; -fx-background-radius: 10; " +
               "-fx-cursor: hand; " +
               "-fx-effect: dropshadow(gaussian, #FF3333AA, 12, 0.4, 0, 0);";
    }

    private String panelDeadStyle() {
        return "-fx-background-color: #080808; " +
               "-fx-border-color: #2A2A2A; -fx-border-width: 1; " +
               "-fx-border-radius: 10; -fx-background-radius: 10;";
    }

    private String skillBtnStyle(Element e) {
        return "-fx-background-color: " + elemColor(e) + "; -fx-text-fill: white; " +
               "-fx-font-size: 13px; -fx-font-weight: bold; " +
               "-fx-padding: 9 22; -fx-background-radius: 7; -fx-cursor: hand;";
    }

    private String skillBtnOffStyle() {
        return "-fx-background-color: #2A2A2A; -fx-text-fill: #666666; " +
               "-fx-font-size: 12px; -fx-padding: 9 22; -fx-background-radius: 7;";
    }

    private String elemColor(Element e) {
        return switch (e) {
            case Bully       -> "#E74C3C";
            case Nerd        -> "#3498DB";
            case BrainRotted -> "#9B59B6";
            default          -> "#95A5A6";
        };
    }

    // ═══════════════════════════════════════════════════════════════════
    //  Small widget helpers
    // ═══════════════════════════════════════════════════════════════════

    private Label sectionHeading(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #666677; " +
                   "-fx-font-family: 'Monospace'; -fx-letter-spacing: 1.5;");
        return l;
    }

    private Rectangle makeBarBg() {
        Rectangle r = new Rectangle(BAR_W, 13);
        r.setFill(Color.web("#1E1E30"));
        r.setArcWidth(6);
        r.setArcHeight(6);
        return r;
    }

    private Rectangle makeBarFill(String hex) {
        Rectangle r = new Rectangle(0, 13);
        r.setFill(Color.web(hex));
        r.setArcWidth(6);
        r.setArcHeight(6);
        return r;
    }

    private StackPane barPane(Rectangle bg, Rectangle fill) {
        StackPane sp = new StackPane(bg, fill);
        sp.setAlignment(Pos.CENTER_LEFT);
        sp.setMaxWidth(BAR_W);
        return sp;
    }

    private Region hRule() {
        Region r = new Region();
        r.setPrefHeight(2);
        r.setStyle("-fx-background-color: #1E1E30;");
        return r;
    }
}