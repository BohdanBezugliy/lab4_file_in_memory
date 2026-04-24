package example.modified.ex4_2;

import java.io.File;
import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Program {
    public static void main(String[] args) {
        // Вихідний масив
        String[] strings = {"Мама", "мила", "раму.", "Тато", "мив", "авто."};
        String text = String.join(" ", strings);
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);

        System.out.println("Масив.");
        System.out.println(Arrays.toString(strings));

        System.out.println("\nНепостійний зіставлений у пам'яті файл.");

        try {
            // Створюємо тимчасовий файл для імітації непостійного відображення
            File tempFile = File.createTempFile("n_file", ".tmp");
            // Вказуємо системі автоматично видалити цей файл після завершення програми
            tempFile.deleteOnExit();

            // Виділяємо розмір буфера
            int bufferSize = bytes.length;

            try (RandomAccessFile randomAccessFile = new RandomAccessFile(tempFile, "rw");
                 FileChannel fileChannel = randomAccessFile.getChannel()) {

                // Створюємо відображення файлу в пам'яті
                MappedByteBuffer buffer = fileChannel.map(FileChannel.MapMode.READ_WRITE, 0, bufferSize);

                // Записуємо дані у файл
                for (byte b : bytes) {
                    buffer.put(b);
                }

                // Переміщуємо курсор буфера на початок для зчитування
                buffer.position(0);

                // Зчитуємо дані з відображеного файлу
                // Виводимо зчитані дані
                byte[] res = new byte[bufferSize];
                for (int i = 0; i < bufferSize; i++) {
                    res[i] = buffer.get(i);
                }
                System.out.println(new String(res, StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}