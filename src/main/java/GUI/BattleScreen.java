package GUI;

import Application.Main;
import Components.Student;
import Components.Element;
import Components.Skills.Skill;
import Components.Skills.TargetMode;
import Components.Skills.TargetSide;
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
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.*;

/**
 * JavaFX scene that runs the turn-based battle between two drafted teams.
 *
 * <h2>Battle flow</h2>
 * <ol>
 *   <li>A {@link javafx.animation.Timeline} ticks every 50 ms, advancing every living
 *       student's gauge bar by {@code speed × 0.03}.</li>
 *   <li>When a student's gauge reaches 100 the loop stops and that student's owner
 *       is prompted to choose a skill.</li>
 *   <li>Depending on the skill's {@link Components.Skills.TargetMode}, the player either
 *       clicks a specific target or the skill fires automatically (AoE / Self).</li>
 *   <li>After execution the caster's gauge resets to 0, that student's other skills
 *       tick their cool-downs, and the loop resumes.</li>
 *   <li>The battle ends when one team is fully defeated or {@link GameManager#isStalemate()}
 *       returns {@code true} after {@value Logic.GameManager#MAX_TURNS} skill uses.</li>
 * </ol>
 */
public class BattleScreen {

    /**
     * Internal state machine driving which UI interactions are active.
     * <ul>
     *   <li>{@code TICKING} — gauge bars advancing, no player input expected.</li>
     *   <li>{@code PLAYER_CHOOSING_SKILL} — skill buttons are shown.</li>
     *   <li>{@code PLAYER_CHOOSING_TARGET} — student panels are click-enabled for target selection.</li>
     *   <li>{@code GAME_OVER} — overlay is visible, game loop is stopped.</li>
     * </ul>
     */
    private enum BattleState {
        TICKING, PLAYER_CHOOSING_SKILL, PLAYER_CHOOSING_TARGET, GAME_OVER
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
    private List<Student> targetTeam; // set only while choosing a target

    // ─── Shared UI nodes ──────────────────────────────────────────────
    private TextArea battleLog;
    private Label    statusLabel;
    private HBox     skillBar;
    private Label    gameOverHeading;
    private Label    gameOverSub;
    private VBox     gameOverOverlay;

    private static final double BAR_W = 255.0;

    /**
     * @param app         the application instance used to return to the draft screen
     * @param gameManager shared state holding both teams and turn count
     */
    public BattleScreen(Main app, GameManager gameManager) {
        this.app         = app;
        this.gameManager = gameManager;
    }

    /**
     * Builds the full battle layout, starts the game loop, and returns the root node.
     * Must be called on the JavaFX Application Thread.
     *
     * @return the root {@link javafx.scene.layout.StackPane} for the battle scene
     */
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
        // Player 2 section (top)
        Label enemyTitle = sectionHeading("PLAYER 2 TEAM");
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

        // Player 1 section (bottom)
        Label playerTitle = sectionHeading("PLAYER 1 TEAM");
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
        ImageView logo = StudentImage.generate(s);
        logo.setFitWidth(80);
        logo.setFitHeight(80);
        StackPane portrait = new StackPane(logo);
        portrait.setPrefSize(80, 80);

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
        int actingPlayer = playerTeam.contains(s) ? 1 : 2;
        state = BattleState.PLAYER_CHOOSING_SKILL;
        statusLabel.setText("Player " + actingPlayer + " - " + s.getName() + "'s turn!  Choose a skill.");
        populateSkillBar(s);
        skillBar.setVisible(true);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  Skill selection & execution
    // ═══════════════════════════════════════════════════════════════════

    private void populateSkillBar(Student s) {
        skillBar.getChildren().clear();

        for (Skill sk : s.getSkills()) {
            boolean rdy = sk.isReady();

            Button btn = new Button(sk.getName() + (rdy ? "" : "  [" + sk.getCurrentCoolDown() + "]"));

            if (rdy) {
                btn.setStyle(skillBtnStyle(sk.getElement()));
                final Skill captured = sk;
                btn.setOnAction(e -> onSkillSelected(s, captured));
            } else {
                btn.setStyle(skillBtnOffStyle());
                btn.setDisable(true);
            }

            String tt =
                sk.getName() + "\n" +
                sk.getDescription() + "\n" +
                "Type:    " + sk.getElement().name() + "\n" +
                "Target:  " + targetLabel(sk) +
                "\nCooldown: " + sk.getCoolDown() + " action(s)" +
                (rdy ? "" : "\nRemaining: " + sk.getCurrentCoolDown() + " action(s)");

            Tooltip tooltip = new Tooltip(tt);
            tooltip.setStyle("-fx-font-size: 12px; -fx-font-family: 'Monospace';");
            tooltip.setShowDelay(Duration.millis(150));
            btn.setTooltip(tooltip);

            skillBar.getChildren().add(btn);
        }
    }

