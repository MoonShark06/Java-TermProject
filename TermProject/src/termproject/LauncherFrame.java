package termproject;

import java.awt.event.*;
import java.awt.*;
import javax.swing.*;

public class LauncherFrame extends JFrame {
    CardLayout cardLayout;
    JPanel container;

    LoginPanel loginPanel;
    MainMenuPanel mainMenuPanel;
    ShopPanel shopPanel;
    
    public User currentUser;

    private static final String LOGIN    = "login";
    private static final String MAINMENU = "main"; 
    private static final String SHOP     = "shop";

    public LauncherFrame() {  
        setTitle("Game Launcher");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        loginPanel    = new LoginPanel(this);
        mainMenuPanel = new MainMenuPanel(this);
        shopPanel     = new ShopPanel(this);

        container.add(loginPanel,    LOGIN);
        container.add(mainMenuPanel, MAINMENU);
        container.add(shopPanel,     SHOP);

        add(container);
        showLogin();
        setVisible(true);
    }

    public void showLogin() {
        currentUser = null;
        cardLayout.show(container, LOGIN);
    }

    public void showMainMenu(User user) {
        this.currentUser = user;
        mainMenuPanel.refresh();
        cardLayout.show(container, MAINMENU);
    }

    public void showMainMenu() {
        mainMenuPanel.refresh();
        cardLayout.show(container, MAINMENU);
    }

    public void refreshMainMenu() {
        mainMenuPanel.refresh();
    }

    public void showShop() {
    	shopPanel.refresh();
        cardLayout.show(container, SHOP);
    }

}
