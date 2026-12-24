package server.controller;

import server.model.FileStorageService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServerMain {
    private static final int PORT = 8888;
    // Интервал отправки контрольного вопроса (для демонстрации — 30 секунд)
    private static final long CHECK_INTERVAL_MS = 30_000;
    private static final Map<String, ClientHandler> activeClients = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        FileStorageService storageService = new FileStorageService();

        Thread monitorThread = new Thread(new PresenceMonitorTask(CHECK_INTERVAL_MS));
        monitorThread.setDaemon(true);
        monitorThread.start();

        System.out.println("Сервер мониторинга рабочего времени запущен на порту " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, storageService);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.err.println("Ошибка работы сервера: " + e.getMessage());
        }
    }

    public static void registerClient(String name, ClientHandler handler) {
        activeClients.put(name, handler);
        System.out.println("Зарегистрирован сотрудник: " + name);
    }

    public static void removeClient(String name) {
        activeClients.remove(name);
    }

    public static Map<String, ClientHandler> getActiveClients() {
        return activeClients;
    }
}