    private void onSkillSelected(Student attacker, Skill skill) {
        skillBar.setVisible(false);

        List<Student> side = resolveTargetSide(attacker, skill.getTargetSide());
        targetTeam = (skill.getTargetMode() == TargetMode.SINGLE || skill.getTargetMode() == TargetMode.AOE) ? side : null;

        if (skill.getTargetMode() == TargetMode.SELF) {
            executeSkill(attacker, skill, Collections.singletonList(attacker));
            return;
        }

        if (skill.getTargetMode() == TargetMode.AOE) {
            List<Student> targets = new ArrayList<>();
            for (Student e : side) if (e.getCurrentHp() > 0) targets.add(e);
            executeSkill(attacker, skill, targets);
            return;
        }

        // SINGLE target selection
        state = BattleState.PLAYER_CHOOSING_TARGET;
        int actingPlayer = playerTeam.contains(attacker) ? 1 : 2;
        statusLabel.setText("Player " + actingPlayer + ": Click a target!");

        for (Student t : side) {
            if (t.getCurrentHp() <= 0) continue;
            VBox panel = panelMap.get(t);
            final Student captured = t;
            panel.setOnMouseClicked(ev -> {
                clearTargetMode();
                executeSkill(attacker, skill, Collections.singletonList(captured));
            });
        }
        refreshAllPanels();
    }

    private void clearTargetMode() {
        targetTeam = null;
        for (Student s : allStudents) panelMap.get(s).setOnMouseClicked(null);
    }

    private void executeSkill(Student attacker, Skill skill, List<Student> targets) {
        SoundManager.playSkillUse();
        String aoeTag = skill.getTargetMode() == TargetMode.AOE ? " [AoE]" : "";
        log(">> " + attacker.getName() + " uses [" + skill.getName() + "]" + aoeTag);

        if (skill.usesElementMultiplier()) {
            for (Student target : targets) {
                if (target.getCurrentHp() <= 0) continue;
                double bonus = skill.calculateElementBonusAgainst(target.getElement());
                String eff = effectivenessLabel(bonus);
                if (eff != null) {
                    log("   " + target.getName() + ": " + eff + " (x" + formatMultiplier(bonus) + ")");
                }
            }
        }

        List<String> lines = skill.execute(attacker, targets);
        for (String line : lines) log(line);

        for (Student target : targets) {
            if (target.getCurrentHp() == 0) {
                SoundManager.playDefeat();
                log("   " + target.getName() + " has been DEFEATED!");
            }
        }

        // Apply cooldown and reset gauge
        skill.use();
        tickCooldownsForStudentExcept(attacker, skill);
        attacker.resetAttackBar();

        activeStudent = null;
        skillBar.setVisible(false);
        clearTargetMode();
        state = BattleState.TICKING;
        refreshAllPanels();

        gameManager.incrementTurn();

        if (gameManager.isGameOver()) {
            showGameOver(false);
        } else if (gameManager.isStalemate()) {
            showGameOver(true);
        } else {
            gameLoop.play();
        }
    }

    /**
     * Cooldowns are measured in "turns taken by the same student".
     * After {@code actor} performs an action, we tick down that student's other skills
     * (but not the one that was just used, so a 3-turn cooldown really takes 3 of
     * that student's future turns).
     */
    private void tickCooldownsForStudentExcept(Student actor, Skill justUsed) {
        for (Skill sk : actor.getSkills()) {
            if (sk == justUsed) continue;
            sk.tickCoolDown();
        }
    }

    private List<Student> resolveTargetSide(Student caster, TargetSide side) {
        if (side == TargetSide.SELF) return Collections.singletonList(caster);
        boolean casterIsP1 = playerTeam.contains(caster);
        if (side == TargetSide.ALLY) return casterIsP1 ? playerTeam : enemyTeam;
        return casterIsP1 ? enemyTeam : playerTeam;
    }

