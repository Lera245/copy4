import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

public class Main {
    public static void main(String[] args) throws InterruptedException, IOException {
        Path file1 = Path.of("source1.txt");
        Path file2 = Path.of("source2.txt");

        Path copy1 = Path.of("copy1.txt");
        Path copy2 = Path.of("copy2.txt");

        Path copy3 = Path.of("copy3.txt");
        Path copy4 = Path.of("copy4.txt");

        // создание исходных файлов
        StringBuilder text = new StringBuilder();

        for (int i = 0; i < 50000; i++) {
            text.append("Текст для проверки копирования файлов.\n");
        }

        Files.writeString(file1, text.toString());
        Files.writeString(file2, text.toString());

        // последовательное копирование
        long start = System.nanoTime();

        copyFile(file1, copy1);
        copyFile(file2, copy2);

        long end = System.nanoTime();
        long timeSeq = end - start;

        System.out.println("Последовательное копирование:");
        System.out.println("Время выполнения: " + timeSeq / 1_000_000.0 + " мс");

        // параллельное копирование
        AtomicBoolean error = new AtomicBoolean(false);

        Thread thread1 = new Thread(() -> {
            try {
                copyFile(copySource(file1), copy3);
            } catch (IOException e) {
                error.set(true);
                System.out.println("Ошибка: " + e.getMessage());
            }
        });

        Thread thread2 = new Thread(() -> {
            try {
                copyFile(copySource(file2), copy4);
            } catch (IOException e) {
                error.set(true);
                System.out.println("Ошибка: " + e.getMessage());
            }
        });

        start = System.nanoTime();

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        end = System.nanoTime();
        long timePar = end - start;

        System.out.println("\nПараллельное копирование:");
        System.out.println("Время выполнения: " + timePar / 1_000_000.0 + " мс");

        if (!error.get()) {
            System.out.println("\nКопирование завершено успешно!");
        }

        // удаление временных файлов
        Files.deleteIfExists(file1);
        Files.deleteIfExists(file2);
        Files.deleteIfExists(copy1);
        Files.deleteIfExists(copy2);
        Files.deleteIfExists(copy3);
        Files.deleteIfExists(copy4);
    }

    // метод копирования файла
    public static void copyFile(Path source, Path dest) throws IOException {
        try (FileInputStream in = new FileInputStream(source.toFile());
             FileOutputStream out = new FileOutputStream(dest.toFile())) {

            byte[] buffer = new byte[8192];
            int bytes;

            while ((bytes = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytes);
            }
        }
    }

    // возвращает путь к исходному файлу
    public static Path copySource(Path file) {
        return file;
    }
}