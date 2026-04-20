package gui;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyVetoException;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;

import Model.Robot;
import com.fasterxml.jackson.databind.ObjectMapper;

import log.Logger;

/**
 * Что требуется сделать:
 * 1. Метод создания меню перегружен функционалом и трудно читается. 
 * Следует разделить его на серию более простых методов (или вообще выделить отдельный класс).
 *
 */
public class MainApplicationFrame extends JFrame
{
    private final JDesktopPane desktopPane = new JDesktopPane();
    private final ObjectMapper mapper = new ObjectMapper();
    private static final String STATE_FILE = "window-state.json";
    private final Robot robot = new Robot();
    
    public MainApplicationFrame() {
        //Make the big window be indented 50 pixels from each edge
        //of the screen.

        JFrame.setDefaultLookAndFeelDecorated(true);
//        JInternalFrame.setDefaultLookAndFeelDecorated(true);


        int inset = 50;        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setBounds(inset, inset,
            screenSize.width  - inset*2,
            screenSize.height - inset*2);

        setContentPane(desktopPane);

        if (!loadWindowState())
        {
            LogWindow logWindow = createLogWindow(10, 10, 300, 800);
            addWindow(logWindow);

            GameWindow gameWindow = new GameWindow(robot);
            gameWindow.setSize(400,  400);
            addWindow(gameWindow);

            CoordinatesWindow coordsWindow = new CoordinatesWindow(robot);
            coordsWindow.setLocation(420, 10);
            addWindow(coordsWindow);
        }

        setJMenuBar(generateMenuBar());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e)
            {
                confirmExit();
            }
        });
    }
    
    protected LogWindow createLogWindow(int x, int y, int width, int height)
    {
        LogWindow logWindow = new LogWindow(Logger.getDefaultLogSource());
        logWindow.setLocation(x,y);
        logWindow.setSize(width, height);
        setMinimumSize(logWindow.getSize());
        logWindow.pack();
        Logger.debug("Протокол работает");
        return logWindow;
    }
    
    protected void addWindow(JInternalFrame frame)
    {
        desktopPane.add(frame);
        frame.setVisible(true);
    }
    
