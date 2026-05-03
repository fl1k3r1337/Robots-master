package gui;

import Model.Robot;

import java.awt.BorderLayout;
import java.util.Timer;
import java.util.TimerTask;

import javax.swing.*;

public class GameWindow extends JInternalFrame
{
    private final GameVisualizer m_visualizer;
    private Robot m_robot;
    private Timer modelUpdateTimer;
//    private boolean running = false;

    public GameWindow(Robot robot)
    {
        super("Игровое поле", true, true, true, true);

        m_robot = robot;

        m_visualizer = new GameVisualizer(m_robot);

        modelUpdateTimer = new Timer("model update", true);
        modelUpdateTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (m_robot.isRunning())
                    m_robot.onModelUpdateEvent();
            }
        }, 0, 10);

        JButton drawButton = new JButton("Нарисовать путь");
        drawButton.addActionListener(e -> {
            m_robot.setRunning(false);
            m_visualizer.setDrawingMode(true);
            robot.clearPath();
        });
        JButton okButton =  new JButton("OK");
        okButton.addActionListener(e -> {
            m_robot.setRunning(true);
            m_visualizer.setDrawingMode(false);
        });

        JPanel controlPanel = new JPanel();
        controlPanel.add(drawButton);
        controlPanel.add(okButton);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(m_visualizer, BorderLayout.CENTER);
        panel.add(controlPanel, BorderLayout.SOUTH);
        getContentPane().add(panel);
        pack();
    }
}
