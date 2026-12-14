import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;

public class HaruForestUI {

    private final HabitManager hbm;
    private int userId;

    private JFrame frame;
    private Font mainFont;
    private String userName;

    private JLabel profileLabel;
    private JProgressBar expBar;

    private CardLayout cardLayout;
    private JPanel contentPanel;

    private JPanel homeHabitList;
    private JPanel manageHabitList;
    private JPanel forestContainer;
    private JPanel statsContainer;

    private JComboBox<String> categoryFilter;

    private final String[] categories = {
            "공부", "건강", "생활", "식습관"
    };

    private final Set<Habit> completedHabits = new HashSet<>();

    private final Color backgroundColor = new Color(248, 246, 240);
    private final Color primaryGreen = new Color(138, 203, 76);
    private final Color darkGreen = new Color(34, 91, 48);

    public HaruForestUI(String userName, int userId) {
        this.userName = userName;
        this.userId = userId;
        this.hbm = new HabitManager(userId);

        Set<Integer> completedIds = hbm.loadTodayCompletedHabits();

        for (Habit habit : hbm.getHabitList()) {
            if (completedIds.contains(habit.getHabitId())) {
                completedHabits.add(habit);
            }
        }

        mainFont = new Font("맑은 고딕", Font.PLAIN, 13);

        frame = new JFrame("하루숲");
        frame.setSize(1100, 720);
        frame.setMinimumSize(new Dimension(900, 600));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(backgroundColor);
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        frame.setContentPane(mainPanel);

        JPanel sideBar = createSideBar();
        mainPanel.add(sideBar, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout(0, 12));
        rightPanel.setOpaque(false);

        rightPanel.add(createTopBar(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);

        contentPanel.add(createHomePanel(), "홈");
        contentPanel.add(createForestPanel(), "나의 숲");
        contentPanel.add(createHabitManagementPanel(), "습관 관리");
        contentPanel.add(createStatsPanel(), "통계");

        rightPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        refreshUI();
    }

    private JPanel createSideBar() {
        JPanel sideBar = new PixelCardPanel();
        sideBar.setBackground(Color.WHITE);
        sideBar.setLayout(new BoxLayout(sideBar, BoxLayout.Y_AXIS));
        sideBar.setPreferredSize(new Dimension(170, 0));

        JLabel title = new JLabel("메뉴");
        title.setFont(mainFont.deriveFont(Font.BOLD, 21f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        sideBar.add(title);
        sideBar.add(Box.createVerticalStrut(30));

        String[] menuNames = {
                "홈", "나의 숲", "습관 관리", "통계"
        };

        for (String menuName : menuNames) {
            JButton menuButton = new JButton(menuName);
            menuButton.setFont(mainFont.deriveFont(Font.BOLD, 14f));
            menuButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            menuButton.setMaximumSize(new Dimension(145, 42));
            menuButton.setPreferredSize(new Dimension(145, 42));
            menuButton.setFocusPainted(false);
            menuButton.setBackground(new Color(239, 245, 231));
            menuButton.setForeground(darkGreen);
            menuButton.setBorder(
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            );

            menuButton.addActionListener(e -> {
                cardLayout.show(contentPanel, menuName);
                refreshUI();
            });

            sideBar.add(menuButton);
            sideBar.add(Box.createVerticalStrut(10));
        }

        sideBar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("하루하루, 나만의 숲");
        footer.setFont(mainFont.deriveFont(10f));
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);
        sideBar.add(footer);

        return sideBar;
    }

    private JPanel createTopBar() {
        PixelCardPanel topBar = new PixelCardPanel();
        topBar.setBackground(Color.WHITE);
        topBar.setLayout(new BorderLayout(15, 0));
        topBar.setPreferredSize(new Dimension(0, 65));

        JLabel logoLabel;

        java.net.URL logoURL = getClass().getResource("/images/logo.png");

        if (logoURL != null) {
            ImageIcon originalIcon = new ImageIcon(logoURL);
            Image resizedImage = originalIcon.getImage().getScaledInstance(
                    -1, 36, Image.SCALE_SMOOTH
            );
            logoLabel = new JLabel(new ImageIcon(resizedImage));
        } else {
            logoLabel = new JLabel("Haru Forest");
            logoLabel.setFont(mainFont.deriveFont(Font.BOLD, 18f));
        }

        profileLabel = new JLabel();
        profileLabel.setFont(mainFont.deriveFont(Font.BOLD, 14f));

        expBar = new JProgressBar(0, 100);
        expBar.setStringPainted(true);
        expBar.setForeground(primaryGreen);
        expBar.setPreferredSize(new Dimension(170, 22));

        JPanel profilePanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 0)
        );
        profilePanel.setOpaque(false);
        profilePanel.add(profileLabel);
        profilePanel.add(expBar);

        topBar.add(logoLabel, BorderLayout.WEST);
        topBar.add(profilePanel, BorderLayout.EAST);

        return topBar;
    }


    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);

        JPanel habitCard = new PixelCardPanel();
        habitCard.setBackground(Color.WHITE);
        habitCard.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("오늘의 습관");
        title.setFont(mainFont.deriveFont(Font.BOLD, 20f));

        homeHabitList = new JPanel();
        homeHabitList.setLayout(
                new BoxLayout(homeHabitList, BoxLayout.Y_AXIS)
        );
        homeHabitList.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(homeHabitList);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        JButton addButton = new JButton("+ 습관 추가");
        styleButton(addButton);

        addButton.addActionListener(e -> showAddHabitDialog());

        habitCard.add(title, BorderLayout.NORTH);
        habitCard.add(scrollPane, BorderLayout.CENTER);
        habitCard.add(addButton, BorderLayout.SOUTH);

        panel.add(habitCard, BorderLayout.CENTER);

        return panel;
    }


    private JPanel createForestPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        JLabel title = new JLabel("나의 숲 지도");
        title.setFont(mainFont.deriveFont(Font.BOLD, 20f));

        JLabel description = new JLabel(
                "카테고리별로 내가 가꾸고 있는 숲을 확인해 보세요."
        );
        description.setFont(mainFont);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(Box.createVerticalStrut(8));
        heading.add(description);

        forestContainer = new JPanel(new GridLayout(2, 2, 12, 12));
        forestContainer.setOpaque(false);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(forestContainer, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createHabitManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setOpaque(false);

        JLabel title = new JLabel("습관 관리");
        title.setFont(mainFont.deriveFont(Font.BOLD, 20f));

        JButton addButton = new JButton("+ 습관 추가");
        styleButton(addButton);

        addButton.setFont(mainFont.deriveFont(Font.BOLD, 13f));
        addButton.setBorder(
                BorderFactory.createEmptyBorder(7, 12, 7, 12)
        );
        addButton.addActionListener(e -> showAddHabitDialog());

        categoryFilter = new JComboBox<>(
                new String[]{"전체", "공부", "건강", "생활", "식습관"}
        );
        categoryFilter.setFont(mainFont);
        categoryFilter.addActionListener(e -> refreshManageHabitList());

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        JPanel filterPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 5)
        );
        filterPanel.setOpaque(false);
        filterPanel.add(new JLabel("카테고리: "));
        filterPanel.add(categoryFilter);

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(filterPanel, BorderLayout.CENTER);
        topPanel.add(addButton, BorderLayout.EAST);

        manageHabitList = new JPanel();
        manageHabitList.setLayout(
                new BoxLayout(manageHabitList, BoxLayout.Y_AXIS)
        );
        manageHabitList.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(manageHabitList);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("나의 습관 통계");
        title.setFont(mainFont.deriveFont(Font.BOLD, 22f));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
                "나의 습관 달성 현황을 한눈에 확인해 보세요!"
        );
        description.setFont(mainFont.deriveFont(13f));
        description.setForeground(Color.GRAY);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(description);

        statsContainer = new JPanel();
        statsContainer.setLayout(
                new BoxLayout(statsContainer, BoxLayout.Y_AXIS)
        );
        statsContainer.setOpaque(false);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(statsContainer, BorderLayout.CENTER);

        return panel;
    }

    private void showAddHabitDialog() {
        JDialog dialog = new JDialog(frame, "습관 추가", true);
        dialog.setSize(360, 240);
        dialog.setLocationRelativeTo(frame);

        JPanel panel = new JPanel();
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel nameLabel = new JLabel("습관 이름");
        nameLabel.setFont(mainFont.deriveFont(Font.BOLD));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField nameField = new JTextField();
        nameField.setPreferredSize(new Dimension(300, 32));
        nameField.setMaximumSize(new Dimension(300, 32));
        nameField.setFont(mainFont);
        nameField.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel categoryLabel = new JLabel("카테고리");
        categoryLabel.setFont(mainFont.deriveFont(Font.BOLD));
        categoryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JComboBox<String> categoryBox = new JComboBox<>(categories);
        categoryBox.setPreferredSize(new Dimension(300, 32));
        categoryBox.setMaximumSize(new Dimension(300, 32));
        categoryBox.setFont(mainFont);
        categoryBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton registerButton = new JButton("등록");
        styleButton(registerButton);
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(nameLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(nameField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(categoryLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(categoryBox);
        panel.add(Box.createVerticalStrut(15));
        panel.add(registerButton);

        registerButton.addActionListener(e -> {
            String habitName = nameField.getText().trim();
            String category = (String) categoryBox.getSelectedItem();

            if (habitName.isEmpty()) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "습관 이름을 입력해 주세요."
                );
                return;
            }

            boolean success = hbm.addHabit(habitName, category);

            if (!success) {
                JOptionPane.showMessageDialog(
                        dialog, "습관 등록에 실패했습니다."
                );
                return;
            }

            refreshUI();
            dialog.dispose();
        });

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private void refreshUI() {
        hbm.updateLvName();

        profileLabel.setText(
                userName + " 님 (LV." + hbm.getLevel()
                        + " " + hbm.getlvName() + ")"
        );

        expBar.setValue(hbm.getExp());
        expBar.setString(hbm.getExp() + " / 100 EXP");

        refreshHomeHabitList();
        refreshManageHabitList();
        refreshForest();
        refreshStats();
    }

    private void refreshHomeHabitList() {
        homeHabitList.removeAll();

        ArrayList<Habit> habits = hbm.getHabitList();

        if (habits.isEmpty()) {
            homeHabitList.add(new JLabel(
                    "등록된 습관이 없어요. 습관을 추가해 보세요!"
            ));
        } else {
            for (Habit habit : habits) {
                JCheckBox checkBox = new JCheckBox(
                        "[" + habit.getCategory() + "] "
                                + habit.getHabitName()
                );

                checkBox.setFont(mainFont);
                checkBox.setOpaque(false);
                checkBox.setSelected(completedHabits.contains(habit));

                checkBox.addActionListener(e -> {

                    if (checkBox.isSelected()) {

                        boolean saved = hbm.saveHabitRecord(
                                habit.getHabitId(), true
                        );

                        if (!saved) {
                            checkBox.setSelected(false);
                            JOptionPane.showMessageDialog(
                                    frame, "완료 기록 저장에 실패했습니다."
                            );
                            return;
                        }

                        if (completedHabits.add(habit)) {
                            boolean levelUp = hbm.addExp(10);
                            refreshUI();

                            if (levelUp) {
                                JOptionPane.showMessageDialog(
                                        frame,
                                        "축하합니다! 레벨업했어요!"
                                );
                            }
                        }

                    } else {

                        boolean saved = hbm.saveHabitRecord(
                                habit.getHabitId(), false
                        );

                        if (!saved) {
                            checkBox.setSelected(true);
                            JOptionPane.showMessageDialog(
                                    frame, "완료 취소 저장에 실패했습니다."
                            );
                            return;
                        }

                        if (completedHabits.remove(habit)) {
                            hbm.subExp(10);
                            refreshUI();
                        }
                    }
                });

                homeHabitList.add(checkBox);
                homeHabitList.add(Box.createVerticalStrut(7));
            }
        }

        homeHabitList.revalidate();
        homeHabitList.repaint();
    }

    private void refreshManageHabitList() {
        if (manageHabitList == null) {
            return;
        }

        manageHabitList.removeAll();

        String selectedCategory = categoryFilter == null
                ? "전체"
                : (String) categoryFilter.getSelectedItem();

        boolean found = false;

        for (Habit habit : hbm.getHabitList()) {
            if (!"전체".equals(selectedCategory)
                    && !selectedCategory.equals(habit.getCategory())) {
                continue;
            }

            found = true;

            JPanel row = new JPanel(new BorderLayout(10, 5));
            row.setBackground(Color.WHITE);

            row.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    new Color(80, 80, 80), 1
                            ),
                            new EmptyBorder(10, 10, 10, 10)
                    )
            );
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));

            JLabel habitLabel = new JLabel(
                    "[" + habit.getCategory() + "] "
                            + habit.getHabitName()
            );
            habitLabel.setFont(mainFont);

            JButton deleteButton = new JButton("삭제");
            deleteButton.setFont(mainFont);
            deleteButton.setFocusPainted(false);

            deleteButton.addActionListener(e -> {
                int answer = JOptionPane.showConfirmDialog(
                        frame,
                        "이 습관을 삭제할까요?\n"
                                + habit.getHabitName(),
                        "습관 삭제",
                        JOptionPane.YES_NO_OPTION
                );

                if (answer == JOptionPane.YES_OPTION) {

                    boolean success = hbm.deleteHabit(habit);

                    if (!success) {
                        JOptionPane.showMessageDialog(
                                frame, "습관 삭제에 실패했습니다."
                        );
                        return;
                    }

                    if (completedHabits.remove(habit)) {
                        hbm.subExp(10);
                    }

                    refreshUI();
                }
            });

            row.add(habitLabel, BorderLayout.CENTER);
            row.add(deleteButton, BorderLayout.EAST);

            manageHabitList.add(row);
            manageHabitList.add(Box.createVerticalStrut(8));
        }

        if (!found) {
            manageHabitList.add(new JLabel("등록된 습관이 없어요."));
        }

        manageHabitList.revalidate();
        manageHabitList.repaint();
    }

    private void refreshForest() {
        forestContainer.removeAll();

        Map<String, Integer> completionCounts =
                hbm.getCategoryCompletionCounts();

        for (String category : categories) {

            int habitCount = countByCategory(category);

            int completedCount = 0;

            if (completionCounts.containsKey(category)) {
                completedCount = completionCounts.get(category);
            }

            int treeLevel = hbm.getTreeLevel(completedCount);

            PixelCardPanel card = new PixelCardPanel();
            card.setBackground(Color.WHITE);
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

            JLabel categoryLabel = new JLabel(category);
            categoryLabel.setFont(
                    mainFont.deriveFont(Font.BOLD, 18f)
            );
            categoryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel treeLabel = new JLabel();
            ImageIcon treeIcon = loadTreeImage(treeLevel);

            if (treeIcon != null) {
                treeLabel.setIcon(treeIcon);
            } else {
                treeLabel.setText("나무 이미지 없음");
            }

            treeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel countLabel = new JLabel(
                    "누적 완료 " + completedCount + "회"
            );
            countLabel.setFont(mainFont);
            countLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel habitLabel = new JLabel(
                    "등록된 습관 " + habitCount + "개"
            );
            habitLabel.setFont(mainFont);
            habitLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            card.add(Box.createVerticalGlue());
            card.add(categoryLabel);
            card.add(Box.createVerticalStrut(10));
            card.add(treeLabel);
            card.add(Box.createVerticalStrut(10));
            card.add(countLabel);
            card.add(habitLabel);
            card.add(Box.createVerticalGlue());

            forestContainer.add(card);
        }

        forestContainer.revalidate();
        forestContainer.repaint();
    }

    private ImageIcon loadTreeImage(int level) {

        java.net.URL url = getClass().getResource(
                "/images/tree_" + level + ".png"
        );

        if (url == null) {
            System.out.println("나무 이미지 파일을 찾을 수 없습니다: " + level);
            return null;
        }

        ImageIcon originalIcon = new ImageIcon(url);

        Image image = originalIcon.getImage().getScaledInstance(
                120,
                120,
                Image.SCALE_SMOOTH
        );

        return new ImageIcon(image);
    }

    private void refreshStats() {
        statsContainer.removeAll();

        int totalHabits = hbm.getHabitList().size();
        int todayCompleted = completedHabits.size();

        Map<String, Integer> completionCounts =
                hbm.getCategoryCompletionCounts();

        int totalCompleted = 0;

        for (int count : completionCounts.values()) {
            totalCompleted += count;
        }

        int achievementRate = totalHabits == 0
                ? 0
                : (int) ((double) todayCompleted / totalHabits * 100);

        JPanel summaryPanel = new JPanel(new GridLayout(2, 2, 12, 12));
        summaryPanel.setOpaque(false);

        summaryPanel.add(createStatCard("전체 등록 습관", totalHabits + "개"));
        summaryPanel.add(createStatCard("오늘 완료한 습관", todayCompleted + "개"));
        summaryPanel.add(createStatCard("누적 완료 횟수", totalCompleted + "회"));
        summaryPanel.add(createStatCard("오늘 달성률", achievementRate + "%"));

        summaryPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 230)
        );
        summaryPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        statsContainer.add(summaryPanel);
        statsContainer.add(Box.createVerticalStrut(25));

        JLabel categoryTitle = new JLabel("카테고리별 완료 현황");
        categoryTitle.setFont(mainFont.deriveFont(Font.BOLD, 18f));
        categoryTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        statsContainer.add(categoryTitle);
        statsContainer.add(Box.createVerticalStrut(12));

        int maxCount = 1;

        for (int count : completionCounts.values()) {
            maxCount = Math.max(maxCount, count);
        }

        for (String category : categories) {
            int count = completionCounts.getOrDefault(category, 0);

            JPanel row = new JPanel(new BorderLayout(10, 5));
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(5, 5, 5, 5));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel nameLabel = new JLabel(category);
            nameLabel.setFont(mainFont.deriveFont(Font.BOLD, 14f));
            nameLabel.setPreferredSize(new Dimension(65, 25));

            JProgressBar progressBar = new JProgressBar(0, maxCount);
            progressBar.setValue(count);
            progressBar.setString(count + "회");
            progressBar.setStringPainted(true);
            progressBar.setForeground(primaryGreen);
            progressBar.setBackground(new Color(235, 235, 225));

            row.add(nameLabel, BorderLayout.WEST);
            row.add(progressBar, BorderLayout.CENTER);

            statsContainer.add(row);
        }

        statsContainer.revalidate();
        statsContainer.repaint();
    }

    private JPanel createStatCard(String title, String value) {
        PixelCardPanel card = new PixelCardPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(mainFont.deriveFont(Font.BOLD, 14f));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(mainFont.deriveFont(Font.BOLD, 24f));
        valueLabel.setForeground(darkGreen);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(valueLabel);
        card.add(Box.createVerticalGlue());

        return card;
    }

    private int countByCategory(String category) {
        int count = 0;

        for (Habit habit : hbm.getHabitList()) {
            if (category.equals(habit.getCategory())) {
                count++;
            }
        }

        return count;
    }

    private PixelCardPanel createCard(String title, String description) {
        PixelCardPanel card = new PixelCardPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BorderLayout(8, 8));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(mainFont.deriveFont(Font.BOLD, 16f));

        JLabel descriptionLabel = new JLabel(
                "<html>" + description + "</html>"
        );
        descriptionLabel.setFont(mainFont);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(descriptionLabel, BorderLayout.CENTER);

        return card;
    }

    private void styleButton(JButton button) {
        button.setFont(mainFont.deriveFont(Font.BOLD, 15f));

        button.setBackground(darkGreen);
        button.setForeground(Color.WHITE);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(10, 18, 10, 18)
        );
    }

    public void showUI() {
        frame.setVisible(true);
    }
}

class PixelCardPanel extends JPanel {

    public PixelCardPanel() {
        setOpaque(false);
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(12, 12, 12, 12));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_OFF
        );

        int width = getWidth();
        int height = getHeight();

        g2.setColor(getBackground());
        g2.fillRect(0, 0, width, height);

        g2.setColor(new Color(20, 20, 20));
        g2.setStroke(new BasicStroke(2));
        g2.drawRect(0, 0, width - 1, height - 1);

        g2.dispose();
    }
}