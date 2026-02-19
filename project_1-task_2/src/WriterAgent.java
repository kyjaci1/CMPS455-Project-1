import java.util.Random;

class WriterAgent extends Thread {
    private final int id;
    private final Shared s;
    private final Random rng = new Random();

    public WriterAgent(int id, Shared s) {
        this.id = id;
        this.s = s;
    }

    // Simulated coordination latency (represents "writing" work).
    private void doWriteWork() throws InterruptedException {
        Thread.sleep(80 + rng.nextInt(200));
    }

    @Override
    public void run() {
        try {
            s.wControl.acquire();

            s.mutex.acquire();
            if (s.terminate || s.remainingWriters <= 0 || s.remainingReaders <= 0) {
                s.mutex.release();
                return;
            }

            s.remainingWriters--;
            s.mutex.release();

            System.out.println("Writer " + id + " START");
            doWriteWork();
            System.out.println("Writer " + id + " END");

            s.mutex.acquire();

            // Reset batch counters before starting the next reader batch.
            s.readersInBatch = 0;
            s.readersDoneInBatch = 0;

            if (s.remainingReaders <= 0 || s.remainingWriters <= 0) {
                s.terminate = true;
                s.releaseAllToExit();
                s.mutex.release();
                return;
            }

            // Admit the next reader batch up to N readers.
            int permits = Math.min(s.N, s.remainingReaders);
            s.rControl.release(permits);

            s.mutex.release();
        } catch (InterruptedException ignored) {
        }
    }
}
