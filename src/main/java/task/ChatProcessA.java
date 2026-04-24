package task;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;

public class ChatProcessA {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Чат - Програма А");
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocation(100, 200);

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
            // Відкриваємо файл на читання та запис
            RandomAccessFile raf = new RandomAccessFile(sharedFile, "rw");
            FileChannel channel = raf.getChannel();
            // Виділяємо 1024 байти для обміну повідомленнями
            MappedByteBuffer buffer = channel.map(FileChannel.MapMode.READ_WRITE, 0, 1024);

            // Очищуємо прапорець при старті першої програми
            buffer.position(0);
            buffer.put((byte) 0);

            // Дія при натисканні кнопки "Надіслати"
            sendButton.addActionListener(e -> {
                String text = inputField.getText();
                if (!text.trim().isEmpty()) {
                    byte[] bytes = text.getBytes(StandardCharsets.UTF_8);

                    // Записуємо довжину (починаючи з 1-го байту) та самі дані
                    buffer.position(1);
                    buffer.putInt(bytes.length);
                    buffer.put(bytes);

                    // Встановлюємо прапорець '1' (відправила Програма А) у 0-й байт
                    buffer.position(0);
                    buffer.put((byte) 1);

                    chatArea.append("Ви: " + text + "\n");
                    inputField.setText("");
                }
            });

            // Таймер для перевірки вхідних повідомлень
            Timer timer = new Timer(100, e -> {
                buffer.position(0);
                byte flag = buffer.get();

                // Якщо прапорець '2', значить повідомлення надіслала Програма Б
                if (flag == 2) {
                    buffer.position(1);
                    int len = buffer.getInt();
                    byte[] bytes = new byte[len];
                    buffer.get(bytes);

                    String message = new String(bytes, StandardCharsets.UTF_8);
                    chatArea.append("Програма Б: " + message + "\n");

                    // Скидаємо прапорець, щоб не читати повідомлення повторно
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