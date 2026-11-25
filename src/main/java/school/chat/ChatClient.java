package school.chat;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ChatClient extends Application {
    private final TextField nameField = new TextField("Student");
    private final TextField hostField = new TextField("localhost");
    private final TextField portField = new TextField("5000");
    private final TextField messageField = new TextField();
    private final TextArea chatArea = new TextArea();
    private final Label statusLabel = new Label("Not connected");
    private Button connectButton;
    private Button disconnectButton;
    private Button sendButton;
    private volatile Socket socket;
    private volatile PrintWriter writer;
    private volatile boolean closeRequested;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Simple JavaFX Chat");

        nameField.setPromptText("Your name");
        hostField.setPromptText("Server address");
        portField.setPromptText("Port");
        messageField.setPromptText("Write a message");
        messageField.setDisable(true);

        chatArea.setEditable(false);
        chatArea.setWrapText(true);
        chatArea.setPrefRowCount(16);

        connectButton = new Button("Connect");
        connectButton.setOnAction(event -> connectToServer());
        disconnectButton = new Button("Disconnect");
        disconnectButton.setDisable(true);
        disconnectButton.setOnAction(event -> disconnect());
        sendButton = new Button("Send");
        sendButton.setDisable(true);
        sendButton.setOnAction(event -> sendMessage());
        messageField.setOnAction(event -> sendMessage());

        HBox connectionRow = new HBox(8,
                new Label("Name:"), nameField,
                new Label("Server:"), hostField);
        HBox serverRow = new HBox(8,
                new Label("Port:"), portField, connectButton, disconnectButton);
        HBox messageRow = new HBox(8, messageField, sendButton);
        messageRow.setFillHeight(true);
        HBox.setHgrow(messageField, Priority.ALWAYS);

        VBox top = new VBox(8, connectionRow, serverRow, statusLabel);
        BorderPane layout = new BorderPane();
        layout.setTop(top);
        layout.setCenter(chatArea);
        layout.setBottom(messageRow);
        layout.setPadding(new Insets(12));

        stage.setScene(new Scene(layout, 620, 430));
        stage.setOnCloseRequest(event -> disconnect());
        stage.show();
    }

    private void connectToServer() {
        String name = nameField.getText().trim();
        String host = hostField.getText().trim();
        int port;

        if (name.isEmpty() || host.isEmpty() || portField.getText().isBlank()) {
            statusLabel.setText("Enter your name, server address, and port.");
            return;
        }

        try {
            port = Integer.parseInt(portField.getText().trim());
            if (port < 1 || port > 65535) {
                statusLabel.setText("Port must be between 1 and 65535.");
                return;
            }
        } catch (NumberFormatException exception) {
            statusLabel.setText("Port must be a whole number.");
            return;
        }

        connectButton.setDisable(true);
        closeRequested = false;
        statusLabel.setText("Connecting...");

        // Keep the window free while it connects.
        Thread connectionThread = new Thread(() -> openConnection(name, host, port));
        connectionThread.setDaemon(true);
        connectionThread.start();
    }

    private void openConnection(String name, String host, int port) {
        boolean connected = false;
        String endMessage = "The server closed the connection.";
        try {
            Socket newSocket = new Socket(host, port);
            socket = newSocket;
            writer = new PrintWriter(newSocket.getOutputStream(), true, StandardCharsets.UTF_8);
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(newSocket.getInputStream(), StandardCharsets.UTF_8));
            writer.println(name);
            connected = true;

            Platform.runLater(() -> {
                statusLabel.setText("Connected to " + host + ":" + port);
                messageField.setDisable(false);
                sendButton.setDisable(false);
                disconnectButton.setDisable(false);
                nameField.setDisable(true);
                hostField.setDisable(true);
                portField.setDisable(true);
            });

            String message;
            while ((message = reader.readLine()) != null) {
                String line = message;
                // Change the chat window from here.
                Platform.runLater(() -> chatArea.appendText(line + "\n"));
            }
        } catch (IOException exception) {
            endMessage = connected
                    ? "Connection lost. You can reconnect."
                    : "Could not connect. Check the server details.";
        } finally {
            closeSocket();
            String finalMessage = closeRequested ? "Not connected." : endMessage;
            showDisconnected(finalMessage);
        }
    }

    private void sendMessage() {
        String message = messageField.getText().trim();
        if (writer != null && !message.isEmpty()) {
            writer.println(message);
            messageField.clear();
        }
    }

    private void disconnect() {
        closeRequested = true;
        closeSocket();
    }

    private void closeSocket() {
        Socket oldSocket = socket;
        socket = null;
        writer = null;
        try {
            if (oldSocket != null) {
                oldSocket.close();
            }
        } catch (IOException exception) {
            System.out.println("The chat connection could not close cleanly.");
        }
    }

    private void showDisconnected(String message) {
        Platform.runLater(() -> {
            statusLabel.setText(message);
            messageField.setDisable(true);
            sendButton.setDisable(true);
            disconnectButton.setDisable(true);
            connectButton.setDisable(false);
            nameField.setDisable(false);
            hostField.setDisable(false);
            portField.setDisable(false);
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
