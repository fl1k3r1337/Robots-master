package gui;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import javax.swing.*;

import Model.*;

public class GameVisualizer extends JPanel implements RobotListener
{
//    private final Timer m_timer;
    private final Robot m_robot;
    private boolean m_drawingMode = false;

    public GameVisualizer(Robot m_robot)
    {
        this.m_robot = m_robot;
        m_robot.addListener(this);

//        m_timer = new Timer("repaint timer",  true);

//        m_timer.schedule(new TimerTask()
//        {
//            @Override
//            public void run()
//            {
//                m_robot.onModelUpdateEvent();
//                onRedrawEvent();
//            }
//        }, 0, 50);
        MouseAdapter mouseHandler = new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (m_drawingMode)
                    m_robot.addTargetPoint(e.getPoint());
                else
                    m_robot.setTargetPosition(e.getPoint());
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e)
            {
                if (m_drawingMode && SwingUtilities.isLeftMouseButton(e))
                {
                    m_robot.addTargetPoint(e.getPoint());
                    repaint();
                }
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);

        setDoubleBuffered(true);
    }

    public void setDrawingMode(boolean value)
    {
        m_drawingMode = value;
    }

    
    protected void onRedrawEvent()
    {
        EventQueue.invokeLater(this::repaint);
    }

    
    @Override
    public void paint(Graphics g)
    {
        super.paint(g);
        Graphics2D g2d = (Graphics2D)g; 
        drawRobot(g2d, round(m_robot.getPositionX()), round(m_robot.getPositionY()), m_robot.getDirection());
//        drawTarget(g2d, m_robot.getTargetX(), m_robot.getTargetY());
        drawPath(g2d, m_robot.getPath());
    }
    
    private static void fillOval(Graphics g, int centerX, int centerY, int diam1, int diam2)
    {
//        System.out.println("Координаты точки");
//        System.out.println(centerX - diam1 / 2);
//        System.out.println(centerY - diam2 / 2);
        g.fillOval(centerX - diam1 / 2, centerY - diam2 / 2, diam1, diam2);
    }
    
    private static void drawOval(Graphics g, int centerX, int centerY, int diam1, int diam2)
    {
        g.drawOval(centerX - diam1 / 2, centerY - diam2 / 2, diam1, diam2);
    }
    
    private void drawRobot(Graphics2D g, int x, int y, double direction)
    {
        int robotCenterX = round(x);
        int robotCenterY = round(y);
        AffineTransform oldTransform = g.getTransform();
//        AffineTransform t = AffineTransform.getRotateInstance(direction, robotCenterX, robotCenterY);
//        g.setTransform(t);
        g.rotate(direction, robotCenterX, robotCenterY);
        g.setColor(Color.MAGENTA);
        fillOval(g, robotCenterX, robotCenterY, 20, 7);
        g.setColor(Color.BLACK);
        drawOval(g, robotCenterX, robotCenterY, 20, 7);
        g.setColor(Color.WHITE);
        fillOval(g, robotCenterX  + 6, robotCenterY, 5, 5);
        g.setColor(Color.BLACK);
        drawOval(g, robotCenterX  + 6, robotCenterY, 5, 5);
        g.setTransform(oldTransform);
    }
    
    private void drawTarget(Graphics2D g, int x, int y)
    {
//        AffineTransform t = AffineTransform.getRotateInstance(0, 0, 0);
//        g.setTransform(t);
        g.setColor(Color.GREEN);
        fillOval(g, x, y, 5, 5);
//        System.out.println("Координаты точки");
//        System.out.println(x - 5 / 2);
//        System.out.println(y - 5 / 2);
        g.setColor(Color.BLACK);
        drawOval(g, x, y, 5, 5);
    }

    private void drawPath(Graphics2D g, List<Point> path)
    {
        if (path.isEmpty())
            return;

        g.setColor(Color.RED);
        for (int i = 0; i < path.size(); i++)
        {
            Point p = path.get(i);
            fillOval(g, p.x, p.y, 1, 1);
            if (i > 0)
            {
                Point prev = path.get(i - 1);
                g.drawLine(prev.x, prev.y, p.x, p.y);
            }
//            drawTarget(g, p.x, p.y);
        }
    }

    private static int round(double value)
    {
        return (int)(value + 0.5);
    }

    @Override
    public void onRobotStateChange(Robot robot)
    {
        onRedrawEvent();
    }
}
