# My Java Chat

This is a small chat app I made with JavaFX. It works on computers that are on
the same Wi-Fi. One computer runs the server, and everyone else connects to it.

## What you need

- JDK 27
- Maven
- A computer for the server and computers on the same network

The window is made with JavaFX buttons, text boxes and a chat area. The chat
messages travel through a basic Java socket. The server gives each person a
thread so everyone can chat at the same time. It also keeps the last 20 chat
lines so a person who joins late can catch up. Each line has the time it arrived.

Messages are plain text and there is no encryption. Use it as a class project,
not for private messages.

## Start it

Open a terminal in this folder.

1. On the computer hosting the chat, run:

   ```text
   mvn compile exec:java -Dexec.mainClass=school.chat.ChatServer -Dexec.args="5000"
   ```

2. On each computer, open another terminal here and run:

   ```text
   mvn javafx:run
   ```

3. Type your name, the host computer's address, and port `5000`. The port must
   match the number used to start the server. Use
   `localhost` if the server and chat window are on the same computer. Click
   **Connect**, then send a message. Click **Disconnect** when you want to
   leave and connect again later.

On Windows, `ipconfig` can show the host computer's Wi-Fi address. The host
computer may ask to let Java through its firewall. Press Ctrl+C in the server
terminal when the chat is done.

## The files

- `ChatClient.java` is the window and the part that sends messages.
- `ChatServer.java` passes messages around and tells the room when someone
  leaves.
- `pom.xml` tells Maven which Java and JavaFX versions to use.
