package termproject.games;


import javax.sound.sampled.*;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import termproject.User;


public class NumberClickGameFrame extends JFrame {
    private JLabel[] gameLabels = new JLabel[10];
    private User user;
    
    private int nextPressed = 0;
    private int score = 0;
    private int timeLeft = 60;

    private Timer timeTimer;

    private JLabel timeLabel;
    private JLabel scoreLabel;

    public NumberClickGameFrame(User user) {
    	this.user = user;
    	
        setTitle("숫자 클릭 게임");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);

        showStartScreen();

        setVisible(true);
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                stopTimer();
            }
        });
    }

    private void showStartScreen() {
        stopTimer();
        warmupAudio(); 
        JPanel startPanel = new JPanel();
        startPanel.setLayout(null);

        JLabel titleLabel = new JLabel("숫자 클릭 게임", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Dialog", Font.BOLD, 24));
        titleLabel.setBounds(120, 60, 260, 40);
        startPanel.add(titleLabel);

        JButton startButton = new JButton("시작");
        startButton.setBounds(190, 140, 120, 35);
        startPanel.add(startButton);

        JButton ruleButton = new JButton("규칙");
        ruleButton.setBounds(190, 190, 120, 35);
        startPanel.add(ruleButton);

        JButton rankingButton = new JButton("최고기록");
        rankingButton.setBounds(190, 240, 120, 35);
        startPanel.add(rankingButton);

        JButton exitButton = new JButton("나가기");
        exitButton.setBounds(190, 290, 120, 35);
        startPanel.add(exitButton);

        startButton.addActionListener(e -> showGameScreen());
        ruleButton.addActionListener(e -> showRule());
        rankingButton.addActionListener(e -> showRanking());
        exitButton.addActionListener(e -> dispose());

        setContentPane(startPanel);
        revalidate();
        repaint();
        
    }

    private void showGameScreen() {
        stopTimer();

        nextPressed = 0;
        score = 0;
        timeLeft = 60;

        JPanel gamePanel = new JPanel();
        gamePanel.setLayout(null);
        gamePanel.setBackground(Color.WHITE);

        JButton backButton = new JButton("뒤로");
        backButton.setBounds(10, 10, 90, 30);
        gamePanel.add(backButton);

        timeLabel = new JLabel("남은 시간: " + timeLeft);
        timeLabel.setBounds(185, 10, 120, 30);
        gamePanel.add(timeLabel);

        scoreLabel = new JLabel("점수: 0");
        scoreLabel.setBounds(370, 10, 100, 30);
        gamePanel.add(scoreLabel);

        JSeparator separator = new JSeparator();
        separator.setBounds(0, 45, 500, 1);
        gamePanel.add(separator);

        createLabels(gamePanel);

        backButton.addActionListener(e -> showStartScreen());

        setContentPane(gamePanel);
        revalidate();
        repaint();

        configure();
        startTimer();
    }

    private void createLabels(JPanel gamePanel) {
        for (int i = 0; i < gameLabels.length; i++) {
            gameLabels[i] = new JLabel("", SwingConstants.CENTER);
            gameLabels[i].setFont(new Font("Dialog", Font.BOLD, 16));
            gameLabels[i].setForeground(Color.MAGENTA);
            gameLabels[i].setSize(35, 25);
            gamePanel.add(gameLabels[i]);

            gameLabels[i].addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    JLabel label = (JLabel) e.getSource();

                    if (Integer.parseInt(label.getText()) == nextPressed) {
                        nextPressed++;
                        playSFX("click.wav");
                        score++;
                        scoreLabel.setText("점수: " + score);
                        label.setVisible(false);

                        if (nextPressed % 10 == 0) {
                            configure();
                        }
                    }
                }
            });
        }
    }

    private void configure() {
        Container c = getContentPane();
        int startNumber = nextPressed;

        for (int i = 0; i < gameLabels.length; i++) {
            gameLabels[i].setText(Integer.toString(startNumber + i));
            gameLabels[i].setSize(35, 25);

            int xBound = c.getWidth() - gameLabels[i].getWidth();
            int yBound = c.getHeight() - gameLabels[i].getHeight() - 55;

            int x = (int) (Math.random() * xBound);
            int y = (int) (Math.random() * yBound) + 55;

            gameLabels[i].setLocation(x, y);
            gameLabels[i].setVisible(true);
        }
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
    
    private void warmupAudio() {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                getClass().getResource("/Sounds/gameover.wav")); // 아무 wav나
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startTimer() {
        timeTimer = new Timer(1000, e -> {
            timeLeft--;
            timeLabel.setText("남은 시간: " + timeLeft);

            if (timeLeft <= 0) {
                stopTimer();
                user.coin+=(int)(score*0.75);
                
                if (score > user.numberClickBest) {
                    user.numberClickBest = score;
                }

                JOptionPane.showMessageDialog(this,
                        "게임 오버!\n점수: " + score,
                        "Result",
                        JOptionPane.INFORMATION_MESSAGE);

                showStartScreen();
            }
        });

        timeTimer.start();
    }

    private void showRule() {
        JOptionPane.showMessageDialog(this,
                "작은 숫자부터 큰 숫자까지 차례대로 클릭해야합니다.\n"
              + "시간제한은 60초입니다.\n"
              + "최대한 많은 숫자를 클릭해보세요.",
                "Rule",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showRanking() {
        JOptionPane.showMessageDialog(this,
                "Best Score: " + user.numberClickBest,
                "Record",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void stopTimer() {
        if (timeTimer != null) {
            timeTimer.stop();
        }
    }
}
