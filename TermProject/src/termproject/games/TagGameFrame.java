package termproject.games;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import termproject.User;

import javax.sound.sampled.*;
import javax.swing.*;

public class TagGameFrame extends JFrame {
    private JLabel avatar;
    private ArrayList<Monster> monsters = new ArrayList<>();
    private Clip bgmClip;
    private User user;

    private final int AVATAR_SPEED = 12;
    private final int MONSTER_SPEED = 3;
    private final int GAME_WIDTH = 600;
    private final int GAME_HEIGHT = 500;
    private final int TOP_LIMIT = 45;

    private int surviveTime = 0;
    private int bestTime = 0;
    private int nextMonsterSpeed = 3;
    
    private Timer timeTimer;
    private Timer monsterTimer;

    public TagGameFrame(User user) {
    	this.user = user;
    	
        setTitle("술래잡기");
        setSize(GAME_WIDTH, GAME_HEIGHT);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);

        showStartScreen();

        setVisible(true);
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                stopTimers();
                stopBGM();
            }
        });
    }

    private void showStartScreen() {
        stopTimers();
        stopBGM();

        JPanel startPanel = new JPanel();
        startPanel.setLayout(null);

        JLabel titleLabel = new JLabel("술래잡기");
        titleLabel.setFont(new Font("Dialog", Font.BOLD, 35));
        titleLabel.setBounds(230, 80, 200, 50);
        startPanel.add(titleLabel);

        JButton startButton = new JButton("시작");
        startButton.setBounds(238, 150, 120, 35);
        startPanel.add(startButton);

        JButton rankingButton = new JButton("최고기록");
        rankingButton.setBounds(238, 200, 120, 35);
        startPanel.add(rankingButton);
        
        JButton ruleButton = new JButton("규칙");
        ruleButton.setBounds(238, 250, 120, 35);
        startPanel.add(ruleButton);
        
        JButton exitButton = new JButton("종료");
        exitButton.setBounds(238, 300, 120, 35);
        startPanel.add(exitButton);

        startButton.addActionListener(e -> showGameScreen());
        rankingButton.addActionListener(e -> showRanking());
        ruleButton.addActionListener(e->showRule());
        exitButton.addActionListener(e -> dispose());

        setContentPane(startPanel);
        revalidate();
        repaint();
        
    }
    
    class Monster {
        JLabel label;
        int speed;

        Monster(JLabel label, int speed) {
            this.label = label;
            this.speed = speed;
        }
    }
    
    private void showGameScreen() {
    	warmupAudio(); 
    	playBGM("run.wav");
        surviveTime = 0;
        nextMonsterSpeed = 3;
        monsters = new ArrayList<>();

        JPanel gamePanel = new JPanel();
        gamePanel.setLayout(null);
        gamePanel.setBackground(Color.WHITE);

        JLabel timeLabel = new JLabel("Time: 0 sec");
        timeLabel.setBounds(460, 10, 120, 30);
        gamePanel.add(timeLabel);

        JLabel monsterCountLabel = new JLabel("몬스터의 수: 1");
        monsterCountLabel.setBounds(350, 10, 100, 30);
        gamePanel.add(monsterCountLabel);

        JButton backButton = new JButton("뒤로");
        backButton.setBounds(10, 10, 90, 30);
        gamePanel.add(backButton);
        
        JSeparator separator = new JSeparator();
        separator.setBounds(0, 45, 600, 1);
        gamePanel.add(separator);
        
        avatar = new JLabel("@");
        avatar.setFont(new Font("Dialog", Font.BOLD, 20));
        avatar.setSize(25, 25);
        avatar.setLocation(285, 230);
        avatar.setForeground(Color.RED);
        gamePanel.add(avatar);

        addMonster(gamePanel, monsterCountLabel);

        backButton.addActionListener(e -> showStartScreen());

        gamePanel.setFocusable(true);
        gamePanel.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                moveAvatar(e.getKeyCode(), gamePanel);
            }
        });

        timeTimer = new Timer(1000, e -> {
            surviveTime++;
            timeLabel.setText("생존 시간: " + surviveTime);

            if (surviveTime % 10 == 0) {
            	playSFX("monster.wav");
                addMonster(gamePanel, monsterCountLabel);
            }
        });

        monsterTimer = new Timer(180, e -> {
            moveMonsters();
            checkGameOver();
            gamePanel.repaint();
        });

        setContentPane(gamePanel);
        revalidate();
        repaint();

        gamePanel.requestFocusInWindow();

        timeTimer.start();
        monsterTimer.start();
    }

    private void addMonster(JPanel gamePanel, JLabel monsterCountLabel) {
        JLabel monsterLabel = new JLabel("M", SwingConstants.CENTER);
        monsterLabel.setFont(new Font("Dialog", Font.BOLD, 20));
        monsterLabel.setSize(30, 30);
        monsterLabel.setForeground(Color.BLUE);

        int x;
        int y;

        do {
            x = (int) (Math.random() * 540);
            y = (int) (Math.random() * 390) + 55;
        } while (Math.abs(x - avatar.getX()) < 180 &&
                 Math.abs(y - avatar.getY()) < 150);

        monsterLabel.setLocation(x, y);

        Monster monster = new Monster(monsterLabel, nextMonsterSpeed);
        monsters.add(monster);

        gamePanel.add(monsterLabel);
        monsterCountLabel.setText("몬스터의 수: " + monsters.size());

        nextMonsterSpeed += 3;

        gamePanel.repaint();
    }

    private void moveAvatar(int keyCode, JPanel gamePanel) {
        int x = avatar.getX();
        int y = avatar.getY();

        switch (keyCode) {
            case KeyEvent.VK_UP:
                y -= AVATAR_SPEED;
                break;
            case KeyEvent.VK_DOWN:
                y += AVATAR_SPEED;
                break;
            case KeyEvent.VK_LEFT:
                x -= AVATAR_SPEED;
                break;
            case KeyEvent.VK_RIGHT:
                x += AVATAR_SPEED;
                break;
            default:
                break;
        }

        x = limit(x, 0, gamePanel.getWidth() - avatar.getWidth());
        y = limit(y, TOP_LIMIT, gamePanel.getHeight() - avatar.getHeight());

        avatar.setLocation(x, y);
        checkGameOver();
    }

    private void moveMonsters() {
        int ax = avatar.getX();
        int ay = avatar.getY();

        for (Monster monster : monsters) {
            JLabel monsterLabel = monster.label;

            int mx = monsterLabel.getX();
            int my = monsterLabel.getY();

            if (ax > mx) {
                mx += monster.speed;
            } else if (ax < mx) {
                mx -= monster.speed;
            }

            if (ay > my) {
                my += monster.speed;
            } else if (ay < my) {
                my -= monster.speed;
            }

            mx = limit(mx, 0, getContentPane().getWidth() - monsterLabel.getWidth());
            my = limit(my, TOP_LIMIT, getContentPane().getHeight() - monsterLabel.getHeight());

            monsterLabel.setLocation(mx, my);
        }
    }

    private int limit(int value, int min, int max) { //밖으로 못 빠져나가게
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    private void checkGameOver() {
        int ax = avatar.getX();
        int ay = avatar.getY();

        for (Monster monster : monsters) {
            JLabel monsterLabel = monster.label;

            int mx = monsterLabel.getX();
            int my = monsterLabel.getY();

            if (Math.abs(ax - mx) < 22 && Math.abs(ay - my) < 22) {
                stopTimers();
                stopBGM();
                playSFX("gameover.wav");
                
                if (surviveTime > user.tagBest) {
                    user.tagBest = surviveTime;
                }

                JOptionPane.showMessageDialog(this,
                        "게임 오버!\n생존시간: " + surviveTime + " 초");
                
                user.coin+=surviveTime/2;
                showStartScreen();
                return;
            }
        }
    }
    private void showRanking() {
        JOptionPane.showMessageDialog(this,
                "최고기록: " + user.tagBest + " 초",
                "Record",
                JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showRule() {
        JOptionPane.showMessageDialog(this,
               "방향키로 @를 움직입니다.\n"
               +"M에게 잡히면 게임이 종료됩니다. \n"
               +"10초마다 점점 더 빨라지는 새로운 술래가 추가됩니다. \n"
               +"최대한 오랫동안 살아남으세요.",
               "Rule"
               ,JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void playSFX(String fileName) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                getClass().getResource("/Sounds/" + fileName));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void playBGM(String fileName) {
        stopBGM();
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                getClass().getResource("/Sounds/" + fileName));
            bgmClip = AudioSystem.getClip();
            bgmClip.open(audio);
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            bgmClip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void stopBGM() {
        if (bgmClip != null) {
            bgmClip.stop();
            bgmClip.close();
        }
    }
    
    private void warmupAudio() {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                getClass().getResource("/Sounds/gameover.wav"));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void stopTimers() {
        if (timeTimer != null) {
            timeTimer.stop();
        }

        if (monsterTimer != null) {
            monsterTimer.stop();
        }
    }
}
