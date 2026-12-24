package client.view;

import client.controller.ClientController;
import common.ActionType;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ClientFrame extends JFrame {
    private ClientController controller;
    private final String employeeName;

    private JLabel statusLabel;
    private JTextArea logArea;
    private JButton btnStartWork;
    private JButton btnStartLunch;
    private JButton btnEndLunch;
    private JButton btnEndWork;

    public ClientFrame(String employeeName) {
        this.employeeName = employeeName;
        initUI();
    }

    public void setController(ClientController controller) {
        this.controller = controller;
    }

    private void initUI() {
        setTitle("Учет рабочего времени — " + employeeName);
        setSize(520, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Верхняя панель статуса
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 0, 10));
        statusLabel = new JLabel("Сотрудник: " + employeeName + " | Подключение...");
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        topPanel.add(statusLabel);
        add(topPanel, BorderLayout.NORTH);

        // Центральная панель журнала событий
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Журнал событий текущей сессии"));
        add(scrollPane, BorderLayout.CENTER);

        // Нижняя панель кнопок управления
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        btnStartWork = new JButton("Пришел на работу");
        btnStartLunch = new JButton("Ушел на обед");
        btnEndLunch = new JButton("Вернулся с обеда");
        btnEndWork = new JButton("Завершил работу");

        btnStartWork.addActionListener(e -> controller.sendAction(ActionType.START_WORK));
        btnStartLunch.addActionListener(e -> controller.sendAction(ActionType.START_LUNCH));
        btnEndLunch.addActionListener(e -> controller.sendAction(ActionType.END_LUNCH));
        btnEndWork.addActionListener(e -> controller.sendAction(ActionType.END_WORK));

        buttonPanel.add(btnStartWork);
        buttonPanel.add(btnStartLunch);
        buttonPanel.add(btnEndLunch);
        buttonPanel.add(btnEndWork);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void appendLog(String text) {
        SwingUtilities.invokeLater(() -> {
            String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            logArea.append("[" + time + "] " + text + "\n");
            statusLabel.setText("Сотрудник: " + employeeName + " | Активен");
        });
    }

    public void showControlQuestion(String question) {
        SwingUtilities.invokeLater(() -> {
            String answer = JOptionPane.showInputDialog(
                    this,
                    question,
                    "Контрольная проверка присутствия",
                    JOptionPane.QUESTION_MESSAGE
            );
            controller.sendControlAnswer(answer != null ? answer : "");
        });
    }
}
