import java.util.concurrent.Semaphore;

class Shared {
    public final int totalReaders;
    public final int totalWriters;
    public final int N; // max readers allowed in one batch

    public int remainingReaders;
    public int remainingWriters;

    public int readersInBatch;
    public int readersDoneInBatch;

    public boolean terminate;

    public final Semaphore mutex;
    public final Semaphore rControl;
    public final Semaphore wControl;

    public Shared(int R, int W, int N) {
        this.totalReaders = R;
        this.totalWriters = W;
        this.N = N;

        this.remainingReaders = R;
        this.remainingWriters = W;

        this.readersInBatch = 0;
        this.readersDoneInBatch = 0;

        this.terminate = false;

        this.mutex = new Semaphore(1, true);
        this.rControl = new Semaphore(0, true);
        this.wControl = new Semaphore(0, true);
    }

    public void releaseAllToExit() {
        rControl.release(totalReaders);
        wControl.release(totalWriters);
    }
}
