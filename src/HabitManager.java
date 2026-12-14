import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.time.LocalDate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;

public class HabitManager {

    private int userId;

    private int level = 1;
    private int exp = 0;
    private String lvName = "초보자";

    private ArrayList<Habit> HabitList = new ArrayList<>();

    public HabitManager(int userId) {
        this.userId = userId;

        loadUserStats();
        loadHabits();
    }

    private void loadUserStats() {
        String sql = "SELECT level, exp FROM users WHERE user_id = ?";

        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    level = rs.getInt("level");
                    exp = rs.getInt("exp");
                }
            }

            updateLvName();

        } catch (SQLException e) {
            System.out.println("회원 정보 불러오기 실패!");
            e.printStackTrace();
        }
    }

    private boolean saveUserStats() {
        String sql = "UPDATE users SET level = ?, exp = ? WHERE user_id = ?";

        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, level);
            pstmt.setInt(2, exp);
            pstmt.setInt(3, userId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("경험치 저장 실패!");
            e.printStackTrace();
            return false;
        }
    }

    public void loadHabits() {
        HabitList.clear();

        String sql = "SELECT habit_id, habit_name, category "
                + "FROM habits WHERE user_id = ?";

        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int habitId = rs.getInt("habit_id");
                    String habitName = rs.getString("habit_name");
                    String category = rs.getString("category");

                    ArrayList<String> days = new ArrayList<>();

                    Habit habit = new Habit(
                            habitId, habitName, days, category
                    );

                    HabitList.add(habit);
                }
            }

        } catch (SQLException e) {
            System.out.println("습관 목록 불러오기 실패!");
            e.printStackTrace();
        }
    }

    public Set<Integer> loadTodayCompletedHabits() {
        Set<Integer> completedIds = new HashSet<>();

        String sql = "SELECT hr.habit_id "
                + "FROM habit_records hr "
                + "JOIN habits h ON hr.habit_id = h.habit_id "
                + "WHERE h.user_id = ? "
                + "AND hr.completed_date = ? "
                + "AND hr.is_completed = TRUE";

        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setDate(2, Date.valueOf(LocalDate.now()));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    completedIds.add(rs.getInt("habit_id"));
                }
            }

        } catch (SQLException e) {
            System.out.println("오늘의 완료 기록 불러오기 실패!");
            e.printStackTrace();
        }

        return completedIds;
    }

    public boolean saveHabitRecord(int habitId, boolean completed) {

        String sql = "INSERT INTO habit_records "
                + "(habit_id, completed_date, is_completed) "
                + "VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "is_completed = VALUES(is_completed)";

        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, habitId);
            pstmt.setDate(2, Date.valueOf(LocalDate.now()));
            pstmt.setBoolean(3, completed);

            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("습관 완료 기록 저장 실패!");
            e.printStackTrace();
            return false;
        }
    }

    public boolean addHabit(String habitName, String category) {

        if (habitName == null || habitName.trim().isEmpty()) {
            return false;
        }

        String sql = "INSERT INTO habits "
                + "(user_id, habit_name, category) VALUES (?, ?, ?)";

        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, habitName);
            pstmt.setString(3, category);

            int result = pstmt.executeUpdate();

            if (result > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int habitId = rs.getInt(1);

                        ArrayList<String> days = new ArrayList<>();

                        Habit habit = new Habit(
                                habitId, habitName, days, category
                        );

                        HabitList.add(habit);
                        return true;
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("습관 등록 실패!");
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteHabit(Habit habit) {

        String deleteRecords = "DELETE FROM habit_records WHERE habit_id = ?";
        String deleteHabit = "DELETE FROM habits "
                + "WHERE habit_id = ? AND user_id = ?";

        try (Connection conn = DBconnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement recordPstmt =
                         conn.prepareStatement(deleteRecords);
                 PreparedStatement habitPstmt =
                         conn.prepareStatement(deleteHabit)) {

                recordPstmt.setInt(1, habit.getHabitId());
                recordPstmt.executeUpdate();

                habitPstmt.setInt(1, habit.getHabitId());
                habitPstmt.setInt(2, userId);

                int result = habitPstmt.executeUpdate();

                if (result > 0) {
                    conn.commit();
                    HabitList.remove(habit);
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("습관 삭제 실패!");
            e.printStackTrace();
            return false;
        }
    }

    public boolean addExp(int amount) {

        int oldExp = exp;
        int oldLevel = level;

        exp += amount;

        boolean levelUp = false;

        while (exp >= 100) {
            level++;
            exp -= 100;
            levelUp = true;
        }

        updateLvName();

        if (!saveUserStats()) {
            exp = oldExp;
            level = oldLevel;
            updateLvName();
            return false;
        }

        return levelUp;
    }

    public boolean subExp(int amount) {

        int oldExp = exp;
        int oldLevel = level;

        exp -= amount;

        if (exp < 0) {
            if (level > 1) {
                level--;
                exp += 100;
            } else {
                exp = 0;
            }
        }

        updateLvName();

        if (!saveUserStats()) {
            exp = oldExp;
            level = oldLevel;
            updateLvName();
            return false;
        }

        return true;
    }

    public int getExp() {
        return exp;
    }

    public ArrayList<Habit> getHabitList() {
        return HabitList;
    }

    public int getLevel() {
        return level;
    }

    public String getlvName() {
        return lvName;
    }

    public void updateLvName() {

        if (level <= 5) {
            lvName = "초보자";
        } else if (level <= 10) {
            lvName = "수습 숲지기";
        } else if (level <= 15) {
            lvName = "견습 관리인";
        } else if (level <= 25) {
            lvName = "정원사";
        } else if (level <= 35) {
            lvName = "나무 수호자";
        } else if (level <= 45) {
            lvName = "숲 감시자";
        } else if (level <= 55) {
            lvName = "숲의 파수꾼";
        } else if (level <= 70) {
            lvName = "숙련 숲지기";
        } else if (level <= 85) {
            lvName = "숲의 현자";
        } else {
            lvName = "대숲지기";
        }
    }

    public Map<String, Integer> getCategoryCompletionCounts() {

        Map<String, Integer> counts = new HashMap<>();

        String sql =
                "SELECT h.category, COUNT(*) AS completed_count " +
                        "FROM habits h " +
                        "JOIN habit_records r ON h.habit_id = r.habit_id " +
                        "WHERE h.user_id = ? AND r.is_completed = TRUE " +
                        "GROUP BY h.category";

        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    String category = rs.getString("category");
                    int count = rs.getInt("completed_count");

                    counts.put(category, count);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return counts;
    }

    public int getTreeLevel(int count) {

        if (count >= 21) {
            return 6;
        } else if (count >= 16) {
            return 5;
        } else if (count >= 11) {
            return 4;
        } else if (count >= 7) {
            return 3;
        } else if (count >= 4) {
            return 2;
        } else if (count >= 1) {
            return 1;
        }

        return 0;
    }
}