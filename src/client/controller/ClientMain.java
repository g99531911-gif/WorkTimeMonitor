package client.controller;

import client.view.ClientFrame;

import javax.swing.*;
import java.io.IOException;

public class ClientMain {
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 8888;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String name = JOptionPane.showInputDialog(
                    null,
                    "Введите ФИО сотрудника для входа в систему:",
                    "Авторизация",
                    JOptionPane.PLAIN_MESSAGE
            );

            if (name == null || name.trim().isEmpty()) {
                System.exit(0);
            }

            name = name.trim();
            ClientFrame frame = new ClientFrame(name);
            ClientController controller = new ClientController(SERVER_HOST, SERVER_PORT, name, frame);
            frame.setController(controller);

            try {
                controller.connect();
                frame.setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Не удалось подключиться к серверу (" + SERVER_HOST + ":" + SERVER_PORT + ").\nУбедитесь, что сервер запущен.",
                        "Ошибка подключения",
                        JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }
}
