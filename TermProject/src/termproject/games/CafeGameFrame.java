package termproject.games;

import termproject.User;
import java.awt.BorderLayout;

import javax.sound.sampled.*;

import java.awt.*;
import java.util.ArrayList;

import javax.swing.*;
import javax.swing.event.*;

public class CafeGameFrame extends JFrame {
    private int bestMoney = 0;
    private CafeGamePanel cafeGamePanel;
    private Clip bgmClip;
    private User user;
    
    public CafeGameFrame(User user) { //게임 프레임
    	this.user = user;
    	
        setTitle("카페 게임");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(720, 580);
        setResizable(false);
        setLocationRelativeTo(null);

        showStartScreen();

        setVisible(true);
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                stopGameTimer();
                stopBGM();
            }
        });
        
        
    }

    private void showStartScreen() { //처음화면
        stopGameTimer();
        stopBGM();
        
        JPanel startPanel = new JPanel();
        startPanel.setLayout(null);

        JLabel titleLabel = new JLabel("카페 게임", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Dialog", Font.BOLD, 26));
        titleLabel.setBounds(260, 70, 200, 40);
        startPanel.add(titleLabel);

        JButton startButton = new JButton("게임 시작");
        startButton.setBounds(300, 160, 120, 35);
        startPanel.add(startButton);

        JButton ruleButton = new JButton("룰");
        ruleButton.setBounds(300, 210, 120, 35);
        startPanel.add(ruleButton);

        JButton rankingButton = new JButton("랭킹");
        rankingButton.setBounds(300, 260, 120, 35);
        startPanel.add(rankingButton);

        JButton exitButton = new JButton("종료");
        exitButton.setBounds(300, 310, 120, 35);
        startPanel.add(exitButton);

        startButton.addActionListener(e -> showGameScreen());
        ruleButton.addActionListener(e -> showRule());
        rankingButton.addActionListener(e -> showRanking());
        exitButton.addActionListener(e -> dispose());

        setContentPane(startPanel);
        revalidate();
        repaint();
        
    }

    private void showGameScreen() { //게임실행
        stopGameTimer();
        warmupAudio(); 
        cafeGamePanel = new CafeGamePanel();
        setContentPane(cafeGamePanel);
        revalidate();
        repaint();
        cafeGamePanel.startGame();
    }

    private void showRule() { //규칙
        JOptionPane.showMessageDialog(this,
                "2분 동안 손님의 주문에 맞게 음료를 제조합니다.\n"
              + "재료를 누른 뒤 제조 버튼을 누르면 현재 컵의 음료가 표시됩니다.\n"
              + "제공하기를 눌렀을 때 주문과 맞으면 돈을 얻습니다.\n"
              + "빨대를 넣으면 음료 가격에 500원이 추가됩니다.",
                "룰",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showRanking() {
        JOptionPane.showMessageDialog(this,
                "최고 기록: " + user.cafeBest + "원",
                "랭킹",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void stopGameTimer() { //타이머
        if (cafeGamePanel != null) {
            cafeGamePanel.stopTimer();
        }
    }

    class CafeGamePanel extends JPanel { //게임패널
        private final int CUP = 0;
        private final int COFFEE = 1;
        private final int WATER = 2;
        private final int MILK = 3;
        private final int VANILLA_SYRUP = 4;
        private final int CHOCOLATE = 5;
        private final int ICE = 6;
        private final int STRAW = 7;

        private String[] resourceNames = {
                "컵", "커피", "물", "우유", "바닐라시럽", "초코", "얼음", "빨대"
        };

        private JProgressBar[] resources = new JProgressBar[8];
        private ArrayList<String> currentIngredients = new ArrayList<>();
        private ArrayList<Order> orders = new ArrayList<>();

        private JLabel timeLabel = new JLabel("남은 시간: 120초");
        private JLabel moneyLabel = new JLabel("돈: 0원");
        private JLabel orderLabel = new JLabel("주문: ");
        private JTextArea recipeArea = new JTextArea();
        private JTextArea currentCupArea = new JTextArea();

        private int timeLeft = 120;
        private int money = 0;
        private int currentOrderMoney = 0;
        private Timer gameTimer;
        private Timer orderTimer;
        private String madeDrink = null;
        private boolean madeWithStraw = false;
        private int orderTimeLeft = 0;
        private Timer orderCountTimer;

        public CafeGamePanel() {
            setLayout(new BorderLayout());
            add(new TopPanel(), BorderLayout.NORTH);
            add(new CenterPanel(), BorderLayout.CENTER);
            add(new ButtonPanel(), BorderLayout.SOUTH);
        }
        

        private void startGame() {
            timeLeft = 150;
            money = 0;
            currentOrderMoney = 0;
            madeDrink = null;
            madeWithStraw = false;
            moneyLabel.setText("돈: 0원");
            timeLabel.setText("남은 시간: 150초");
            resetResources();
            clearCup();
            makeNewOrders();
            playBGM();

            
            gameTimer = new Timer(1000, e -> {
                timeLeft--;
                timeLabel.setText("남은 시간: " + timeLeft + "초");
                
                if (timeLeft <= 0) {
                	stopBGM();
                    stopTimer();
                    stopOrderTimer();
                    
                    user.coin += money / 2000;
                    
                    if (money > user.cafeBest) {
                        user.cafeBest = money;
                    }

                    JOptionPane.showMessageDialog(CafeGameFrame.this,
                            "영업 종료!\n번 돈: " + money + "원",
                            "게임 종료",
                            JOptionPane.INFORMATION_MESSAGE);

                    showStartScreen();
                }
            });

            gameTimer.start();
        }

        class TopPanel extends JPanel {
            public TopPanel() {
                setLayout(null);
                setBackground(Color.DARK_GRAY);
                setPreferredSize(new java.awt.Dimension(720, 70));

                JLabel titleLabel = new JLabel("카페 게임");
                titleLabel.setFont(new Font("Dialog", Font.BOLD, 22));
                titleLabel.setForeground(Color.WHITE);
                titleLabel.setBounds(20, 15, 120, 35);
                add(titleLabel);

                timeLabel.setForeground(Color.WHITE);
                timeLabel.setBounds(260, 20, 140, 30);
                add(timeLabel);

                moneyLabel.setForeground(Color.WHITE);
                moneyLabel.setBounds(440, 20, 120, 30);
                add(moneyLabel);

                JButton backButton = new JButton("뒤로가기");
                backButton.setBounds(590, 18, 100, 30);
                add(backButton);

                backButton.addActionListener(e -> showStartScreen());
            }
        }

        class CenterPanel extends JPanel {
            public CenterPanel() {
                setLayout(null);

                orderLabel.setFont(new Font("Dialog", Font.BOLD, 15));
                orderLabel.setBounds(20, 15, 660, 30);
                add(orderLabel);

                JLabel resourceTitle = new JLabel("재료");
                resourceTitle.setFont(new Font("Dialog", Font.BOLD, 15));
                resourceTitle.setBounds(20, 55, 80, 25);
                add(resourceTitle);

                for (int i = 0; i < resources.length; i++) {
                    int row = i / 4;
                    int col = i % 4;
                    int x = 20 + 85 * col;
                    int y = 85 + 95 * row;

                    resources[i] = new JProgressBar(0, 10);
                    resources[i].setValue(10);
                    resources[i].setStringPainted(true);
                    resources[i].setBounds(x, y, 70, 60);
                    add(resources[i]);

                    JLabel text = new JLabel(resourceNames[i], JLabel.CENTER);
                    text.setBounds(x, y + 60, 70, 25);
                    add(text);
                }

                recipeArea.setEditable(false);
                recipeArea.setText(
                        "레시피\n"
                      + "아메리카노(2000): 컵 + 커피 + 물\n"
                      + "라떼(3000): 컵 + 커피 + 우유\n"
                      + "바닐라라떼(3500): 컵 + 커피 + 우유 + 바닐라시럽\n"
                      + "초코라떼(3500): 컵 + 우유 + 초코\n"
                      + "얼음 있음: 아이스 / 얼음 없음: 핫\n"
                      + "빨대 있음: +500원");
                JScrollPane recipeScroll = new JScrollPane(recipeArea);
                recipeScroll.setBounds(380, 85, 300, 165);
                add(recipeScroll);

                currentCupArea.setEditable(false);
                currentCupArea.setFont(new Font("Dialog", Font.PLAIN, 13));
                currentCupArea.setLineWrap(true);
                currentCupArea.setText("현재 컵:\n비어 있음");
                JScrollPane cupScroll = new JScrollPane(currentCupArea);
                cupScroll.setBounds(20, 280, 660, 120);
                add(cupScroll);
            }
        }

        class ButtonPanel extends JPanel {
            public ButtonPanel() {
                setLayout(new GridLayout(3, 4, 5, 5));

                addIngredientButton("컵", CUP);
                addIngredientButton("커피", COFFEE);
                addIngredientButton("물", WATER);
                addIngredientButton("우유", MILK);
                addIngredientButton("바닐라시럽", VANILLA_SYRUP);
                addIngredientButton("초코", CHOCOLATE);
                addIngredientButton("얼음", ICE);
                addIngredientButton("빨대", STRAW);

                JButton makeButton = new JButton("제조");
                add(makeButton);
                makeButton.addActionListener(e -> makeDrink());

                JButton serveButton = new JButton("제공하기");
                add(serveButton);
                serveButton.addActionListener(e -> serveDrink());

                JButton clearButton = new JButton("버리기");
                add(clearButton);
                clearButton.addActionListener(e -> clearCup());

                JButton refillButton = new JButton("재료주문");
                add(refillButton);
                refillButton.addActionListener(e -> {
                    resetResources();
                    orderLabel.setText("재료가 모두 채워졌습니다.");
                });
            }

            private void addIngredientButton(String name, int resourceIndex) {
                JButton button = new JButton(name);
                add(button);
                button.addActionListener(e -> { 
                	playSFX("pop.wav");
                	addIngredient(name, resourceIndex);
                });
            }
        }

        private void addIngredient(String name, int resourceIndex) {
            if (resources[resourceIndex].getValue() == 0) {
                orderLabel.setText(" 재료가 부족합니다. 재료주문을 눌러주세요.");
                return;
            }

            resources[resourceIndex].setValue(resources[resourceIndex].getValue() - 1);
            currentIngredients.add(name);
            madeDrink = null;
            madeWithStraw = false;
            updateCupText();
        }

        private void makeDrink() {
            madeDrink = getMadeDrinkName();
            madeWithStraw = currentIngredients.contains("빨대");
            updateCupText();
        }

        private void serveDrink() {
            if (orders.isEmpty()) {
                makeNewOrders();
            }

            if (madeDrink == null) {
                orderLabel.setText("제조 버튼을 눌러주세요.");
                return;
            }

            Order order = orders.get(0);

            if (order.fullName.equals(madeDrink)) {
                orders.remove(0);

                int earnedMoney = order.price;
                if (madeWithStraw) {
                    earnedMoney += 500;
                }

                money += earnedMoney;
                currentOrderMoney += earnedMoney;
                moneyLabel.setText("돈: " + money + "원");
                clearCup();

                if (orders.isEmpty()) {
                    stopOrderTimer();
                    orderLabel.setText("감사합니다! +" + currentOrderMoney + "원");
                    currentOrderMoney = 0;

                    Timer nextOrderTimer = new Timer(1000, e -> makeNewOrders());
                    nextOrderTimer.setRepeats(false);
                    nextOrderTimer.start();
                } else {
                    updateOrderText();
                }
            } else {
                stopOrderTimer();
                currentOrderMoney = 0;
                orderLabel.setText("음료가 잘못 나왔잖아요");
                clearCup();

                Timer nextOrderTimer = new Timer(2000, e -> makeNewOrders());
                nextOrderTimer.setRepeats(false);
                nextOrderTimer.start();
            }
        }

        private String getMadeDrinkName() {
            boolean hasCup = currentIngredients.contains("컵");
            boolean hasCoffee = currentIngredients.contains("커피");
            boolean hasWater = currentIngredients.contains("물");
            boolean hasMilk = currentIngredients.contains("우유");
            boolean hasVanilla = currentIngredients.contains("바닐라시럽");
            boolean hasChocolate = currentIngredients.contains("초코");
            boolean hasIce = currentIngredients.contains("얼음");

            String temp = hasIce ? "아이스 " : "핫 ";

            if (hasCup && hasCoffee && hasWater && !hasMilk && !hasVanilla && !hasChocolate) {
                return temp + "아메리카노";
            }
            if (hasCup && hasCoffee && !hasWater && hasMilk && !hasVanilla && !hasChocolate) {
                return temp + "라떼";
            }
            if (hasCup && hasCoffee && !hasWater && hasMilk && hasVanilla && !hasChocolate) {
                return temp + "바닐라라떼";
            }
            if (hasCup && !hasWater && hasChocolate && !hasCoffee && hasMilk && !hasVanilla) {
                return temp + "초코라떼";
            }

            return "괴상한 음료";
        }

        private void makeNewOrders() {
            stopOrderTimer();
            orders.clear();
            currentOrderMoney = 0;

            int count = (int) (Math.random() * 3) + 1;
            for (int i = 0; i < count; i++) {
                orders.add(randomOrder());
            }

            updateOrderText();
            startOrderTimer();
        }

        private void startOrderTimer() {
        	stopOrderTimer();
        	
            orderTimeLeft = orders.size() * 20;
            updateOrderText();

            orderCountTimer = new Timer(1000, e -> {
                orderTimeLeft--;

                if (orderTimeLeft >= 0) {
                    updateOrderText();
                }
            });

            orderCountTimer.start();

            orderTimer = new Timer(orderTimeLeft * 1000, e -> {
                stopOrderTimer();
                currentOrderMoney = 0;
                clearCup();

                orderLabel.setText("왜 이렇게 늦게 나오나요");

                Timer nextOrderTimer =
                        new Timer(2000, event -> makeNewOrders());

                nextOrderTimer.setRepeats(false);
                nextOrderTimer.start();
            });

            orderTimer.setRepeats(false);
            orderTimer.start();
        }

        private Order randomOrder() {
            String[] menus = { "아메리카노", "라떼", "바닐라라떼", "초코라떼" };
            int[] prices = { 2000, 3000, 3500, 3500 };
            int index = (int) (Math.random() * menus.length);
            String temp = Math.random() < 0.5 ? "핫 " : "아이스 ";

            return new Order(temp + menus[index], prices[index]);
        }

        private void updateOrderText() {
            String text = "주문: ";

            for (int i = 0; i < orders.size(); i++) {
                text += orders.get(i).fullName;
                if (i < orders.size() - 1) {
                    text += "랑 ";
                }
            }

            text += " 주세요 (남은 시간: " + orderTimeLeft + "초)";
            orderLabel.setText(text);
        }

        private void updateCupText() {
            String text = "현재 컵:\n";

            if (madeDrink != null) {
                text += "제조된 음료: " + madeDrink;
                if (madeWithStraw) {
                    text += " + 빨대";
                }
                text += "\n\n";
            }

            if (currentIngredients.isEmpty()) {
                text += "비어 있음\n";
            } else {
                for (String ingredient : currentIngredients) {
                    text += "- " + ingredient + "\n";
                }
            }

            currentCupArea.setText(text);
            currentCupArea.setCaretPosition(0);
        }

        private void clearCup() {
            currentIngredients.clear();
            madeDrink = null;
            madeWithStraw = false;
            updateCupText();
        }

        private void resetResources() {
            for (JProgressBar resource : resources) {
                if (resource != null) {
                    resource.setValue(10);
                }
            }
        }
        
        
        private void stopTimer() {
            if (gameTimer != null) {
                gameTimer.stop();
            }
            stopOrderTimer();
        }

        private void stopOrderTimer() {
            if (orderTimer != null) {
                orderTimer.stop();
            }
            
            if(orderCountTimer != null) {
            	orderCountTimer.stop();
            }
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
                getClass().getResource("/Sounds/gameover.wav")); 
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void playBGM() {
        stopBGM();
        
        try {
        	AudioInputStream audio =
        		    AudioSystem.getAudioInputStream(
        		        getClass().getResource("/Sounds/cafeTheme.wav"));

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

    class Order {
        String fullName;
        int price;

        Order(String fullName, int price) {
            this.fullName = fullName;
            this.price = price;
        }
    }
}
