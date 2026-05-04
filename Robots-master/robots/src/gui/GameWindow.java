package gui;

import Model.Snake;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameWindow extends JInternalFrame {
    private final Snake snake1;
    private final Snake snake2;
    private final List<Point> food = new ArrayList<>();
    private final GameVisualizer m_visualizer;
    private final javax.swing.Timer gameTimer;
    private final Random rnd = new Random();
    private boolean isGameOver = false;

    public GameWindow() {
        super("Slither.io", true, true, true, true);

        snake1 = new Snake(150, 150, Color.BLUE, "Синий");
        snake2 = new Snake(600, 500, Color.GREEN, "Зеленый");

        m_visualizer = new GameVisualizer(snake1, snake2, food);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton restartBtn = new JButton("Рестарт");
        restartBtn.setFocusable(false);
        restartBtn.addActionListener(e -> resetGame());
        controlPanel.add(restartBtn);

        getContentPane().add(controlPanel, BorderLayout.NORTH);
        getContentPane().add(m_visualizer, BorderLayout.CENTER);

        setSize(900, 750);
        initFood();

        gameTimer = new javax.swing.Timer(20, e -> {
            if (!isGameOver) updateGame();
        });
        gameTimer.start();
    }

    private void initFood() {
        food.clear();
        for(int i = 0; i < 20; i++) spawnFood();
    }

    private void resetGame() {
        isGameOver = false;
        snake1.reset(150, 150, 1, 0);
        snake2.reset(600, 500, -1, 0);
        initFood();
        m_visualizer.repaint();
        if (!gameTimer.isRunning()) gameTimer.start();
    }

    private void updateGame() {
        int w = m_visualizer.getWidth();
        int h = m_visualizer.getHeight();
        if (w <= 0 || h <= 0) return;

        handleInput();

        snake1.move(w, h);
        snake2.move(w, h);

        checkFood();
        checkCollisions();

        m_visualizer.repaint();
    }

    private void handleInput() {
        var keys = m_visualizer.getPressedKeys();
        if (keys.contains(KeyEvent.VK_W)) snake1.setDirection(0, -1);
        if (keys.contains(KeyEvent.VK_S)) snake1.setDirection(0, 1);
        if (keys.contains(KeyEvent.VK_A)) snake1.setDirection(-1, 0);
        if (keys.contains(KeyEvent.VK_D)) snake1.setDirection(1, 0);

        if (keys.contains(KeyEvent.VK_UP)) snake2.setDirection(0, -1);
        if (keys.contains(KeyEvent.VK_DOWN)) snake2.setDirection(0, 1);
        if (keys.contains(KeyEvent.VK_LEFT)) snake2.setDirection(-1, 0);
        if (keys.contains(KeyEvent.VK_RIGHT)) snake2.setDirection(1, 0);
    }

    private void spawnFood() {
        food.add(new Point(rnd.nextInt(800) + 50, rnd.nextInt(600) + 50));
    }

    private void checkFood() {
        Point h1 = snake1.getBody().get(0);
        Point h2 = snake2.getBody().get(0);

        food.removeIf(p -> {
            if (h1.distance(p) < 10 || h2.distance(p) < 10) {
                if (h1.distance(p) < 10) snake1.grow();
                else snake2.grow();
                return true;
            }
            return false;
        });

        while (food.size() < 20) spawnFood();
    }

    private void checkCollisions() {
        if (checkHeadToBody(snake1, snake2)) endGame("Зеленый победил!");
        if (checkHeadToBody(snake2, snake1)) endGame("Синий победил!");
    }

    private boolean checkHeadToBody(Snake headSnake, Snake bodySnake) {
        Point head = headSnake.getBody().get(0);
        List<Point> body = bodySnake.getBody();
        for (int i = 2; i < body.size(); i++) {
            if (head.distance(body.get(i)) < 8) return true;
        }
        return false;
    }

    private void endGame(String message) {
        isGameOver = true;
        gameTimer.stop();
        JOptionPane.showInternalMessageDialog(this, message, "Конец игры", JOptionPane.INFORMATION_MESSAGE);
    }
}