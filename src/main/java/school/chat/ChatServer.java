package school.chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ChatServer {
    private static final int PORT = 5000;
    // The people in the room.
    private static final List<PrintWriter> writers = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("Chat server is starting on port " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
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

        try (Socket socket = clientSocket;
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            String name = reader.readLine();

            if (name == null || name.isBlank()) {
                return;
            }

            synchronized (writers) {
                writers.add(writer);
            }
            shareMessage("* " + name + " joined the chat *");

            String message;
            while ((message = reader.readLine()) != null) {
                if (!message.isBlank()) {
                    shareMessage(name + ": " + message);
                }
            }

            shareMessage("* " + name + " left the chat *");
        } catch (IOException exception) {
            System.out.println("A chat connection ended.");
        } finally {
            if (writer != null) {
                synchronized (writers) {
                    writers.remove(writer);
                }
            }
        }
    }

    private static void shareMessage(String message) {
        // Keep the room list in order.
        synchronized (writers) {
            for (PrintWriter writer : writers) {
                writer.println(message);
            }
        }
        System.out.println(message);
    }
}