//    protected JMenuBar createMenuBar() {
//        JMenuBar menuBar = new JMenuBar();
// 
//        //Set up the lone menu.
//        JMenu menu = new JMenu("Document");
//        menu.setMnemonic(KeyEvent.VK_D);
//        menuBar.add(menu);
// 
//        //Set up the first menu item.
//        JMenuItem menuItem = new JMenuItem("New");
//        menuItem.setMnemonic(KeyEvent.VK_N);
//        menuItem.setAccelerator(KeyStroke.getKeyStroke(
//                KeyEvent.VK_N, ActionEvent.ALT_MASK));
//        menuItem.setActionCommand("new");
////        menuItem.addActionListener(this);
//        menu.add(menuItem);
// 
//        //Set up the second menu item.
//        menuItem = new JMenuItem("Quit");
//        menuItem.setMnemonic(KeyEvent.VK_Q);
//        menuItem.setAccelerator(KeyStroke.getKeyStroke(
//                KeyEvent.VK_Q, ActionEvent.ALT_MASK));
//        menuItem.setActionCommand("quit");
////        menuItem.addActionListener(this);
//        menu.add(menuItem);
// 
//        return menuBar;
//    }
    
    private JMenuBar generateMenuBar()
    {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu lookAndFeelMenu = new JMenu("Режим отображения");
        lookAndFeelMenu.setMnemonic(KeyEvent.VK_V);
        lookAndFeelMenu.getAccessibleContext().setAccessibleDescription(
                "Управление режимом отображения приложения");
        
        {
            JMenuItem systemLookAndFeel = new JMenuItem("Системная схема", KeyEvent.VK_S);
            systemLookAndFeel.addActionListener((event) -> {
                setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                this.invalidate();
            });
            lookAndFeelMenu.add(systemLookAndFeel);
        }

        {
            JMenuItem crossplatformLookAndFeel = new JMenuItem("Универсальная схема", KeyEvent.VK_S);
            crossplatformLookAndFeel.addActionListener((event) -> {
                setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                this.invalidate();
            });
            lookAndFeelMenu.add(crossplatformLookAndFeel);
        }

        JMenu testMenu = new JMenu("Тесты");
        testMenu.setMnemonic(KeyEvent.VK_T);
        testMenu.getAccessibleContext().setAccessibleDescription(
                "Тестовые команды");
        
        {
            JMenuItem addLogMessageItem = new JMenuItem("Сообщение в лог", KeyEvent.VK_S);
            addLogMessageItem.addActionListener((event) -> {
                Logger.debug("Новая строка");
            });
            testMenu.add(addLogMessageItem);
        }

        JMenu fileMenu = new JMenu("Файл");
        fileMenu.setMnemonic(KeyEvent.VK_F);

        {
            JMenuItem exitItem = new JMenuItem("Выход", KeyEvent.VK_Q);

            exitItem.addActionListener((event) -> {confirmExit();});

            fileMenu.add(exitItem);
        }

        menuBar.add(lookAndFeelMenu);
        menuBar.add(testMenu);
        menuBar.add(fileMenu);

        return menuBar;
    }
    
    private void setLookAndFeel(String className)
    {
        try
        {
            UIManager.setLookAndFeel(className);
            SwingUtilities.updateComponentTreeUI(this);
        }
        catch (ClassNotFoundException | InstantiationException
            | IllegalAccessException | UnsupportedLookAndFeelException e)
        {
            // just ignore
        }
    }

    public static class WindowState {
        public String className;
        public String title;
        public int x;
        public int y;
        public int width;
        public int height;
        public boolean isIcon;
        public boolean isClosed;

        public WindowState() {}

        public WindowState(JInternalFrame frame) {
            this.className = frame.getClass().getName();
            this.title = frame.getTitle();
            this.x = frame.getX();
            this.y = frame.getY();
            this.width = frame.getWidth();
            this.height = frame.getHeight();
            this.isIcon = frame.isIcon();
            this.isClosed = frame.isClosed();
        }
    }

    public static class ApplicationState {
        public List<WindowState> windows = new ArrayList<>();
    }

    private void confirmExit()
    {
        int result = JOptionPane.showConfirmDialog(
                this,
                "Вы уверены, что хотите выйти ?",
                "Подтверждение выхода",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION)
        {
            saveWindowState();
            System.exit(0);
        }
    }

    private void saveWindowState()
    {
        try
        {
            ApplicationState state = new ApplicationState();

            for (JInternalFrame frame : desktopPane.getAllFrames())
            {
                if (!frame.isClosed())
                {
                    state.windows.add(new WindowState(frame));
                }
            }

            mapper.writerWithDefaultPrettyPrinter().writeValue(new File(STATE_FILE), state);

            Logger.debug("Состояние окон сохранено");
        }
        catch (IOException e)
        {
            Logger.error("Ошибка сохранения состояния: " + e.getMessage());
        }
    }

    private boolean loadWindowState()
    {
        try
        {
            File stateFile = new File(STATE_FILE);
            if (!stateFile.exists())
            {
                Logger.debug("Файл состояния не найден. Используются настройки по умолчанию");
                return false;
            }

            ApplicationState state = mapper.readValue(stateFile, ApplicationState.class);

            if (state.windows.isEmpty())
            {
                Logger.debug("Файл состояния пуст. Используются настройки по умолчанию");
                return false;
            }

            for (WindowState ws : state.windows)
            {
                JInternalFrame frame = createWindowByName(ws);

                if (frame != null)
                {
                    frame.setBounds(ws.x, ws.y, ws.width, ws.height);

                    addWindow(frame);

                    if (ws.isIcon)
                    {
                        try
                        {
                            SwingUtilities.invokeLater(() -> {
                                try {
                                    frame.setIcon(true);
                                } catch (Exception e) {
                                    Logger.error("Не удалось свернуть окно: " + e.getMessage());
                                }
                            });
                        } catch (Exception e) {
                            Logger.error("Ошибка при свертывании окна: " + e.getMessage());
                        }
                    }
                }
            }

            Logger.debug("Состояние окон восстановлено из " + STATE_FILE);
            return true;
        }
        catch (IOException e)
        {
            Logger.error("Ошибка загрузки состояния: " + e.getMessage());
            return false;
        }
    }
    private JInternalFrame createWindowByName(WindowState windowState)
    {
        switch (windowState.className)
        {
            case "gui.LogWindow":
                return createLogWindow(windowState.x, windowState.y, windowState.width, windowState.height);
            case "gui.GameWindow":
                return new GameWindow(robot);
            case "gui.CoordinatesWindow":
                return new CoordinatesWindow(robot);
            default:
                Logger.error("Неизвестный тип окна: " + windowState.className);
                return null;
        }
    }
}
