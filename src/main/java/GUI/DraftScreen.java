package GUI;

import Application.Main;
import Components.Student;
import Components.Element;
import Logic.GameManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.*;

/**
 * JavaFX scene that lets both players draft their teams before the battle starts.
 *
 * <p>The draft proceeds in two phases:
 * <ol>
 *   <li>Player 1 selects up to 3 students and clicks "CONFIRM P1".</li>
 *   <li>Player 2 selects up to 3 students (excluding P1's picks) and clicks "CONFIRM P2".</li>
 * </ol>
 * After both confirmations {@link Main#showBattleScreen()} is called to transition to battle.
 *
 * <p>Each student is displayed as a clickable card showing their portrait, element badge,
 * and base stats. Hovering shows a tooltip with the full description. Already-drafted cards
 * become greyed-out and unselectable for the second player.
 */
public class DraftScreen {

    private final Main          app;
    private final GameManager   gameManager;
    private final List<Student> roster;

    private final Set<Student>       selected = new LinkedHashSet<>();
    private final Set<Student>       drafted  = new HashSet<>();
    private final Map<Student, VBox> cardMap  = new HashMap<>();

    private Label  selectionLabel;
    private Button confirmBtn;

    private int   draftingPlayer = 1;
    private Label headerTitle;
    private Label headerSub;

    /**
     * @param app         the application instance used to switch scenes
     * @param gameManager shared state object that receives the drafted teams
     */
    public DraftScreen(Main app, GameManager gameManager) {
        this.app         = app;
        this.gameManager = gameManager;
        this.roster      = StudentRoster.createAllStudents();
    }

