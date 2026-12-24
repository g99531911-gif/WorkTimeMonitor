package server.controller;

import common.ActionType;
import common.Message;
import server.model.Employee;
import server.model.EmployeeStatus;

import java.util.Random;

public class PresenceMonitorTask implements Runnable {
    private final long intervalMillis;
    private final Random random = new Random();

    public PresenceMonitorTask(long intervalMillis) {
        this.intervalMillis = intervalMillis;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(intervalMillis);
                for (ClientHandler handler : ServerMain.getActiveClients().values()) {
                    Employee emp = handler.getEmployee();
                    if (emp != null && emp.getStatus() == EmployeeStatus.WORKING) {
                        int a = random.nextInt(10) + 1;
                        int b = random.nextInt(10) + 1;
                        String question = "Проверка присутствия! Решите пример: " + a + " + " + b + " = ?";
                        emp.setLastExpectedAnswer(String.valueOf(a + b));

                        handler.sendMessage(new Message(ActionType.CONTROL_QUESTION, emp.getFullName(), question));
                        System.out.println("Отправлен контрольный вопрос сотруднику: " + emp.getFullName());
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
