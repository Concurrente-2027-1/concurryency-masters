import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ExecSimpleReadWriteLock_K_readers {
    static AtomicInteger activeReaders = new AtomicInteger(0);
    static AtomicInteger activeWriters = new AtomicInteger(0);

    private static void taskR(SimpleReadWriteLock_K_readers rw) {
        String threadName = Thread.currentThread().getName();
        rw.readLock().lock();
        try {
            int r = activeReaders.incrementAndGet();
            System.out.println("Lector entró (" + threadName + ") | Lectores activos: " + r);
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            int r = activeReaders.decrementAndGet();
            System.out.println("Lector salió (" + threadName + ") | Lectores activos: " + r);
            rw.readLock().unlock();
        }
    }

    private static void taskW(SimpleReadWriteLock_K_readers rw) {
        String threadName = Thread.currentThread().getName();
        rw.writeLock().lock();
        try {
            int w = activeWriters.incrementAndGet();
            System.out.println("Escritor entró (" + threadName + ") | Escritores activos: " + w);
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            int w = activeWriters.decrementAndGet();
            System.out.println("Escritor salió (" + threadName + ") | Escritores activos: " + w);
            rw.writeLock().unlock();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int k = 2; // Maximo 2 lectores simultaneos
        SimpleReadWriteLock_K_readers rwLock = new SimpleReadWriteLock_K_readers(k);
        ExecutorService executor = Executors.newFixedThreadPool(6);

        for (int i = 0; i < 4; i++) {
            executor.execute(() -> taskR(rwLock));
        }
        executor.execute(() -> taskW(rwLock));
        for (int i = 0; i < 4; i++) {
            executor.execute(() -> taskR(rwLock));
        }
        executor.execute(() -> taskW(rwLock));

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);
    }
}