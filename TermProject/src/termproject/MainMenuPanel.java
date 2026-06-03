package termproject;

import javax.swing.*;
import java.awt.*;
import termproject.games.CafeGameFrame;
import termproject.games.ColorFindGameFrame;
import termproject.games.NumberClickGameFrame;
import termproject.games.TagGameFrame;

public class MainMenuPanel extends JPanel {
	private LauncherFrame frame;
	
    private JLabel profileLabel;
    private JLabel nicknameLabel;
    private JButton shopButton;
    private JButton gameButton1;
    private JButton gameButton2;
    private JButton gameButton3;
    private JButton gameButton4;
    private JButton logoutButton;

	
    private static final Color BG_COLOR = new Color(45, 45, 48);
    private static final Color FONT_COLOR = Color.WHITE;
    private static final Color BUTTON_COLOR = new Color(60, 60, 65);
    
    public MainMenuPanel(LauncherFrame frame) {
    	this.frame = frame;
        setBackground(BG_COLOR);
        setLayout(null); 
        
    	initComponents();
    }
    
    private void initComponents() {
        ImageIcon profileIcon = loadIcon("/Images/defaultProfile.png", 50, 50);
        profileLabel = new JLabel(profileIcon);
        profileLabel.setBounds(30, 25, 50, 50);
        add(profileLabel);

        nicknameLabel = new JLabel("Nickname");
        nicknameLabel.setForeground(FONT_COLOR);
        nicknameLabel.setFont(new Font("Arial", Font.BOLD, 18));
        nicknameLabel.setBounds(90, 30, 200, 40);
        add(nicknameLabel);

        shopButton = createButton("상점");
        shopButton.setBounds(650, 30, 100, 40);
        shopButton.addActionListener(e -> frame.showShop());
        add(shopButton);

        ImageIcon gameIcon1 = loadIcon("/Images/CafeGameIcon.png", 150, 150);
        gameButton1 = createIconButton(gameIcon1);
        gameButton1.setBounds(50, 220, 150, 150);
        gameButton1.addActionListener(e -> new CafeGameFrame(frame.currentUser));
        add(gameButton1);
        
        ImageIcon gameIcon2 = loadIcon("/Images/ClickGameIcon.png", 150, 150);
        gameButton2 = createIconButton(gameIcon2);
        gameButton2.setBounds(230, 220, 150, 150);
        gameButton2.addActionListener(e -> new NumberClickGameFrame(frame.currentUser));
        add(gameButton2);
        
        ImageIcon gameIcon3 = loadIcon("/Images/ColorFindIcon.png", 150, 150);
        gameButton3 = createIconButton(gameIcon3);
        gameButton3.setBounds(410, 220, 150, 150);
        gameButton3.addActionListener(e -> new ColorFindGameFrame(frame.currentUser));
        add(gameButton3);
        
        ImageIcon gameIcon4 = loadIcon("/Images/TagGameIcon.png", 150, 150);
        gameButton4 = createIconButton(gameIcon4);
        gameButton4.setBounds(590, 220, 150, 150);
        gameButton4.addActionListener(e -> new TagGameFrame(frame.currentUser));
        add(gameButton4);

        logoutButton = createButton("로그아웃");
        logoutButton.setBounds(330, 520, 140, 25);
        logoutButton.addActionListener(e -> frame.showLogin());
        add(logoutButton);
    	
    }
    
    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(BUTTON_COLOR);
        button.setForeground(FONT_COLOR);
        button.setFont(new Font("Dialog", Font.BOLD, 15));
        return button;
    }
    
    private JButton createIconButton(ImageIcon icon) {
        JButton button = new JButton(icon);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private ImageIcon loadIcon(String path, int width, int height) {
        java.net.URL url = getClass().getResource(path);
        if (url == null) {
            System.out.println("Image not found: " + path);
            return new ImageIcon();
        }

        Image image = new ImageIcon(url).getImage();
        Image resized = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(resized);
    }

    public void refresh() {
        if (frame.currentUser != null) {
            nicknameLabel.setText(frame.currentUser.nickname);
            profileLabel.setIcon(loadIcon(getProfilePath(frame.currentUser.equippedProfile), 50, 50));
        }
    }

    private String getProfilePath(int profileIndex) {
        if (profileIndex == 0) {
            return "/Images/defaultProfile.png";
        }
        return "/Images/Profile" + profileIndex + ".png";
    }
    
}
