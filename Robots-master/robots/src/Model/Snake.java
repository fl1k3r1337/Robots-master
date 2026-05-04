package Model;

import java.awt.*;
import java.util.LinkedList;
import java.util.List;

public class Snake {
    private final LinkedList<Point> body = new LinkedList<>();
    private int dx = 1;
    private int dy = 0;
    private final double speed = 3.0;
    private int length = 25;
    private final Color color;
    private final String name;

    public Snake(int startX, int startY, Color color, String name) {
        this.color = color;
        this.name = name;
        initBody(startX, startY);
    }

    private void initBody(int x, int y) {
        body.clear();
        for (int i = 0; i < length; i++) {
            body.add(new Point(x, y));
        }
    }

    public void reset(int x, int y, int startDx, int startDy) {
        this.length = 25;
        this.dx = startDx;
        this.dy = startDy;
        initBody(x, y);
    }

    public void move(int width, int height) {
        Point head = body.getFirst();
        int padding = 15;

        if (head.y <= padding && dy == -1) {
            dx = 1; dy = 0;
        }
        else if (head.x >= width - padding && dx == 1) {
            dx = 0; dy = 1;
        }
        else if (head.y >= height - padding && dy == 1) {
            dx = -1; dy = 0;
        }
        else if (head.x <= padding && dx == -1) {
            dx = 0; dy = -1;
        }

        int newX = head.x + (int)(dx * speed);
        int newY = head.y + (int)(dy * speed);

        newX = Math.max(padding, Math.min(width - padding, newX));
        newY = Math.max(padding, Math.min(height - padding, newY));

        body.addFirst(new Point(newX, newY));
        if (body.size() > length) {
            body.removeLast();
        }
    }

    public void setDirection(int newDx, int newDy) {
        if ((newDx != 0 && dx != -newDx) || (newDy != 0 && dy != -newDy)) {
            this.dx = newDx;
            this.dy = newDy;
        }
    }

    public void grow() { length += 8; }
    public List<Point> getBody() { return body; }
    public Color getColor() { return color; }
    public String getName() { return name; }
}