package GUI;

import Components.Student;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * Utility class that produces element-specific portrait {@link ImageView}s for students.
 *
 * <p>Each {@link Components.Element} maps to a PNG resource bundled in the jar:
 * <ul>
 *   <li>Bully       → {@code /resources/bullylogo.png}</li>
 *   <li>Nerd        → {@code /resources/nerdlogo.png}</li>
 *   <li>BrainRotted → {@code /resources/brainrottedlogo.png}</li>
 *   <li>Normie      → {@code /resources/normielogo.png}</li>
 * </ul>
 */
public class StudentImage {

    /** Default pixel size (width and height) used in the draft screen. */
    public static final int SIZE = 150;

    /**
     * Creates an {@link ImageView} whose image matches the student's element.
     * The view is sized to {@link #SIZE} × {@link #SIZE} by default; callers may
     * override {@code fitWidth}/{@code fitHeight} for other contexts (e.g. battle panels).
     *
     * @param s the student whose element selects the portrait image
     * @return a ready-to-display {@link ImageView}
     */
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