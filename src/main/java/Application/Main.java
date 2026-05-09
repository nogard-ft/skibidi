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

public class Main extends Application {

    private GameManager gameManager;
    private Stage primaryStage;
    @Override
    public void start(Stage primaryStage) {

        this.gameManager = new GameManager();
        this.primaryStage=primaryStage;

        showDraftScreen();

        primaryStage.setTitle("Super Duper Cool Game Title");
        primaryStage.show();

    }

    public void showDraftScreen(){
        // Start a fresh game each time we go back to drafting.
        this.gameManager = new GameManager();
        DraftScreen draft = new DraftScreen(this, gameManager);
        Scene scene = new Scene(draft.getView(), 1200, 800);
        primaryStage.setScene(scene);
    }

    public void showBattleScreen(){
        BattleScreen battle = new BattleScreen(this, gameManager);
        Scene scene = new Scene(battle.getView(), 1200, 800);
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
