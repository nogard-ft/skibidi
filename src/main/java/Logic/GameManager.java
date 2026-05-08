package Logic;

// Manages UI and handle clicks

import Components.Characters.Student;

import java.util.ArrayList;
import java.util.List;

public class GameManager {

    private List<Student> player1Team = new ArrayList<>();
    private List<Student> player2Team = new ArrayList<>();
    private boolean isP1Turn = true;

    public void addStudentToTeam(Student student, int player){
        if (player == 1 && player1Team.size() < 3) {
            player1Team.add(student);
        } else if (player == 2 && player2Team.size() < 3) {
            player2Team.add(student);
        }
    }

    public List<Student> getPlayer1Team() {
        return player1Team;
    }

    public List<Student> getPlayer2Team() {
        return player2Team;
    }

    public boolean isDraftFinished(){
        return player1Team.size()==3 && player2Team.size()==3;
    }

    public boolean isGameOver(){
        boolean p1Alive = player1Team.stream().anyMatch(s -> s.getCurrentHp() > 0);
        boolean p2Alive = player2Team.stream().anyMatch(s -> s.getCurrentHp() > 0);
        return !p1Alive || !p2Alive;
    }

}
