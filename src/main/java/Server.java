import java.io.*;
import java.net.*;
import java.util.*;

public class Server {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(12345);
            System.out.println("Сервер запущен на порту 12345");

            List<ClientHandler> clients = new ArrayList<>();

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler client = new ClientHandler(clientSocket, clients);
                clients.add(client);
                new Thread(client).start();
            }
        } catch (IOException e) {
            System.out.println("Помилка сервера: " + e.getMessage());
        }
    }
}

class ClientHandler implements Runnable {
    private Socket socket;
    private List<ClientHandler> clients;
    private PrintWriter out;
    private BufferedReader in;
    private String clientName;

    public ClientHandler(Socket socket, List<ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
        this.clientName = "client-" + (clients.size() + 1);
    }

    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            System.out.println(clientName + " підключився");
            out.println("Вітаю! Ти " + clientName);

            String message;
            while ((message = in.readLine()) != null) {
                if (message.equalsIgnoreCase("exit")) {
                    break;
                }
                System.out.println(clientName + " сказав: " + message);
                out.println("Отримано: " + message);
            }

        } catch (IOException e) {
            System.out.println("Помилка з клієнтом " + clientName);
        } finally {
            try {
                socket.close();
                clients.remove(this);
                System.out.println(clientName + " відключився");
            } catch (IOException e) {
                System.out.println("Помилка при закритті з'єднання");
            }
        }
    }
}
