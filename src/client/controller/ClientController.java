package client.controller;

import client.view.ClientFrame;
import common.ActionType;
import common.Message;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientController {
    private final String host;
    private final int port;
    private final String employeeName;
    private final ClientFrame view;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public ClientController(String host, int port, String employeeName, ClientFrame view) {
        this.host = host;
        this.port = port;
        this.employeeName = employeeName;
        this.view = view;
    }

    public void connect() throws IOException {
        socket = new Socket(host, port);
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());

        // Отправка запроса на авторизацию
        sendMessage(new Message(ActionType.LOGIN, employeeName, null));

        // Запуск потока прослушивания сообщений от сервера
        Thread listenerThread = new Thread(this::listenServer);
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    private void listenServer() {
        try {
            while (true) {
                Message msg = (Message) in.readObject();
                if (msg.getType() == ActionType.SERVER_RESPONSE) {
                    view.appendLog(msg.getPayload());
                } else if (msg.getType() == ActionType.CONTROL_QUESTION) {
                    view.appendLog("Получен контрольный вопрос от сервера.");
                    view.showControlQuestion(msg.getPayload());
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            view.appendLog("Соединение с сервером разорвано.");
        }
    }

    public void sendAction(ActionType actionType) {
        sendMessage(new Message(actionType, employeeName, null));
    }

    public void sendControlAnswer(String answer) {
        sendMessage(new Message(ActionType.CONTROL_ANSWER, employeeName, answer));
    }

    private synchronized void sendMessage(Message msg) {
        try {
            if (out != null) {
                out.writeObject(msg);
                out.flush();
            }
        } catch (IOException e) {
            view.appendLog("Ошибка отправки данных на сервер: " + e.getMessage());
        }
    }
}
