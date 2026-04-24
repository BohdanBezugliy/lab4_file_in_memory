package example.modified.ex4_1;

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
        // Вихідний масив, як у прикладі 4.1
        String[] strings = {"Мама", "мила", "раму.", "Тато", "мив", "авто."};
        String text = String.join(" ", strings);
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);

        System.out.println("Масив.");
        System.out.println(Arrays.toString(strings));

        System.out.println("\nЗіставлений у пам'яті файл з файлу на диску.");

        File file = new File("a2.dta");


        try (RandomAccessFile randomAccessFile = new RandomAccessFile(file, "rw");
             FileChannel fileChannel = randomAccessFile.getChannel()) {

            // Створюємо відображення файлу в пам'яті (Режим Читання/Запису)
            MappedByteBuffer buffer = fileChannel.map(FileChannel.MapMode.READ_WRITE, 0, bytes.length);

            // Записуємо дані у файл (аналог BinaryWriter)
            for (byte i : bytes) {
                buffer.put(i);
            }

            System.out.println("\nФайл на диску створений та дані записані.");

            // Переміщуємо курсор буфера на початок для зчитування
            buffer.position(0);

            // Зчитуємо дані з відображеного файлу
            byte[] result = new byte[buffer.limit()];
            for (int i = 0; i < bytes.length; i++) {
                result[i] = buffer.get(i);
            }

            // Виводимо зчитані дані
            System.out.println(new String(result, StandardCharsets.UTF_8));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}