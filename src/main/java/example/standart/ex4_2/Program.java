package example.standart.ex4_2;

import java.io.File;
import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

public class Program {
    public static void main(String[] args) {
        // Вихідний масив чисел, як у прикладі 4.2
        int[] mas = { 1, 32, 45, 11, 0, 78, 52 };
        List<Integer> inputMas = new ArrayList<>();

        System.out.println("Масив.");
        for (int i = 0; i < mas.length; i++) {
            System.out.print(mas[i] + " ");
        }

        System.out.println("\nНепостійний зіставлений у пам'яті файл.");

        try {
            // Створюємо тимчасовий файл для імітації непостійного відображення
            File tempFile = File.createTempFile("n_file", ".tmp");
            // Вказуємо системі автоматично видалити цей файл після завершення програми
            tempFile.deleteOnExit();

            // Виділяємо розмір буфера (наприклад, 4096 байт, як у прикладі C#)
            int bufferSize = 4096;

            try (RandomAccessFile randomAccessFile = new RandomAccessFile(tempFile, "rw");
                 FileChannel fileChannel = randomAccessFile.getChannel()) {

                // Створюємо відображення файлу в пам'яті
                MappedByteBuffer buffer = fileChannel.map(FileChannel.MapMode.READ_WRITE, 0, bufferSize);

                // Записуємо дані у файл (аналог BinaryWriter)
                for (int i : mas) {
                    buffer.putInt(i);
                }

                // Переміщуємо курсор буфера на початок для зчитування
                buffer.position(0);

                // Зчитуємо дані з відображеного файлу (аналог BinaryReader)
                for (int i = 0; i < mas.length; i++) {
                    inputMas.add(buffer.getInt());
                }

                // Виводимо зчитані дані
                for (int i : inputMas) {
                    System.out.print(i + " ");
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}