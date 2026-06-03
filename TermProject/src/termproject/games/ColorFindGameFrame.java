package termproject.games;

import termproject.User;
import javax.swing.*;
import javax.sound.sampled.*;

import java.awt.*;
import java.awt.event.*;

public class ColorFindGameFrame extends JFrame {

    private int stage = 1;
    private int answerIdx = -1;
    private int timeLeft = 20;
    private Timer gameTimer;
    private User user;

    private JLabel stageLabel;
    private JLabel timerLabel;
    private JPanel gridPanel;
    private JProgressBar timerBar;
    private Clip bgmClip;

    public ColorFindGameFrame(User user) {
    	this.user = user;
        setTitle("다른 색 찾기");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);

        showStartScreen();
        setVisible(true);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopTimer();
                stopBGM();
            }
        });
    }


    private void showStartScreen() {
        stopTimer();
        stopBGM();
        warmupAudio();
        
        JPanel p = new JPanel(null);

        JLabel title = new JLabel("다른 색 찾기", SwingConstants.CENTER);
        title.setFont(new Font("Dialog", Font.BOLD, 26));
        title.setBounds(140, 80, 200, 40);
        p.add(title);

        JButton btnStart = makeBtn("시작", 180, 150);
        JButton btnRule = makeBtn("규칙", 180, 200);
        JButton btnBest = makeBtn("최고기록", 180, 250);
        JButton btnExit = makeBtn("종료", 180, 300);

        p.add(btnStart); p.add(btnRule); 
        p.add(btnBest); p.add(btnExit);

        btnStart.addActionListener(e -> startGame());
        btnRule .addActionListener(e -> showRule());
        btnBest .addActionListener(e -> showBest());
        btnExit .addActionListener(e -> dispose());

        setContentPane(p);
        revalidate(); 
        repaint();
    }

    private JButton makeBtn(String text, int x, int y) {
        JButton b = new JButton(text);
        b.setBounds(x, y, 120, 35);
        return b;
    }

    private void showRule() {
        JOptionPane.showMessageDialog(this,
            "버튼 중에서 색이 다른 하나를 찾아 클릭하세요.\n"
          + "단계가 올라갈수록 버튼 개수가 많아집니다.\n"
          + "총 10단계고 각 단계마다 20초 시간 제한이 있습니다.\n",
            "Rule", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showBest() {
        JOptionPane.showMessageDialog(this,
            "최고기록: " + user.colorFindBest + "단계",
            "Record", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showGameScreen() {
        JPanel root = new JPanel(new BorderLayout(0, 6));
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new BorderLayout());
        JButton back = new JButton("뒤로가기");
        back.addActionListener(e -> { 
        	stopTimer(); 
        	showStartScreen();
        	stopBGM();
        });
        stageLabel = new JLabel("1 / 10", SwingConstants.CENTER);
        stageLabel.setFont(new Font("Dialog", Font.BOLD, 14));
        timerLabel = new JLabel("20초", SwingConstants.RIGHT);
        top.add(back,        BorderLayout.WEST);
        top.add(stageLabel,  BorderLayout.CENTER);
        top.add(timerLabel,  BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        timerBar = new JProgressBar(0, 20);
        timerBar.setValue(20);
        timerBar.setForeground(new Color(0x378ADD));
        timerBar.setPreferredSize(new Dimension(0, 8));
        timerBar.setBorderPainted(false);
        
        gridPanel = new JPanel();
        
        root.add(gridPanel, BorderLayout.CENTER);
        root.add(timerBar, BorderLayout.SOUTH);

        setContentPane(root);
        revalidate(); repaint();
    }

    private void startGame() {
        stage = 1;
        showGameScreen();
        loadStage();
        playBGM();
    }

    private void loadStage() {
        stopTimer();
        stageLabel.setText(stage + " / 10");

        int n = stage+1;          
        int total = n * n;

        int r = 30 + (int)(Math.random() * 196);
        int g = 30 + (int)(Math.random() * 196);
        int b = 30 + (int)(Math.random() * 196);
        Color base = new Color(r, g, b);
        int gap = Math.max(2, 20 - stage);
        
        int ch = (int)(Math.random() * 3);
        Color diff = new Color(
        	    ch == 0 ? Math.min(255, r + gap) : r,
        	    ch == 1 ? Math.min(255, g + gap) : g,
        	    ch == 2 ? Math.min(255, b + gap) : b
        	);

        answerIdx = (int)(Math.random() * total);

        int btnSize = Math.max(22, (530 / n) - 4);

        gridPanel.removeAll();
        gridPanel.setLayout(new GridLayout(n, n, 3, 3));

        for (int i = 0; i < total; i++) {
            final int idx = i;
            JButton btn = new JButton();
            btn.setBackground(i == answerIdx ? diff : base);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setPreferredSize(new Dimension(btnSize, btnSize));
            btn.addActionListener(e -> onBtnClick(idx));
            gridPanel.add(btn);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
        getContentPane().revalidate();
        getContentPane().repaint();

        startTimer();
    }

    private void onBtnClick(int idx) {
    	playSFX("click2.wav");
        if (idx == answerIdx) {
            stopTimer();
            if (stage > user.colorFindBest) user.colorFindBest = stage;
            if (stage >= 10) {
            	user.coin+=50;
            	stopBGM();
                JOptionPane.showMessageDialog(this,
                    "클리어!",
                    "Clear!", JOptionPane.INFORMATION_MESSAGE);
                showStartScreen();
            } else {
                stage++;
                loadStage();
            }
        }
    }

    private void startTimer() {
        timeLeft = 20;
        updateTimerUI();

        gameTimer = new Timer(1000, e -> {
            timeLeft--;
            updateTimerUI();
            if (timeLeft <= 0) {
                stopTimer();
                user.coin +=(stage-1) * 4;
                if (stage - 1 > user.colorFindBest) user.colorFindBest = stage - 1;
                stopBGM();
                JOptionPane.showMessageDialog(this,
                    stage + "단계에서 시간 초과!",
                    "게임 오버", JOptionPane.INFORMATION_MESSAGE);
                showStartScreen();
            }
        });
        gameTimer.start();
    }

    private void updateTimerUI() {
        timerLabel.setText(timeLeft + "초");
        timerBar.setValue(timeLeft);
        timerBar.setForeground(timeLeft > 5
            ? new Color(0x378ADD)
            : new Color(0xE24B4A));
    }

    private void stopTimer() {
        if (gameTimer != null) {
            gameTimer.stop();
            gameTimer = null;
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
    
    private void playBGM() {
        stopBGM();
        
        try {
        	AudioInputStream audio =
        		    AudioSystem.getAudioInputStream(
        		        getClass().getResource("/Sounds/colorTheme.wav"));

            bgmClip = AudioSystem.getClip();
            bgmClip.open(audio);

            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            bgmClip.start();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void stopBGM() {
        if (bgmClip != null) {
            bgmClip.stop();
            bgmClip.close();
        }
    }
}