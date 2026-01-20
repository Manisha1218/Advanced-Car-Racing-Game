import javax.swing.*;
import javax.swing.Timer;

import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class SimpleRacingGame extends JPanel
        implements ActionListener, KeyListener {

    enum State { MENU, CAR_SELECT, COUNTDOWN, PLAY, WIN, GAME_OVER }
    State state = State.MENU;

    final int WIDTH = 800, HEIGHT = 600;

    final int ROAD_LEFT = 200, ROAD_RIGHT = 600;
    int[] lanes = {260, 350, 440};

    int playerLane = 1;
    int playerY = 450;
    final int CAR_W = 60, CAR_H = 100;

    final int ENEMY_COUNT = 3;
    int[] enemyLane = new int[ENEMY_COUNT];
    int[] enemyY = new int[ENEMY_COUNT];

    int baseSpeed = 6;
    int speed = 6;
    boolean nitroOn = false;
    int nitro = 100;

    int lap = 1;
    final int TOTAL_LAPS = 3;
    int lapDistance = 0;
    final int LAP_LENGTH = 4000;

    int countdown = 3;
    long lastCountdown;

    Timer timer = new Timer(20, this);
    Random rand = new Random();

    Image blueCar = new ImageIcon("player_blue.png").getImage();
    Image whiteCar = new ImageIcon("player_white.png").getImage();
    Image enemyCar = new ImageIcon("enemy.png").getImage();
    Image playerCar = blueCar;

    JButton startBtn = new JButton("START");
    JButton blueBtn = new JButton("BLUE CAR");
    JButton whiteBtn = new JButton("WHITE CAR");
    JButton restartBtn = new JButton("RESTART");

    public SimpleRacingGame() {
        setLayout(null);
        setFocusable(true);
        addKeyListener(this);
        setupButtons();
        resetEnemies();
        timer.start();
    }

    void setupButtons() {
        JButton[] b = { startBtn, blueBtn, whiteBtn, restartBtn };
        for (JButton btn : b) {
            btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
            btn.setBackground(new Color(30, 30, 30));
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            add(btn);
        }

        startBtn.setBounds(300, 250, 200, 45);
        blueBtn.setBounds(240, 420, 140, 40);
        whiteBtn.setBounds(420, 420, 140, 40);
        restartBtn.setBounds(330, 340, 140, 45);

        startBtn.addActionListener(e -> changeState(State.CAR_SELECT));
        blueBtn.addActionListener(e -> { playerCar = blueCar; startCountdown(); });
        whiteBtn.addActionListener(e -> { playerCar = whiteCar; startCountdown(); });
        restartBtn.addActionListener(e -> changeState(State.MENU));

        updateUI();
    }

    void changeState(State s) {
        state = s;
        updateUI();
    }

    public void updateUI() {
        startBtn.setVisible(state == State.MENU);
        blueBtn.setVisible(state == State.CAR_SELECT);
        whiteBtn.setVisible(state == State.CAR_SELECT);
        restartBtn.setVisible(state == State.WIN || state == State.GAME_OVER);
        revalidate();
        repaint();
    }

    void startCountdown() {
        countdown = 3;
        lastCountdown = System.currentTimeMillis();
        lap = 1;
        lapDistance = 0;
        nitro = 100;
        changeState(State.COUNTDOWN);
    }

    void startRace() {
        resetEnemies();
        changeState(State.PLAY);
        requestFocusInWindow();
    }

    void resetEnemies() {
        for (int i = 0; i < ENEMY_COUNT; i++) {
            enemyLane[i] = rand.nextInt(3);
            enemyY[i] = -i * 200;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Night grass
        g2.setPaint(new GradientPaint(0, 0, new Color(10, 70, 10),
                0, HEIGHT, new Color(5, 40, 5)));
        g2.fillRect(0, 0, ROAD_LEFT, HEIGHT);
        g2.fillRect(ROAD_RIGHT, 0, WIDTH - ROAD_RIGHT, HEIGHT);

        // Road
        g2.setColor(new Color(40, 40, 40));
        g2.fillRect(ROAD_LEFT, 0, ROAD_RIGHT - ROAD_LEFT, HEIGHT);

        // Lane animation
        g2.setColor(Color.GRAY);
        for (int i = 0; i < HEIGHT; i += 70)
            g2.fillRect(WIDTH / 2 - 4, (i + lapDistance) % HEIGHT, 8, 40);

        // Finish line
        if (lapDistance > LAP_LENGTH - 500) {
            for (int x = ROAD_LEFT; x < ROAD_RIGHT; x += 40) {
                g2.setColor((x / 40) % 2 == 0 ? Color.WHITE : Color.BLACK);
                g2.fillRect(x, 120, 40, 20);
            }
        }

        if (state == State.PLAY || state == State.COUNTDOWN) {
            for (int i = 0; i < ENEMY_COUNT; i++)
                g2.drawImage(enemyCar, lanes[enemyLane[i]], enemyY[i], CAR_W, CAR_H, this);

            // Glow effect
            g2.setColor(new Color(0, 200, 255, 80));
            g2.fillRoundRect(lanes[playerLane] - 5, playerY - 5,
                    CAR_W + 10, CAR_H + 10, 15, 15);

            g2.drawImage(playerCar, lanes[playerLane], playerY, CAR_W, CAR_H, this);
            drawHUD(g2);
        }

        if (state == State.COUNTDOWN)
            drawCountdown(g2);

        if (state == State.WIN)
            drawOverlay(g2, "🏁 YOU WIN!");

        if (state == State.GAME_OVER)
            drawOverlay(g2, "GAME OVER");
    }

    void drawHUD(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRoundRect(10, 10, 220, 110, 20, 20);

        g2.setColor(Color.WHITE);
        g2.drawString("Speed: " + speed, 25, 35);
        g2.drawString("Lap: " + lap + " / " + TOTAL_LAPS, 25, 55);

        g2.drawString("Nitro", 25, 75);
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(80, 68, 120, 10);
        g2.setColor(Color.CYAN);
        g2.fillRect(80, 68, nitro, 10);
    }

    void drawCountdown(Graphics2D g2) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 80));
        g2.setColor(Color.YELLOW);
        g2.drawString(countdown > 0 ? "" + countdown : "GO!", 350, 300);
    }

    void drawOverlay(Graphics2D g2, String text) {
        g2.setColor(new Color(0, 0, 0, 200));
        g2.fillRect(0, 0, WIDTH, HEIGHT);
        g2.setColor(Color.YELLOW);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 42));
        g2.drawString(text, 250, 300);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (state == State.COUNTDOWN) {
            if (System.currentTimeMillis() - lastCountdown >= 1000) {
                countdown--;
                lastCountdown = System.currentTimeMillis();
                if (countdown < 0) startRace();
            }
            repaint();
            return;
        }

        if (state != State.PLAY) return;

        if (nitroOn && nitro > 0) {
            speed = baseSpeed + 5;
            nitro--;
        } else {
            speed = baseSpeed;
            if (nitro < 100) nitro++;
        }

        lapDistance += speed;

        if (lapDistance >= LAP_LENGTH) {
            lap++;
            lapDistance = 0;
            if (lap > TOTAL_LAPS) {
                changeState(State.WIN);
                return;
            }
        }

        for (int i = 0; i < ENEMY_COUNT; i++) {
            enemyY[i] += speed;
            if (enemyY[i] > HEIGHT) {
                enemyY[i] = -200;
                enemyLane[i] = rand.nextInt(3);
            }

            Rectangle enemy = new Rectangle(lanes[enemyLane[i]], enemyY[i], CAR_W, CAR_H);
            Rectangle player = new Rectangle(lanes[playerLane], playerY, CAR_W, CAR_H);

            if (enemy.intersects(player)) {
                changeState(State.GAME_OVER);
                return;
            }
        }

        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (state != State.PLAY) return;

        if (e.getKeyCode() == KeyEvent.VK_LEFT && playerLane > 0) playerLane--;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT && playerLane < 2) playerLane++;
        if (e.getKeyCode() == KeyEvent.VK_SPACE) nitroOn = true;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE)
            nitroOn = false;
    }

    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame f = new JFrame("Night Racing Game");
        f.add(new SimpleRacingGame());
        f.setSize(800, 600);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }
}
