package termproject;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class LoginPanel extends JPanel {

    private LauncherFrame frame;

    //유저 정보
    static ArrayList<User> userDB = new ArrayList<>();

    // ui
    private JTextField idField;
    private JPasswordField pwField;

    // 
    private static final Color BG_COLOR     = new Color(45, 45, 48);
    private static final Color PANEL_COLOR  = new Color(37, 37, 40);
    private static final Color INPUT_COLOR  = new Color(30, 30, 33);
    private static final Color BTN_COLOR    = new Color(60, 60, 65);
    private static final Color BTN_HOVER    = new Color(80, 80, 88);
    private static final Color ACCENT_COLOR = new Color(255, 200, 60);  
    private static final Color TEXT_COLOR   = Color.WHITE;
    private static final Color HINT_COLOR   = new Color(160, 160, 165);

    public LoginPanel(LauncherFrame frame) {
        this.frame = frame;
        setBackground(BG_COLOR);
        setLayout(new GridBagLayout()); 


        JPanel card = new JPanel();
        card.setBackground(PANEL_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 75), 1),
            BorderFactory.createEmptyBorder(40, 50, 40, 50)
        ));
        card.setPreferredSize(new Dimension(500, 420));

        // 타이틀
        JLabel title = new JLabel("게임런쳐");
        title.setFont(new Font("Dialog", Font.BOLD, 22));
        title.setForeground(ACCENT_COLOR);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        //아이디 입력
        idField = createTextField("아이디");

        //비밀번호 입력
        pwField = new JPasswordField();
        stylePasswordField(pwField, "비밀번호");

        //로그인 버튼
        JButton loginBtn = createMainButton("로그인");
        loginBtn.addActionListener(e -> tryLogin());

        //하단 버튼
        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        linkPanel.setBackground(PANEL_COLOR);

        JButton registerBtn = createLinkButton("회원가입");
        JButton findBtn     = createLinkButton("아이디/비밀번호 찾기");
        JButton exitBtn     = createLinkButton("종료");

        registerBtn.addActionListener(e -> showRegisterDialog());
        findBtn.addActionListener(e -> showFindDialog());
        exitBtn.addActionListener(e -> System.exit(0));

        linkPanel.add(registerBtn);
        linkPanel.add(new JLabel("|") {{ setForeground(HINT_COLOR); }});
        linkPanel.add(findBtn);
        linkPanel.add(new JLabel("|") {{ setForeground(HINT_COLOR); }});
        linkPanel.add(exitBtn);

        card.add(title);
        card.add(Box.createVerticalStrut(20));
        card.add(idField);
        card.add(Box.createVerticalStrut(10));
        card.add(pwField);
        card.add(Box.createVerticalStrut(20));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(20));
        card.add(linkPanel);

        add(card);
    }

    private void tryLogin() {
        String id = idField.getText().trim();
        String pw = new String(pwField.getPassword()).trim();

        if (id.isEmpty() || pw.isEmpty()) {
            showError("아이디와 비밀번호를 입력해주세요.");
            return;
        }

        for (User user : userDB) {
            if (user.id.equals(id) && user.password.equals(pw)) {
                pwField.setText("");
                frame.showMainMenu(user);
                return;
            }
        }

        showError("아이디 또는 비밀번호가 올바르지 않습니다.");
        pwField.setText("");
    }

    private void showRegisterDialog() {
        JDialog dialog = createDialog("회원가입", 320, 300);

        JTextField nicknameF = createDialogField("닉네임");
        JTextField idF = createDialogField("아이디");
        JPasswordField pwF = new JPasswordField();
        styleDialogPasswordField(pwF, "비밀번호");

        JButton confirmBtn = createMainButton("가입하기");
        confirmBtn.addActionListener(e -> {
            String nickname = nicknameF.getText().trim();
            String newId = idF.getText().trim();
            String newPw = new String(pwF.getPassword()).trim();

            if (nickname.isEmpty() || newId.isEmpty() || newPw.isEmpty()) {
                showError("모든 항목을 입력해주세요."); return;
            }
            for (User u : userDB) {
                if (u.id.equals(newId)) {
                    showError("이미 사용중인 아이디입니다."); return;
                }
                if (u.nickname.equals(nickname)) {
                    showError("이미 사용중인 닉네임입니다."); return;
                }
            }
            userDB.add(new User(newId, newPw, nickname));
            JOptionPane.showMessageDialog(dialog, "회원가입이 완료되었습니다!");
            dialog.dispose();
        });

        JPanel p = buildDialogPanel(new JComponent[]{nicknameF, idF, pwF}, confirmBtn);
        dialog.add(p);
        dialog.setVisible(true);
    }

    //아이디/비밀번호 찾기 

    private void showFindDialog() {
        JDialog dialog = createDialog("아이디/비밀번호 찾기", 320, 220);

        JTextField nicknameF = createDialogField("닉네임을 입력하세요");
        JLabel resultLabel   = new JLabel(" ");
        resultLabel.setForeground(ACCENT_COLOR);
        resultLabel.setFont(new Font("Dialog", Font.PLAIN, 12));
        resultLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton findBtn = createMainButton("찾기");
        findBtn.addActionListener(e -> {
            String nickname = nicknameF.getText().trim();
            for (User u : userDB) {
                if (u.nickname.equals(nickname)) {
                    resultLabel.setText("아이디: " + u.id + "  |  비밀번호: " + u.password);
                    return;
                }
            }
            resultLabel.setText("해당 닉네임의 계정을 찾을 수 없습니다.");
        });

        JPanel p = buildDialogPanel(new JComponent[]{nicknameF}, findBtn);
        p.add(Box.createVerticalStrut(10));
        p.add(resultLabel);
        dialog.add(p);
        dialog.setVisible(true);
    }

    private JTextField createTextField(String placeholder) {
        JTextField f = new JTextField();
        styleTextField(f, placeholder);
        return f;
    }

    private void styleTextField(JTextField f, String placeholder) {
        f.setBackground(INPUT_COLOR);
        f.setForeground(HINT_COLOR);
        f.setCaretColor(TEXT_COLOR);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 75), 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        f.setFont(new Font("Dialog", Font.PLAIN, 14));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        f.setText(placeholder);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(placeholder)) {
                    f.setText("");
                    f.setForeground(TEXT_COLOR);
                }
            }
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) {
                    f.setText(placeholder);
                    f.setForeground(HINT_COLOR);
                }
            }
        });
    }
    
    //비번 로그인 메서ㅓ드
    private void stylePasswordField(JPasswordField f, String placeholder) {
        f.setBackground(INPUT_COLOR);
        f.setForeground(HINT_COLOR);
        f.setCaretColor(TEXT_COLOR);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 75), 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        f.setFont(new Font("Dialog", Font.PLAIN, 14));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        f.setEchoChar((char) 0);   
        f.setText(placeholder);

        f.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {
                if (String.valueOf(f.getPassword()).equals(placeholder)) {
                    f.setText("");
                    f.setEchoChar('●'); 
                    f.setForeground(TEXT_COLOR);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (f.getPassword().length == 0) {
                    f.setEchoChar((char) 0); 
                    f.setText(placeholder);
                    f.setForeground(HINT_COLOR);
                }
            }
        });
    }
    
    //비번 회원가입 메서드
    private void styleDialogPasswordField(JPasswordField f, String placeholder) {
        f.setBackground(INPUT_COLOR);
        f.setForeground(HINT_COLOR);
        f.setCaretColor(TEXT_COLOR);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 75), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        f.setFont(new Font("Dialog", Font.PLAIN, 13));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        f.setEchoChar((char)0);
        f.setText(placeholder);

        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (String.valueOf(f.getPassword()).equals(placeholder)) {
                    f.setText("");
                    f.setEchoChar('●');
                    f.setForeground(TEXT_COLOR);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (f.getPassword().length == 0) {
                    f.setEchoChar((char)0);
                    f.setText(placeholder);
                    f.setForeground(HINT_COLOR);
                }
            }
        });
    }

    private JButton createMainButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT_COLOR);
        btn.setForeground(new Color(30, 30, 30));
        btn.setFont(new Font("Dialog", Font.BOLD, 14));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(ACCENT_COLOR.brighter()); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(ACCENT_COLOR); }
        });
        return btn;
    }

    private JButton createLinkButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(PANEL_COLOR);
        btn.setForeground(HINT_COLOR);
        btn.setFont(new Font("Dialog", Font.PLAIN, 10));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setForeground(TEXT_COLOR); }
            public void mouseExited(MouseEvent e)  { btn.setForeground(HINT_COLOR); }
        });
        return btn;
    }

    private JDialog createDialog(String title, int w, int h) {
        JDialog d = new JDialog(frame, title, true);
        d.setSize(w, h);
        d.setLocationRelativeTo(frame);
        d.setResizable(false);
        d.getContentPane().setBackground(PANEL_COLOR);
        return d;
    }

    private JTextField createDialogField(String placeholder) {
        JTextField f = new JTextField();
        styleDialogField(f, placeholder);
        return f;
    }

    private void styleDialogField(JTextField f, String placeholder) {
        f.setBackground(INPUT_COLOR);
        f.setForeground(HINT_COLOR);
        f.setCaretColor(TEXT_COLOR);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 75), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        f.setFont(new Font("Dialog", Font.PLAIN, 13));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setText(placeholder);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(placeholder)) { f.setText(""); f.setForeground(TEXT_COLOR); }
            }
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) { f.setText(placeholder); f.setForeground(HINT_COLOR); }
            }
        });
    }

    private JPanel buildDialogPanel(JComponent[] fields, JButton btn) {
        JPanel p = new JPanel();
        p.setBackground(PANEL_COLOR);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        for (JComponent f : fields) {
            p.add(f);
            p.add(Box.createVerticalStrut(10));
        }
        p.add(Box.createVerticalStrut(5));
        p.add(btn);
        return p;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(frame, msg, "오류", JOptionPane.ERROR_MESSAGE);
    }
}
