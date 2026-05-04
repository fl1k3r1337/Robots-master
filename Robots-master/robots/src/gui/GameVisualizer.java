package gui;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.*;
import java.util.List;
import javax.swing.*;
import Model.Snake;

public class GameVisualizer extends JPanel {
    private final Snake snake1;
    private final Snake snake2;
    private final List<Point> food;
    private final Set<Integer> pressedKeys = new HashSet<>();

    public GameVisualizer(Snake s1, Snake s2, List<Point> food) {
        this.snake1 = s1;
        this.snake2 = s2;
        this.food = food;

        setFocusable(true);
        requestFocusInWindow();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) { pressedKeys.add(e.getKeyCode()); }
            @Override
            public void keyReleased(KeyEvent e) { pressedKeys.remove(e.getKeyCode()); }
        });

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                requestFocusInWindow();
            }
        });

        this.setFocusable(true);
        this.requestFocusInWindow();



        setDoubleBuffered(true);
    }

    public Set<Integer> getPressedKeys() {
        return pressedKeys;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.setColor(Color.RED);
        for (Point p : food) {
            g2d.fillOval(p.x - 4, p.y - 4, 8, 8);
        }

        drawSnake(g2d, snake1);
        drawSnake(g2d, snake2);
    }

    private void drawSnake(Graphics2D g, Snake snake) {
        g.setColor(snake.getColor());
        List<Point> body = snake.getBody();
        for (int i = 0; i < body.size(); i++) {
            Point p = body.get(i);
            int size = (i == 0) ? 12 : 10;
            g.fillOval(p.x - size/2, p.y - size/2, size, size);
        }
    }
}