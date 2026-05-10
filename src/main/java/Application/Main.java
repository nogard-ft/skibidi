package Application;

import GUI.BattleScreen;
import GUI.DraftScreen;
import Logic.GameManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.event.EventHandler;
import javafx.application.Platform;

/**
 * JavaFX application entry point.
 * Owns the primary {@link Stage} and switches between the draft and battle scenes.
 */
public class Main extends Application {

    /** Shared game state passed to every screen. */
    private GameManager gameManager;

    /** The single application window. */
    private Stage primaryStage;

    /**
     * Initialises the game manager, builds the first scene, and shows the window.
     *
     * @param primaryStage the window provided by the JavaFX runtime
     */
    @Override
    public void start(Stage primaryStage) {

        this.gameManager = new GameManager();
        this.primaryStage=primaryStage;

        showDraftScreen();

        primaryStage.setTitle("เด็กยืดตีกัน");
        primaryStage.show();

    }

    /**
     * Replaces the current scene with a fresh {@link GUI.DraftScreen}.
     * Also resets the {@link GameManager} so a new game begins from scratch.
     */
    public void showDraftScreen(){
        // Start a fresh game each time we go back to drafting.
        this.gameManager = new GameManager();
        DraftScreen draft = new DraftScreen(this, gameManager);
        Scene scene = new Scene(draft.getView(), 1200, 800);
        primaryStage.setScene(scene);
    }

    /**
     * Replaces the current scene with the {@link GUI.BattleScreen},
     * using the teams already assembled in the current {@link GameManager}.
     */
    public void showBattleScreen(){
        BattleScreen battle = new BattleScreen(this, gameManager);
        Scene scene = new Scene(battle.getView(), 1200, 800);
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
