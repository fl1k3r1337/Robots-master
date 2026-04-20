package gui;

import javax.swing.*;

import Model.*;
import Model.Robot;

import java.awt.*;

public class CoordinatesWindow extends JInternalFrame implements RobotListener
{
    private Robot m_robot;

    private final JLabel xLabel;
    private final JLabel yLabel;
    private final JLabel directionLabel;
    private final JLabel targetXLabel;
    private final JLabel targetYLabel;


    public CoordinatesWindow(Robot robot)
    {
        super("Координаты робота", true, true, true, true);
        this.m_robot = robot;

        robot.addListener(this);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        panel.add(new JLabel("X:"));
        xLabel = new JLabel("0.0");
        panel.add(xLabel);

        panel.add(new JLabel("Y:"));
        yLabel = new JLabel("0.0");
        panel.add(yLabel);

        panel.add(new JLabel("Направление:"));
        directionLabel = new JLabel("0.0");
        panel.add(directionLabel);

        panel.add(new JLabel("Цель X:"));
        targetXLabel = new JLabel("0");
        panel.add(targetXLabel);

        panel.add(new JLabel("Цель Y:"));
        targetYLabel = new JLabel("0");
        panel.add(targetYLabel);

        getContentPane().add(panel, BorderLayout.CENTER);

        setSize(300, 300);
        pack();

        updateCoordinates();

    }

    @Override
    public void onRobotStateChange(Robot robot)
    {
        SwingUtilities.invokeLater(this::updateCoordinates);
    }

    private void updateCoordinates()
    {
        xLabel.setText(String.format("%.2f", m_robot.getPositionX()));
        yLabel.setText(String.format("%.2f", m_robot.getPositionY()));
        directionLabel.setText(String.format("%.2f рад (%.0f°)",
                m_robot.getDirection(),
                Math.toDegrees(m_robot.getDirection())));
        targetXLabel.setText(String.valueOf(m_robot.getTargetX()));
        targetYLabel.setText(String.valueOf(m_robot.getTargetY()));
    }
}
