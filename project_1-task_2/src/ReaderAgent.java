import java.util.Random;

class ReaderAgent extends Thread {
    private final int id;
    private final Shared s;
    private final Random rng = new Random();

    public ReaderAgent(int id, Shared s) {
        this.id = id;
        this.s = s;
    }

    // Simulated read latency.
    private void doReadWork() throws InterruptedException {
        Thread.sleep(50 + rng.nextInt(200));
    }

    @Override
    public void run() {
        try {
            s.rControl.acquire();

            s.mutex.acquire();
            if (s.terminate || s.remainingReaders <= 0 || s.remainingWriters <= 0) {
                s.mutex.release();
                return;
            }

            s.remainingReaders--;
            s.readersInBatch++;
            s.mutex.release();

            System.out.println("Reader " + id + " START");
            doReadWork();
            System.out.println("Reader " + id + " END");

            s.mutex.acquire();
            s.readersDoneInBatch++;

            boolean batchFullyDone = (s.readersDoneInBatch == s.readersInBatch);
            boolean batchReachedN = (s.readersInBatch == s.N);

            if (batchFullyDone) {
                // Only allow a writer after a full N-reader batch.
                if (batchReachedN && s.remainingWriters > 0) {
                    s.wControl.release();
                } else {
                    s.terminate = true;
                    s.releaseAllToExit();
                }
            }

            s.mutex.release();
        } catch (InterruptedException ignored) {
        }
    }
}
