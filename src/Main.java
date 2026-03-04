import java.util.Scanner;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.ArrayList;
import java.util.List;

public class Main {

    static class Summator implements Runnable {
        private final int id;
        private final int step;
        private long sum = 0;
        private long count = 0;
        private final AtomicBoolean isRunning = new AtomicBoolean(true);

        public Summator(int id, int step) {
            this.id = id;
            this.step = step;
        }

        public void stop() {
            isRunning.set(false);
        }

        @Override
        public void run() {
            // ПРАВИЛЬНА ЛОГІКА: додаємо фіксований крок
            while (isRunning.get()) {
                sum += step;
                count++;
            }

            synchronized (System.out) {
                System.out.printf("[Потік №%d] Сума: %d | Крок: %d | Кількість доданків: %d | Час: зупинено%n",
                        id, sum, step, count);
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Новий розрахунок ===");
            System.out.print("Вкажіть крок послідовності (ціле число > 0): ");

            if (!scanner.hasNextInt()) break;
            int step = scanner.nextInt();
            scanner.nextLine(); // Очистка буфера

            System.out.println("Вкажіть час роботи для кожного потоку в секундах (через пробіл):");
            String input = scanner.nextLine();

            if (input.trim().isEmpty()) continue;

            String[] timeValues = input.split("\\s+");
            int numThreads = timeValues.length;

            ExecutorService workerExecutor = Executors.newFixedThreadPool(numThreads);
            ScheduledExecutorService timerExecutor = Executors.newScheduledThreadPool(numThreads);

            System.out.println("--- Запуск " + numThreads + " потоків ---");

            for (int i = 0; i < numThreads; i++) {
                try {
                    double seconds = Double.parseDouble(timeValues[i]);
                    int id = i + 1;
                    Summator worker = new Summator(id, step);

                    workerExecutor.submit(worker);
                    timerExecutor.schedule(worker::stop, (long) (seconds * 1000), TimeUnit.MILLISECONDS);

                } catch (NumberFormatException e) {
                    System.err.println("Помилка формату: " + timeValues[i]);
                }
            }

            workerExecutor.shutdown();
            timerExecutor.shutdown();

            try {
                if (workerExecutor.awaitTermination(1, TimeUnit.HOURS)) {
                    System.out.println("\n[OK] Усі потоки завершили обчислення. Очікування наступного вводу...");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        scanner.close();
    }
}