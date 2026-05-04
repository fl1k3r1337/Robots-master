package gui;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import log.Logger;

public class MainApplicationFrame extends JFrame {
    private final JDesktopPane desktopPane = new JDesktopPane();
    private final ObjectMapper mapper = new ObjectMapper();
    private static final String STATE_FILE = "window-state.json";

    public MainApplicationFrame() {
        JFrame.setDefaultLookAndFeelDecorated(true);

        int inset = 50;
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setBounds(inset, inset,
                screenSize.width  - inset*2,
                screenSize.height - inset*2);

        setContentPane(desktopPane);

        if (!loadWindowState()) {
            LogWindow logWindow = createLogWindow(10, 10, 300, 800);
            addWindow(logWindow);

            GameWindow gameWindow = new GameWindow();
            gameWindow.setSize(600, 600);
            addWindow(gameWindow);
        }

        setJMenuBar(generateMenuBar());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });
    }

    protected LogWindow createLogWindow(int x, int y, int width, int height) {
        LogWindow logWindow = new LogWindow(log.Logger.getDefaultLogSource());
        logWindow.setLocation(x,y);
        logWindow.setSize(width, height);
        Logger.debug("Протокол работает");
        return logWindow;
    }

    protected void addWindow(JInternalFrame frame) {
        desktopPane.add(frame);
        frame.setVisible(true);
    }

    private JMenuBar generateMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu lookAndFeelMenu = new JMenu("Режим отображения");
        lookAndFeelMenu.setMnemonic(KeyEvent.VK_V);

        addLookAndFeelItem(lookAndFeelMenu, "Системная схема", UIManager.getSystemLookAndFeelClassName());
        addLookAndFeelItem(lookAndFeelMenu, "Универсальная схема", UIManager.getCrossPlatformLookAndFeelClassName());

        JMenu testMenu = new JMenu("Тесты");
        JMenuItem addLogMessageItem = new JMenuItem("Сообщение в лог", KeyEvent.VK_S);
        addLogMessageItem.addActionListener((event) -> Logger.debug("Тестовое сообщение"));
        testMenu.add(addLogMessageItem);

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Выход", KeyEvent.VK_Q);
        exitItem.addActionListener((event) -> confirmExit());
        fileMenu.add(exitItem);

        menuBar.add(lookAndFeelMenu);
        menuBar.add(testMenu);
        menuBar.add(fileMenu);
        return menuBar;
    }

    private void addLookAndFeelItem(JMenu menu, String label, String className) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener((event) -> {
            setLookAndFeel(className);
            this.invalidate();
        });
        menu.add(item);
    }

    private void setLookAndFeel(String className) {
        try {
            UIManager.setLookAndFeel(className);
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) { /* ignore */ }
    }

    public static class WindowState {
        public String className;
        public int x, y, width, height;
        public boolean isIcon;

        public WindowState() {}

        public WindowState(JInternalFrame frame) {
            this.className = frame.getClass().getName();
            this.x = frame.getX();
            this.y = frame.getY();
            this.width = frame.getWidth();
            this.height = frame.getHeight();
            this.isIcon = frame.isIcon();
        }
    }

    public static class ApplicationState {
        public List<WindowState> windows = new ArrayList<>();
    }

    private void confirmExit() {
        int result = JOptionPane.showConfirmDialog(this, "Выйти?", "Выход", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            saveWindowState();
            System.exit(0);
        }
    }

    private void saveWindowState() {
        try {
            ApplicationState state = new ApplicationState();
            for (JInternalFrame frame : desktopPane.getAllFrames()) {
                state.windows.add(new WindowState(frame));
            }
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File(STATE_FILE), state);
        } catch (IOException e) {
            Logger.error("Ошибка сохранения: " + e.getMessage());
        }
    }

    private boolean loadWindowState() {
        File file = new File(STATE_FILE);
        if (!file.exists()) return false;
        try {
            ApplicationState state = mapper.readValue(file, ApplicationState.class);
            for (WindowState ws : state.windows) {
                JInternalFrame frame = createWindowByName(ws.className);
                if (frame != null) {
                    frame.setBounds(ws.x, ws.y, ws.width, ws.height);
                    addWindow(frame);
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private JInternalFrame createWindowByName(String className) {
        if (className.contains("LogWindow")) return createLogWindow(0,0,300,500);
        if (className.contains("GameWindow")) return new GameWindow();
        return null;
    }
}