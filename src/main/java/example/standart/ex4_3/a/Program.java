package example.standart.ex4_3.a;

import java.io.File;
import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;

public class Program {
    public static void main(String[] args) {
        System.out.println("\t\tПроцес А.");

        // Файли для імітації спільної пам'яті та глобального м'ютекса
        File sharedFile = new File("shared_memory.dat");
        File lockFile = new File("sync.lock");

        try (RandomAccessFile raf = new RandomAccessFile(sharedFile, "rw");
             FileChannel channel = raf.getChannel();
             RandomAccessFile lockRaf = new RandomAccessFile(lockFile, "rw");
             FileChannel lockChannel = lockRaf.getChannel()) {

            System.out.println("Створюється м'ютекс (через FileLock).");
            // Захоплюємо блокування (аналог new Mutex(true, ...))
            FileLock lock = lockChannel.lock();

            System.out.println("Зіставлений у пам'яті файл.");
            // Виділяємо 10000 байт
            MappedByteBuffer buffer = channel.map(FileChannel.MapMode.READ_WRITE, 0, 10000);

            System.out.println("Запис даних.");
            buffer.position(0);
            buffer.put((byte) 1); // 1 символізує true

            // Відпускаємо блокування, щоб Процес В міг отримати доступ
            lock.release();

            System.out.println("Запуск процеса В...");

            // --- БЛОК АВТОМАТИЧНОГО ЗАПУСКУ ---
            try {
                // УВАГА: Замініть "шлях_до_папки_з_процесом_B" на реальний шлях до скомпільованого класу Процесу В!
                // Якщо класи лежать у різних папках, вкажіть шлях до папки Процесу В.
                ProcessBuilder pb = new ProcessBuilder("java", "-cp",
                        System.getProperty("java.class.path"), "example.ex4_3.b.Program");
                pb.inheritIO(); // Перенаправляємо вивід, щоб бачити логи Процесу В тут
                Process procB = pb.start();

                System.out.println("Процес В запущено. Очікування завершення...");
                procB.waitFor(); // Процес А чекає, поки Процес В повністю відпрацює

            } catch (Exception e) {
                System.out.println("Помилка запуску процесу В: " + e.getMessage());
            }
            // ----------------------------------

            // Знову чекаємо на блокування (щоб безпечно прочитати результати)
            lock = lockChannel.lock();

            buffer.position(0);
            boolean procAValue = buffer.get() != 0;
            boolean procBValue = buffer.get() != 0;

            System.out.println("Процес А передав: " + (procAValue ? "True" : "False"));
            System.out.println("Процес В передав: " + (procBValue ? "True" : "False"));

            lock.release();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}