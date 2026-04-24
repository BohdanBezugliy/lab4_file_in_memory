package example.standart.ex4_1;

import java.io.File;
import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

public class Program {
    public static void main(String[] args) {
        // Вихідний масив чисел
        int[] mas = { 1, 32, 45, 11, -5, 0, 78, 52 };
        List<Integer> inputMas = new ArrayList<>();

        System.out.println("Масив.");
        for (int i = 0; i < mas.length; i++) {
            System.out.print(mas[i] + " ");
        }

        System.out.println("\nЗіставлений у пам'яті файл з файлу на диску.");

        File file = new File("a1.dta");

        // Виділяємо розмір буфера: кількість елементів * 4 байти (розмір int у Java)
        int bufferSize = mas.length * 4;

        try (RandomAccessFile randomAccessFile = new RandomAccessFile(file, "rw");
             FileChannel fileChannel = randomAccessFile.getChannel()) {

            // Створюємо відображення файлу в пам'яті (Режим Читання/Запису)
            MappedByteBuffer buffer = fileChannel.map(FileChannel.MapMode.READ_WRITE, 0, bufferSize);

            // Записуємо дані у файл (аналог BinaryWriter)
            for (int i : mas) {
                buffer.putInt(i);
            }

            System.out.println("\nФайл на диску створений та дані записані.");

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

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}