    /** Returns the root node of the draft scene. */
    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0F0F1A;");
        root.setTop(buildHeader());
        root.setCenter(buildCardGrid());
        root.setBottom(buildFooter());
        return root;
    }

    // ═══════════════════════════════════════════════════════════════════
    //  Layout builders
    // ═══════════════════════════════════════════════════════════════════

    private HBox buildHeader() {
        headerTitle = new Label();
        headerTitle.setStyle(
            "-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #FFD700; " +
            "-fx-font-family: 'Monospace';"
        );

        headerSub = new Label();
        headerSub.setStyle("-fx-font-size: 13px; -fx-text-fill: #888899;");
        refreshHeader();

        VBox titleBox = new VBox(4, headerTitle, headerSub);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        HBox legend = buildLegend();
        VBox info   = buildInfoPanel(true);
        VBox chart  = buildElementChart();

        HBox header = new HBox(titleBox);
        HBox.setHgrow(titleBox, Priority.ALWAYS);
        HBox infoRow = new HBox(12, info, chart);
        infoRow.setAlignment(Pos.CENTER_RIGHT);
        VBox right = new VBox(10, legend, infoRow);
        right.setAlignment(Pos.CENTER_RIGHT);
        header.getChildren().add(right);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 24, 12, 24));
        header.setStyle(
            "-fx-background-color: #09091A; " +
            "-fx-border-color: #FFD700; -fx-border-width: 0 0 2 0;"
        );
        return header;
    }

    private HBox buildLegend() {
        HBox box = new HBox(16);
        box.setAlignment(Pos.CENTER);
        box.getChildren().addAll(
            legendChip("Bully",        "#E74C3C", "Bully  >  Nerd"),
            legendChip("Nerd",         "#3498DB", "Nerd  >  BrainRotted"),
            legendChip("BrainRotted",  "#9B59B6", "BrainRotted  >  Bully")
        );
        return box;
    }

    private VBox buildElementChart() {
        Label heading = new Label("ELEMENT CHART");
        heading.setStyle(
            "-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #666677; " +
            "-fx-font-family: 'Monospace'; -fx-letter-spacing: 1.5;"
        );

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(4);

        // Based on Components.Skills.Skill#calculateElementBonusAgainst()
        grid.add(chartRow("Bully", "#E74C3C", "Nerd", "#3498DB", "x2",    "#FFD700"), 0, 0);
        grid.add(chartRow("Nerd",  "#3498DB", "BrainRotted", "#9B59B6", "x1.5", "#FFD700"), 0, 1);
        grid.add(chartRow("BrainRotted", "#9B59B6", "Bully", "#E74C3C", "x2", "#FFD700"), 0, 2);

        grid.add(chartRow("Nerd", "#3498DB", "Bully", "#E74C3C", "x0.5", "#AAAAAA"), 0, 3);
        grid.add(chartRow("Bully", "#E74C3C", "BrainRotted", "#9B59B6", "x0.25", "#AAAAAA"), 0, 4);
        grid.add(chartRow("BrainRotted", "#9B59B6", "Nerd", "#3498DB", "x0 (immune)", "#AAAAAA"), 0, 5);

        VBox box = new VBox(6, heading, grid);
        box.setAlignment(Pos.CENTER_RIGHT);
        box.setPadding(new Insets(6, 10, 6, 10));
        box.setStyle(
            "-fx-background-color: #080814; " +
            "-fx-border-color: #2A2A44; -fx-border-width: 1; " +
            "-fx-background-radius: 6; -fx-border-radius: 6;"
        );
        return box;
    }

    private HBox chartRow(String aName, String aColor, String bName, String bColor, String mult, String multColor) {
        Label a = new Label(aName);
        a.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + aColor + ";");

        Label arrow = new Label("→");
        arrow.setStyle("-fx-font-size: 11px; -fx-text-fill: #777788; -fx-font-family: 'Monospace';");

        Label b = new Label(bName);
        b.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + bColor + ";");

        Label m = new Label(mult);
        m.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + multColor + ";");

        HBox row = new HBox(6, a, arrow, b, m);
        row.setAlignment(Pos.CENTER_RIGHT);
        return row;
    }

    private HBox legendChip(String name, String color, String advantage) {
        Circle dot = new Circle(7);
        dot.setFill(Color.web(color));

        Label lbl = new Label(name);
        lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        HBox chip = new HBox(6, dot, lbl);
        chip.setAlignment(Pos.CENTER);

        Tooltip tt = new Tooltip(advantage);
        tt.setShowDelay(Duration.millis(100));
        Tooltip.install(chip, tt);

        return chip;
    }

    private ScrollPane buildCardGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(18, 24, 18, 24));
        grid.setAlignment(Pos.TOP_CENTER);

        int cols = 5;
        for (int i = 0; i < roster.size(); i++) {
            Student s = roster.get(i);
            VBox card = buildCard(s);
            cardMap.put(s, card);
            grid.add(card, i % cols, i / cols);
        }

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: #0F0F1A; -fx-background-color: #0F0F1A;");
        return scroll;
    }

    private VBox buildInfoPanel(boolean compact) {
        Label heading = new Label("GAME INFO");
        heading.setStyle(
            "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #FFD700; " +
            "-fx-font-family: 'Monospace';"
        );

        Label descHeading = new Label("Description");
        descHeading.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #666677; " +
                             "-fx-font-family: 'Monospace';");

        Label desc = new Label(
            "Draft a team of students and battle using skills with elemental matchups.\n" +
            "Bully, Nerd, and BrainRotted have strengths and weaknesses."
        );
        desc.setWrapText(true);
        desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #C8C8C8;");

        Label howHeading = new Label("How To Play");
        howHeading.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #666677; " +
                            "-fx-font-family: 'Monospace';");

        Label how = new Label(
            "1. Player 1 drafts 3 characters.\n" +
            "2. Player 2 drafts 3 characters.\n" +
            "3. In battle, when a character's gauge is full, choose a skill.\n" +
            "4. Pick targets (enemy or ally) depending on the skill.\n" +
            "5. Defeat all opponents to win."
        );
        how.setWrapText(true);
        how.setStyle("-fx-font-size: 12px; -fx-text-fill: #C8C8C8;");

        VBox content = new VBox(10, descHeading, desc, hRule(), howHeading, how);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scroll.setPrefViewportHeight(compact ? 140 : 220);

        VBox box = new VBox(10, heading, hRule(), scroll);
        box.setPrefWidth(compact ? 380 : 280);
        box.setMaxWidth(compact ? 380 : 280);
        box.setMaxHeight(compact ? 210 : 300);
        box.setPadding(new Insets(compact ? 10 : 18, compact ? 12 : 18, compact ? 10 : 18, compact ? 12 : 18));
        box.setStyle(
            "-fx-background-color: #080814; " +
            "-fx-border-color: #2A2A44; -fx-border-width: 1; " +
            "-fx-background-radius: 8; -fx-border-radius: 8;"
        );
        return box;
    }

    private Region hRule() {
        Region r = new Region();
        r.setPrefHeight(2);
        r.setStyle("-fx-background-color: #1E1E30;");
        return r;
    }

    private VBox buildCard(Student s) {
        // Portrait: procedural character avatar
        StackPane portrait = new StackPane(StudentImage.generate(s));
        portrait.setPrefSize(StudentImage.SIZE, StudentImage.SIZE);

        // Name
        Label nameLabel = new Label(s.getName());
        nameLabel.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #EEEEEE; " +
            "-fx-font-family: 'Monospace';"
        );

        // Type badge
        Label typeLabel = new Label(s.getElement().name());
        typeLabel.setStyle(
            "-fx-font-size: 11px; -fx-font-weight: bold; " +
            "-fx-text-fill: " + elemColor(s.getElement()) + "; " +
            "-fx-background-color: " + elemColor(s.getElement()) + "22; " +
            "-fx-padding: 2 8; -fx-background-radius: 4;"
        );

        // Stats
        Label statsLabel = new Label("HP " + s.getMaxHp() + "   ATK " + s.getAttack() + "   SPD " + s.getSpeed());
        statsLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #555566;");

        // "SELECTED" badge, hidden by default
        Label badge = new Label("✓  SELECTED");
        badge.setStyle(
            "-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #FFD700; " +
            "-fx-background-color: #2A2000; -fx-padding: 2 8; -fx-background-radius: 4;"
        );
        badge.setVisible(false);

        VBox card = new VBox(7, portrait, nameLabel, typeLabel, statsLabel, badge);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPrefWidth(205);
        card.setPrefHeight(200);
        card.setPadding(new Insets(12, 8, 12, 8));
        card.setStyle(cardDefault(s.getElement()));
        card.setUserData(badge);

        // Hover
        card.setOnMouseEntered(e -> {
            if (!drafted.contains(s) && !selected.contains(s)) card.setStyle(cardHover(s.getElement()));
        });
        card.setOnMouseExited(e  -> {
            if (!drafted.contains(s) && !selected.contains(s)) card.setStyle(cardDefault(s.getElement()));
        });

        // Click to toggle
        card.setOnMouseClicked(e -> toggleSelection(s));

        // Tooltip with description and stats
        Tooltip tt = new Tooltip(
            s.getName() + "  [" + s.getElement().name() + "]\n" +
            s.getDescription() + "\n" +
            "HP: " + s.getMaxHp() + "   ATK: " + s.getAttack() + "   SPD: " + s.getSpeed()
        );
        tt.setStyle("-fx-font-size: 12px; -fx-font-family: 'Monospace';");
        tt.setShowDelay(Duration.millis(300));
        Tooltip.install(card, tt);

        return card;
    }

    private HBox buildFooter() {
        selectionLabel = new Label("Selected:  0 / 3");
        selectionLabel.setStyle(
            "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #AAAAAA; " +
            "-fx-font-family: 'Monospace';"
        );

        confirmBtn = new Button("CONFIRM  →");
        confirmBtn.setDisable(true);
        confirmBtn.setStyle(btnOff());
        confirmBtn.setOnAction(e -> confirmDraft());
        refreshHeader();

        HBox footer = new HBox(24, selectionLabel, confirmBtn);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(14, 24, 14, 24));
        footer.setStyle(
            "-fx-background-color: #09091A; " +
            "-fx-border-color: #FFD700; -fx-border-width: 2 0 0 0;"
        );
        return footer;
    }

    // ═══════════════════════════════════════════════════════════════════
    //  Selection & battle start
    // ═══════════════════════════════════════════════════════════════════

    private void toggleSelection(Student s) {
        if (drafted.contains(s)) return;

        VBox  card  = cardMap.get(s);
        Label badge = (Label) card.getUserData();

        if (selected.contains(s)) {
            selected.remove(s);
            badge.setVisible(false);
            card.setStyle(cardDefault(s.getElement()));
        } else if (selected.size() < 3) {
            selected.add(s);
            badge.setText("✓  SELECTED");
            badge.setVisible(true);
            card.setStyle(cardSelected());
        }
        updateFooter();
    }

    private void updateFooter() {
        int n = selected.size();
        selectionLabel.setText("Selected:  " + n + " / 3");

        if (n == 3) {
            confirmBtn.setDisable(false);
            confirmBtn.setStyle(btnOn());
            selectionLabel.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #FFD700; " +
                "-fx-font-family: 'Monospace';"
            );
        } else {
            confirmBtn.setDisable(true);
            confirmBtn.setStyle(btnOff());
            selectionLabel.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #AAAAAA; " +
                "-fx-font-family: 'Monospace';"
            );
        }
    }

    private void confirmDraft() {
        // Commit the current player's 3 picks
        for (Student s : selected) gameManager.addStudentToTeam(s, draftingPlayer);

        // Lock picked cards so the next player can't take them
        for (Student s : selected) {
            drafted.add(s);
            VBox card = cardMap.get(s);
            Label badge = (Label) card.getUserData();
            badge.setText(draftingPlayer == 1 ? "P1 PICK" : "P2 PICK");
            badge.setVisible(true);
            card.setOpacity(0.45);
            card.setStyle(cardDrafted());
        }

        selected.clear();
        updateFooter();

        if (draftingPlayer == 1) {
            draftingPlayer = 2;
            refreshHeader();
        } else {
            app.showBattleScreen();
        }
    }

    private void refreshHeader() {
        if (headerTitle == null || headerSub == null) return;

        headerTitle.setText("PLAYER " + draftingPlayer + " - SELECT YOUR TEAM");
        headerSub.setText("Player " + draftingPlayer + ": Choose 3 students");

        if (confirmBtn != null) {
            confirmBtn.setText(draftingPlayer == 1 ? "CONFIRM P1  →" : "CONFIRM P2  →");
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    //  Style helpers
    // ═══════════════════════════════════════════════════════════════════

    private String cardDefault(Element e) {
        return "-fx-background-color: #12122A; " +
               "-fx-border-color: " + elemColor(e) + "55; " +
               "-fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10; " +
               "-fx-cursor: hand;";
    }

    private String cardHover(Element e) {
        return "-fx-background-color: #1A1A38; " +
               "-fx-border-color: " + elemColor(e) + "; " +
               "-fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10; " +
               "-fx-cursor: hand; " +
               "-fx-effect: dropshadow(gaussian, " + elemColor(e) + "99, 10, 0.3, 0, 0);";
    }

    private String cardSelected() {
        return "-fx-background-color: #1F1A00; " +
               "-fx-border-color: #FFD700; -fx-border-width: 3; " +
               "-fx-border-radius: 10; -fx-background-radius: 10; " +
               "-fx-cursor: hand; " +
               "-fx-effect: dropshadow(gaussian, #FFD700AA, 12, 0.4, 0, 0);";
    }

    private String cardDrafted() {
        return "-fx-background-color: #0B0B14; " +
               "-fx-border-color: #2A2A2A; -fx-border-width: 2; " +
               "-fx-border-radius: 10; -fx-background-radius: 10; " +
               "-fx-cursor: default;";
    }

    private String btnOn() {
        return "-fx-background-color: #FFD700; -fx-text-fill: #0A0A14; " +
               "-fx-font-size: 15px; -fx-font-weight: bold; " +
               "-fx-padding: 10 32; -fx-background-radius: 8; -fx-cursor: hand;";
    }

    private String btnOff() {
        return "-fx-background-color: #2A2A2A; -fx-text-fill: #555555; " +
               "-fx-font-size: 15px; -fx-font-weight: bold; " +
               "-fx-padding: 10 32; -fx-background-radius: 8;";
    }

    private String elemColor(Element e) {
        return switch (e) {
            case Bully       -> "#E74C3C";
            case Nerd        -> "#3498DB";
            case BrainRotted -> "#9B59B6";
            default          -> "#95A5A6";
        };
    }
}
