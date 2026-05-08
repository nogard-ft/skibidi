package GUI;

import Application.Main;
import Components.Characters.Student;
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
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.*;

public class DraftScreen {

    private final Main          app;
    private final GameManager   gameManager;
    private final List<Student> roster;

    private final Set<Student>       selected = new LinkedHashSet<>();
    private final Map<Student, VBox> cardMap  = new HashMap<>();

    private Label  selectionLabel;
    private Button confirmBtn;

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
        Label title = new Label("SELECT YOUR TEAM");
        title.setStyle(
            "-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #FFD700; " +
            "-fx-font-family: 'Monospace';"
        );

        Label sub = new Label("Choose 3 students to battle for you");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #888899;");

        VBox titleBox = new VBox(4, title, sub);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        HBox legend = buildLegend();

        HBox header = new HBox(titleBox);
        HBox.setHgrow(titleBox, Priority.ALWAYS);
        header.getChildren().add(legend);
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

    private VBox buildCard(Student s) {
        // Portrait: element-colored circle + first initial
        Circle circle = new Circle(40);
        circle.setFill(Color.web(elemColor(s.getElement())));
        circle.setOpacity(0.88);

        Text initial = new Text(s.getName().substring(0, 1).toUpperCase());
        initial.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-fill: white;");

        StackPane portrait = new StackPane(circle, initial);
        portrait.setPrefSize(86, 86);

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
        Label statsLabel = new Label("HP " + s.getMaxHp() + "   ATK " + s.getAttack());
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
        card.setOnMouseEntered(e -> { if (!selected.contains(s)) card.setStyle(cardHover(s.getElement())); });
        card.setOnMouseExited(e  -> { if (!selected.contains(s)) card.setStyle(cardDefault(s.getElement())); });

        // Click to toggle
        card.setOnMouseClicked(e -> toggleSelection(s));

        // Tooltip with description and stats
        Tooltip tt = new Tooltip(
            s.getName() + "  [" + s.getElement().name() + "]\n" +
            s.getDescription() + "\n" +
            "HP: " + s.getMaxHp() + "   ATK: " + s.getAttack()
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
        confirmBtn.setOnAction(e -> startBattle());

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
        VBox  card  = cardMap.get(s);
        Label badge = (Label) card.getUserData();

        if (selected.contains(s)) {
            selected.remove(s);
            badge.setVisible(false);
            card.setStyle(cardDefault(s.getElement()));
        } else if (selected.size() < 3) {
            selected.add(s);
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

    private void startBattle() {
        // Player's 3 picks
        for (Student s : selected) gameManager.addStudentToTeam(s, 1);

        // AI randomly picks 3 from the remaining pool
        List<Student> remaining = new ArrayList<>(roster);
        remaining.removeAll(selected);
        Collections.shuffle(remaining);
        for (int i = 0; i < 3; i++) gameManager.addStudentToTeam(remaining.get(i), 2);

        app.showBattleScreen();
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