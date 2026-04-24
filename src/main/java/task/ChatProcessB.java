package task;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;

public class ChatProcessB {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Чат - Програма Б");
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocation(520, 200);

        JTextArea chatArea = new JTextArea();
        chatArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(chatArea);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JTextField inputField = new JTextField();
        JButton sendButton = new JButton("Надіслати");
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        try {
            File sharedFile = new File("chat_memory.dat");
            RandomAccessFile raf = new RandomAccessFile(sharedFile, "rw");
            FileChannel channel = raf.getChannel();
            MappedByteBuffer buffer = channel.map(FileChannel.MapMode.READ_WRITE, 0, 1024);

            // Дія при натисканні кнопки "Надіслати"
            sendButton.addActionListener(e -> {
                String text = inputField.getText();
                if (!text.trim().isEmpty()) {
                    byte[] bytes = text.getBytes(StandardCharsets.UTF_8);

                    buffer.position(1);
                    buffer.putInt(bytes.length);
                    buffer.put(bytes);

                    // Встановлюємо прапорець '2' (відправила Програма Б)
                    buffer.position(0);
                    buffer.put((byte) 2);

                    chatArea.append("Ви: " + text + "\n");
                    inputField.setText("");
                }
            });

            // Таймер для перевірки вхідних повідомлень
            Timer timer = new Timer(100, e -> {
                buffer.position(0);
                byte flag = buffer.get();

                // Якщо прапорець '1', значить повідомлення надіслала Програма А
                if (flag == 1) {
                    buffer.position(1);
                    int len = buffer.getInt();
                    byte[] bytes = new byte[len];
                    buffer.get(bytes);

                    String message = new String(bytes, StandardCharsets.UTF_8);
                    chatArea.append("Програма А: " + message + "\n");

                    // Скидаємо прапорець
                    buffer.position(0);
                    buffer.put((byte) 0);
                }
            });
            timer.start();

            frame.setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}