
import java.util.ArrayList;

public class Habit {

    private int habitId;
    private String HabitName;
    private ArrayList<String> Days;
    private String category;

    public Habit(int habitId, String HabitName,
                 ArrayList<String> Days, String category) {

        this.habitId = habitId;
        this.HabitName = HabitName;
        this.Days = Days;
        this.category = category;
    }

    public int getHabitId() {
        return habitId;
    }

    public String getHabitName() {
        return HabitName;
    }

    public ArrayList<String> getDays() {
        return Days;
    }

    public String getCategory() {
        return category;
    }
}
