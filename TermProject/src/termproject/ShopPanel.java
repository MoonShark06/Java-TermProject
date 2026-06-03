package termproject;

import javax.swing.*;
import java.awt.*;

public class ShopPanel extends JPanel {
    private LauncherFrame frame;
    private JLabel coinLabel;
    private JButton[] profileButtons = new JButton[8];

    private static final int[] PROFILE_PRICES = { 0, 200, 300, 400, 500, 1000, 2000, 5000 };

    private static final Color BG_COLOR = new Color(45, 45, 48);
    private static final Color PANEL_COLOR = new Color(37, 37, 40);
    private static final Color FONT_COLOR = Color.WHITE;
    private static final Color BUTTON_COLOR = new Color(60, 60, 65);
    private static final Color EQUIPPED_COLOR = new Color(255, 200, 60);
    
    private static final String[] Profile_Description = {
    	    "뉴비의 상징, 기본적인 프로필입니다.",
    	    "짜릿해짐을 느낄 수 있습니다.",
    	    "몸이 끓어오릅니다.",
    	    "마음이 잔잔해집니다.",
    	    "새싹이 자라납니다.",
    	    "1등에게만 주어지는 영광입니다.",
    	    "부의 상징입니다.",
    	    "전설적인 부자만이 이 프로필을 소유할 수 있습니다."
    	};

    public ShopPanel(LauncherFrame frame) {
        this.frame = frame;
        setBackground(BG_COLOR);
        setLayout(null);

        JLabel titleLabel = new JLabel("상점", SwingConstants.CENTER);
        titleLabel.setForeground(FONT_COLOR);
        titleLabel.setFont(new Font("Dialog", Font.BOLD, 28));
        titleLabel.setBounds(300, 25, 200, 45);
        add(titleLabel);

        coinLabel = new JLabel("코인: 0");
        coinLabel.setForeground(FONT_COLOR);
        coinLabel.setFont(new Font("Dialog", Font.BOLD, 18));
        coinLabel.setBounds(620, 30, 150, 35);
        add(coinLabel);

        createProfileItems();

        JButton backButton = createButton("뒤로가기");
        backButton.setBounds(330, 515, 140, 35);
        backButton.addActionListener(e -> frame.showMainMenu());
        add(backButton);
    }

    private void createProfileItems() {
        int startX = 60;
        int startY = 95;
        int gapX = 180;
        int gapY = 195;

        for (int i = 0; i < 8; i++) {
            int row = i / 4;
            int col = i % 4;
            int x = startX + col * gapX;
            int y = startY + row * gapY;

            JPanel itemPanel = new JPanel(null);
            itemPanel.setBackground(PANEL_COLOR);
            itemPanel.setBounds(x, y, 140, 165);
            add(itemPanel);

            JLabel profileImage = new JLabel(loadIcon(getProfilePath(i), 80, 80));
            profileImage.setBounds(30, 12, 80, 80);
            itemPanel.add(profileImage);

            JLabel priceLabel = new JLabel(i == 0 ? "기본 프로필" : PROFILE_PRICES[i] + " coin", SwingConstants.CENTER);
            priceLabel.setForeground(FONT_COLOR);
            priceLabel.setFont(new Font("Dialog", Font.BOLD, 13));
            priceLabel.setBounds(0, 96, 140, 24);
            itemPanel.add(priceLabel);

            JButton profileButton = createButton("");
            profileButton.setBounds(15, 126, 110, 28);
            final int profileIndex = i;
            profileImage.setToolTipText(Profile_Description[i]);
            profileButton.addActionListener(e -> handleProfileButton(profileIndex));
            itemPanel.add(profileButton);

            profileButtons[i] = profileButton;
        }
    }

    private void handleProfileButton(int profileIndex) {
        User user = frame.currentUser;
        if (user == null) {
            return;
        }

        if (!user.ownedProfiles[profileIndex]) {
            int price = PROFILE_PRICES[profileIndex];
            if (user.coin < price) {
                JOptionPane.showMessageDialog(this,
                    "코인이 부족합니다.",
                    "구매 실패",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            user.coin -= price;
            user.ownedProfiles[profileIndex] = true;
            refresh();
            return;
        }

        user.equippedProfile = profileIndex;
        refresh();
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(BUTTON_COLOR);
        button.setForeground(FONT_COLOR);
        button.setFont(new Font("Dialog", Font.BOLD, 12));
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

    private String getProfilePath(int profileIndex) {
        if (profileIndex == 0) {
            return "/Images/defaultProfile.png";
        }
        return "/Images/Profile" + profileIndex + ".png";
    }

    public void refresh() {
        User user = frame.currentUser;
        if (user == null) {
            return;
        }

        coinLabel.setText("코인: " + user.coin);

        for (int i = 0; i < profileButtons.length; i++) {
            JButton button = profileButtons[i];
            button.setEnabled(true);
            button.setBackground(BUTTON_COLOR);
            button.setForeground(FONT_COLOR);

            if (user.equippedProfile == i) {
                button.setText("장착중");
                button.setEnabled(false);
                button.setBackground(EQUIPPED_COLOR);
                button.setForeground(new Color(30, 30, 30));
            } else if (user.ownedProfiles[i]) {
                button.setText("장착하기");
            } else {
                button.setText("구매");
            }
        }
    }
}
