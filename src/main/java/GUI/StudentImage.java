package GUI;

import Components.Student;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class StudentImage {

    public static final int SIZE = 150;

    public static ImageView generate(Student s) {
        String file = switch (s.getElement()) {
            case Bully       -> "/resources/bullylogo.png";
            case Nerd        -> "/resources/nerdlogo.png";
            case BrainRotted -> "/resources/brainrottedlogo.png";
            default          -> "/resources/normielogo.png";
        };
        Image img = new Image(StudentImage.class.getResourceAsStream(file), SIZE, SIZE, true, true);
        ImageView iv = new ImageView(img);
        iv.setFitWidth(SIZE);
        iv.setFitHeight(SIZE);
        return iv;
    }
}