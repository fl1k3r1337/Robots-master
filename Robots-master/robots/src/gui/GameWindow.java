package gui;

import Model.Robot;

import java.awt.BorderLayout;
import java.util.Timer;
import java.util.TimerTask;

import javax.swing.JInternalFrame;
import javax.swing.JPanel;

public class GameWindow extends JInternalFrame
{
    private final GameVisualizer m_visualizer;
    private Robot m_robot;
    private Timer modelUpdateTimer;

    public GameWindow(Robot robot)
    {
        super("Игровое поле", true, true, true, true);

        m_robot = robot;

        m_visualizer = new GameVisualizer(m_robot);

        modelUpdateTimer = new Timer("model update", true);
        modelUpdateTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                m_robot.onModelUpdateEvent();
            }
        }, 0, 10);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(m_visualizer, BorderLayout.CENTER);
        getContentPane().add(panel);
        pack();
    }
}