    private String targetLabel(Skill sk) {
        String mode = switch (sk.getTargetMode()) {
            case SELF -> "Self";
            case SINGLE -> "Single";
            case AOE -> "All";
        };
        String side = switch (sk.getTargetSide()) {
            case SELF -> "Self";
            case ALLY -> "Ally";
            case ENEMY -> "Enemy";
        };
        if (sk.getTargetMode() == TargetMode.SELF || sk.getTargetSide() == TargetSide.SELF) return "Self";
        return mode + " " + side;
    }

    private String effectivenessLabel(double mult) {
        // Comparisons are tolerant because multipliers can arrive as doubles.
        if (approx(mult, 1.0)) return null;          // don't show x1
        if (approx(mult, 0.0)) return "immune";
        if (approx(mult, 0.25)) return "just a scratch";
        if (approx(mult, 0.5)) return "not effective";
        if (approx(mult, 1.5)) return "effective";
        if (approx(mult, 2.0)) return "very effective";

        // Fallback for any unexpected multiplier values.
        return mult > 1.0 ? "effective" : "not effective";
    }

    private String formatMultiplier(double mult) {
        if (approx(mult, 0.0)) return "0";
        if (approx(mult, 0.25)) return "0.25";
        if (approx(mult, 0.5)) return "0.5";
        if (approx(mult, 1.0)) return "1";
        if (approx(mult, 1.5)) return "1.5";
        if (approx(mult, 2.0)) return "2";
        return String.format(Locale.US, "%.2f", mult).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    private boolean approx(double a, double b) {
        return Math.abs(a - b) < 1e-9;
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
            double gaugeRatio = Math.min(1.0, s.getGaugeBar() / 100.0);
            gaugeFillMap.get(s).setWidth(Math.max(0, BAR_W * gaugeRatio));

            // Panel border / highlight
            VBox panel = panelMap.get(s);
            if (dead) {
                panel.setStyle(panelDeadStyle());
                panel.setOpacity(0.42);
            } else if (s == activeStudent) {
                panel.setStyle(panelActiveStyle());
                panel.setOpacity(1.0);
            } else if (state == BattleState.PLAYER_CHOOSING_TARGET && targetTeam != null && targetTeam.contains(s)) {
                panel.setStyle(panelTargetStyle());
                panel.setOpacity(1.0);
            } else {
                panel.setStyle(panelStyle(s.getElement()));
                panel.setOpacity(1.0);
            }
        }
    }

    private void showGameOver(boolean stalemate) {
        state = BattleState.GAME_OVER;
        gameLoop.stop();
        SoundManager.playVictory();

        if (stalemate) {
            gameOverHeading.setText("DRAW!");
            gameOverHeading.setStyle("-fx-font-size: 62px; -fx-font-weight: bold; -fx-text-fill: #AAAAAA;");
            gameOverSub.setText("Turn limit reached — no winner.");
            log("=== DRAW — TURN LIMIT REACHED ===");
        } else {
            boolean p1Alive = playerTeam.stream().anyMatch(s -> s.getCurrentHp() > 0);
            boolean p2Alive = enemyTeam.stream().anyMatch(s -> s.getCurrentHp() > 0);
            int winner = p1Alive && !p2Alive ? 1 : (!p1Alive && p2Alive ? 2 : 0);
            boolean p1Won = winner == 1;
            gameOverHeading.setText(winner == 0 ? "GAME OVER" : ("PLAYER " + winner + " WINS!"));
            gameOverHeading.setStyle("-fx-font-size: 62px; -fx-font-weight: bold; -fx-text-fill: "
                + (p1Won ? "#FFD700" : "#E74C3C") + ";");
            gameOverSub.setText(winner == 0 ? "No winner could be determined." : ("Player " + winner + " is victorious."));
            log(winner == 0 ? "=== GAME OVER ===" : ("=== PLAYER " + winner + " WINS ==="));
        }

        gameOverOverlay.setVisible(true);
    }

    private void log(String msg) {
        battleLog.appendText(msg + "\n");
    }

    private void logTeams() {
        SoundManager.playBattleStart();
        log("=== BATTLE START ===");
        StringJoiner pj = new StringJoiner(", ");
        for (Student s : playerTeam) pj.add(s.getName());
        log("Player 1:    " + pj);

        StringJoiner ej = new StringJoiner(", ");
        for (Student s : enemyTeam) ej.add(s.getName());
        log("Player 2:    " + ej);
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
