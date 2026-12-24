package server.controller;

import common.ActionType;
import common.Message;
import server.model.Employee;
import server.model.EmployeeStatus;
import server.model.FileStorageService;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final FileStorageService storageService;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Employee employee;

    public ClientHandler(Socket socket, FileStorageService storageService) {
        this.socket = socket;
        this.storageService = storageService;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            while (true) {
                Message msg = (Message) in.readObject();
                processMessage(msg);
            }
        } catch (IOException | ClassNotFoundException e) {
            if (employee != null) {
                System.out.println("Клиент отключился: " + employee.getFullName());
                storageService.logEvent(employee.getFullName(), "Потеряно соединение с клиентом");
                ServerMain.removeClient(employee.getFullName());
            }
        } finally {
            closeResources();
        }
    }

    private void processMessage(Message msg) {
        String name = msg.getEmployeeName();

        switch (msg.getType()) {
            case LOGIN:
                this.employee = new Employee(name);
                ServerMain.registerClient(name, this);
                storageService.logEvent(name, "Авторизация в системе");
                sendMessage(new Message(ActionType.SERVER_RESPONSE, name, "Добро пожаловать, " + name + "! Статус: " + employee.getStatus().getDescription()));
                break;

            case START_WORK:
                employee.setStatus(EmployeeStatus.WORKING);
                storageService.logEvent(name, "Приход на рабочее место");
                sendMessage(new Message(ActionType.SERVER_RESPONSE, name, "Зафиксирован приход на работу. Статус: " + employee.getStatus().getDescription()));
                break;

            case START_LUNCH:
                employee.setStatus(EmployeeStatus.ON_LUNCH);
                storageService.logEvent(name, "Уход на обеденный перерыв");
                sendMessage(new Message(ActionType.SERVER_RESPONSE, name, "Зафиксирован уход на обед. Статус: " + employee.getStatus().getDescription()));
                break;

            case END_LUNCH:
                employee.setStatus(EmployeeStatus.WORKING);
                storageService.logEvent(name, "Возврат с обеденного перерыва");
                sendMessage(new Message(ActionType.SERVER_RESPONSE, name, "Зафиксирован возврат с обеда. Статус: " + employee.getStatus().getDescription()));
                break;

            case END_WORK:
                employee.setStatus(EmployeeStatus.OFFLINE);
                storageService.logEvent(name, "Уход с рабочего места (конец смены)");
                sendMessage(new Message(ActionType.SERVER_RESPONSE, name, "Рабочий день завершен. Статус: " + employee.getStatus().getDescription()));
                break;

            case CONTROL_ANSWER:
                String expected = employee.getLastExpectedAnswer();
                String actual = msg.getPayload() != null ? msg.getPayload().trim() : "";
                boolean isCorrect = expected != null && expected.equalsIgnoreCase(actual);
                String resultText = isCorrect
                        ? "Присутствие подтверждено (ответ верный: " + actual + ")"
                        : "Ошибка проверки присутствия (ожидалось: " + expected + ", получено: " + actual + ")";
                storageService.logEvent(name, "Контрольный вопрос: " + resultText);
                sendMessage(new Message(ActionType.SERVER_RESPONSE, name, resultText));
                employee.setLastExpectedAnswer(null);
                break;

            default:
                break;
        }
    }

    public synchronized void sendMessage(Message msg) {
        try {
            if (out != null) {
                out.writeObject(msg);
                out.flush();
            }
        } catch (IOException e) {
            System.err.println("Ошибка отправки сообщения клиенту: " + e.getMessage());
        }
    }

    public Employee getEmployee() {
        return employee;
    }

    private void closeResources() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {
        }
    }
}
