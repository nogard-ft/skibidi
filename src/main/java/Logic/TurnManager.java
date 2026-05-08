package Logic;

// Manages turns

import Components.Characters.Student;

import java.util.ArrayList;
import java.util.List;

public class TurnManager {

    private List<Student> allStudents;

    public TurnManager(List<Student> p1Team , List<Student> p2Team ){
        allStudents = new ArrayList<Student>();
        allStudents.addAll(p1Team);
        allStudents.addAll(p2Team);
    }


    public Student getNextReadyStudent () {
        while(true){
            for (Student s : allStudents){
                if(s.getCurrentHP()>0){
                    s.tickGaugeBar();
                    s.turnStart();
                    return s;
                }
            }
        }
    }

}
