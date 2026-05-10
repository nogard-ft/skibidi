package Logic;

import Components.Student;

import java.util.ArrayList;
import java.util.List;

/**
 * Determines whose turn it is by repeatedly advancing every living student's gauge bar.
 *
 * <p>Each call to {@link #getNextReadyStudent()} ticks every living student's gauge
 * once per round and loops until one student's gauge reaches 100, then returns that student.
 *
 * <p>Player 1's students are stored before Player 2's, so ties are broken in favour of P1.
 */
public class TurnManager {

    /** Combined list of all students in turn-evaluation order (P1 then P2). */
    private List<Student> allStudents;

    /**
     * Builds the turn order by concatenating both teams.
     *
     * @param p1Team Player 1's drafted students
     * @param p2Team Player 2's drafted students
     */
    public TurnManager(List<Student> p1Team , List<Student> p2Team ){
        allStudents = new ArrayList<Student>();
        allStudents.addAll(p1Team);
        allStudents.addAll(p2Team);
    }

    /**
     * Ticks every living student's gauge each round and returns the first student
     * whose gauge reaches 100. Ties are broken by list order (P1 before P2).
     *
     * @return the student who is now turn-ready (gauge ≥ 100)
     */
    public Student getNextReadyStudent() {
        while (true) {
            for (Student s : allStudents) {
                if (s.getCurrentHp() > 0) s.tickGaugeBar();
            }
            for (Student s : allStudents) {
                if (s.getCurrentHp() > 0 && s.isTurnReady()) return s;
            }
        }
    }

}
