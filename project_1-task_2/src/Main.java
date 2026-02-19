import java.util.Scanner;

public class Main {

    // Reads an integer >= 1.
    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int x = Integer.parseInt(line);
                if (x >= 1) return x;
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Invalid input. Please enter an integer >= 1.");
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Scanner scanner = new Scanner(System.in);

        // User inputs: R readers, W writers, N readers per batch.
        int R = readPositiveInt(scanner, "Enter R (number of readers): ");
        int W = readPositiveInt(scanner, "Enter W (number of writers): ");
        int N = readPositiveInt(scanner, "Enter N (max concurrent readers per batch): ");

        // If N > R, the first batch is smaller and readers finish first.
        if (N > R) {
            System.out.println("Note: N > R, so the reader batch will be size R and then terminate (readers complete).");
        }

        Shared shared = new Shared(R, W, N);

        Thread[] readers = new Thread[R];
        Thread[] writers = new Thread[W];

        // Start all reader threads.
        for (int i = 0; i < R; i++) {
            readers[i] = new ReaderAgent(i + 1, shared);
            readers[i].start();
        }

        // Start all writer threads.
        for (int i = 0; i < W; i++) {
            writers[i] = new WriterAgent(i + 1, shared);
            writers[i].start();
        }

        // Kick off the first reader batch.
        shared.rControl.release(Math.min(N, R));

        // Wait for all threads to finish.
        for (Thread t : readers) {
            t.join();
        }
        for (Thread t : writers) {
            t.join();
        }

        System.out.println("\nAll threads finished.");
    }
}
