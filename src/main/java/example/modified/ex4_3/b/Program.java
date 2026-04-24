package example.modified.ex4_3.b;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;

public class Program {
    public static void main(String[] args) {
        File sharedFile = new File("shared_memory.dat");
        File lockFile = new File("sync.lock");

        if (!sharedFile.exists()) {
            System.out.println("Непостійний зіставлений у пам'яті файл не існує! Запустить процес А першим!");
            return;
        }

        try (RandomAccessFile raf = new RandomAccessFile(sharedFile, "rw");
             FileChannel channel = raf.getChannel();
             RandomAccessFile lockRaf = new RandomAccessFile(lockFile, "rw");
             FileChannel lockChannel = lockRaf.getChannel()) {

            System.out.println("\t\tПроцес В.");
            System.out.println("Відкривається м'ютекс.");

            // Чекаємо, поки Процес А відпустить блокування (аналог mutex.WaitOne())
            FileLock lock = lockChannel.lock();

            System.out.println("Зіставлений у пам'яті файл.");
            // Отримуємо доступ до пам'яті
            MappedByteBuffer buffer = channel.map(FileChannel.MapMode.READ_WRITE, 0, 10000);

            System.out.println("Запис даних.");
            buffer.position(1); // Ставимо курсор на другий байт (індекс 1), щоб не затерти дані Процесу А
            buffer.put((byte) 0); // 0 символізує false

            // Відпускаємо блокування
            lock.release();

        } catch (FileNotFoundException e) {
            System.out.println("Файл не знайдено.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}