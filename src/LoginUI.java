import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginUI {

    private JFrame frame;
    private JTextField idField;
    private JPasswordField passwordField;

    private Font mainFont =
            new Font("맑은 고딕", Font.BOLD, 13);

    public LoginUI() {
        frame = new JFrame("하루숲 - 로그인");
        frame.setSize(380, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(25, 35, 25, 35));
        panel.setBackground(new Color(248, 246, 240));

        JLabel title = new JLabel("하루숲");
        title.setFont(new Font("맑은 고딕", Font.BOLD, 22));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel idLabel = new JLabel("아이디");
        idLabel.setFont(mainFont);
        idLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        idField = new JTextField();
        idField.setMaximumSize(new Dimension(280, 30));

        JLabel pwLabel = new JLabel("비밀번호");
        pwLabel.setFont(mainFont);
        pwLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(280, 30));

        JButton LoginBt = new JButton("로그인");
        LoginBt.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton RegisterBt = new JButton("회원가입");
        RegisterBt.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(20));
        panel.add(idLabel);
        panel.add(idField);
        panel.add(Box.createVerticalStrut(10));
        panel.add(pwLabel);
        panel.add(passwordField);
        panel.add(Box.createVerticalStrut(15));
        panel.add(LoginBt);
        panel.add(Box.createVerticalStrut(5));
        panel.add(RegisterBt);

        frame.add(panel);

        LoginBt.addActionListener(e -> login());
        RegisterBt.addActionListener(e -> openRegisterDialog());

        frame.setVisible(true);
    }

    private void login() {
        String id = idField.getText().trim();
        String pw = new String(passwordField.getPassword());

        String userName = AccountManager.login(id, pw);

        if (userName == null) {
            JOptionPane.showMessageDialog(
                    frame, "아이디 또는 비밀번호를 확인해주세요.");
            return;
        }

        int userId = AccountManager.getUserId(id);

        if (userId == -1) {
            JOptionPane.showMessageDialog(
                    frame, "사용자 정보를 불러오지 못했습니다.");
            return;
        }

        JOptionPane.showMessageDialog(frame, "로그인 성공!");

        frame.dispose();

        HaruForestUI ui = new HaruForestUI(userName, userId);
        ui.showUI();
    }

    private void openRegisterDialog() {
        JDialog dialog = new JDialog(frame, "회원가입", true);
        dialog.setSize(330, 280);
        dialog.setLocationRelativeTo(frame);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(15, 25, 15, 25));

        JTextField newidField = new JTextField();
        JPasswordField newpwField = new JPasswordField();
        JTextField newnameField = new JTextField();

        addField(panel, "아이디", newidField);
        addField(panel, "비밀번호", newpwField);
        addField(panel, "사용자 이름", newnameField);

        JButton submitBtn = new JButton("가입하기");
        submitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalStrut(15));
        panel.add(submitBtn);

        submitBtn.addActionListener(e -> {
            String id = newidField.getText().trim();
            String password =
                    new String(newpwField.getPassword());
            String name = newnameField.getText().trim();

            if (id.isEmpty() || password.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(
                        dialog, "모든 항목을 입력해주세요.");
                return;
            }

            boolean success =
                    AccountManager.register(id, password, name);

            if (!success) {
                JOptionPane.showMessageDialog(
                        dialog, "이미 사용 중인 아이디입니다.");
                return;
            }

            JOptionPane.showMessageDialog(
                    dialog, "회원가입이 완료되었습니다!");
            passwordField.setText("");
            dialog.dispose();
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void addField(
            JPanel panel, String labelText, JComponent field) {

        JLabel label = new JLabel(labelText);
        label.setFont(mainFont);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        field.setMaximumSize(new Dimension(250, 28));

        panel.add(label);
        panel.add(field);
        panel.add(Box.createVerticalStrut(5));
    }

//    public static void main(String[] args) {
//        SwingUtilities.invokeLater(LoginUI::new);
//    }
}