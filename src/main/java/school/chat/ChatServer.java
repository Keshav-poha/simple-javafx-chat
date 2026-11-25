package school.chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ChatServer {
    private static final int DEFAULT_PORT = 5000;
    private static final int HISTORY_LIMIT = 20;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    // The people in the room.
    private static final List<PrintWriter> writers = new ArrayList<>();
    private static final List<String> recentMessages = new ArrayList<>();

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
                if (port < 1 || port > 65535) {
                    System.out.println("Port must be between 1 and 65535.");
                    return;
                }
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a whole-number port.");
                return;
            }
        }

        System.out.println("Chat server is starting on port " + port + "...");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server is ready. Press Ctrl+C to stop.");
            System.out.println("Waiting for classmates to connect...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("A person joined the chat.");
                // One little job for each person.
                Thread clientThread = new Thread(() -> talkToClient(clientSocket));
                clientThread.start();
            }
        } catch (IOException exception) {
            System.out.println("Server stopped: " + exception.getMessage());
        }
    }

    private static void talkToClient(Socket clientSocket) {
        PrintWriter writer = null;
        String name = null;

        try (Socket socket = clientSocket;
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            name = reader.readLine();

            if (name == null || name.isBlank()) {
                return;
            }

            synchronized (writers) {
                writers.add(writer);
                for (String oldMessage : recentMessages) {
                    writer.println(oldMessage);
                }
            }
            shareMessage("* " + name + " joined the chat *");

            String message;
            while ((message = reader.readLine()) != null) {
                if (!message.isBlank()) {
                    shareMessage(name + ": " + message);
                }
            }

        } catch (IOException exception) {
            System.out.println("A chat connection ended.");
        } finally {
            if (writer != null) {
                synchronized (writers) {
                    writers.remove(writer);
                }
            }
            if (name != null && !name.isBlank()) {
                shareMessage("* " + name + " left the chat *");
            }
        }
    }

    private static void shareMessage(String message) {
        message = "[" + LocalTime.now().format(TIME_FORMAT) + "] " + message;
        // Keep the room list in order.
        synchronized (writers) {
            recentMessages.add(message);
            if (recentMessages.size() > HISTORY_LIMIT) {
                recentMessages.remove(0);
            }

            for (PrintWriter writer : writers) {
                writer.println(message);
            }
        }
        System.out.println(message);
    }
}
