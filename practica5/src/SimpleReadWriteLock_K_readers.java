/*
 * SimpleReadWriteLock_K_readers.java
 *
 * Candado de lectores/escritores con un monitor global donde a lo más K lectores pueden estar simultáneamente en su sección crítica.
 *
 */

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class SimpleReadWriteLock_K_readers implements ReadWriteLock {
    int readers;             // lectores activos
    final int maxReaders;    // limite K de lectores simultaneos
    boolean writer;          // escritor activo
    Lock lock;
    Condition condition;     // monitor global
    Lock readLock, writeLock;

    public SimpleReadWriteLock_K_readers(int k) {
        if (k <= 0) {
            throw new IllegalArgumentException("K debe ser mayor que 0");
        }
        this.maxReaders = k;
        this.writer = false;
        this.readers = 0;
        this.lock = new ReentrantLock();
        this.readLock = new ReadLock();
        this.writeLock = new WriteLock();
        this.condition = lock.newCondition();
    }

    @Override
    public Lock readLock() {
        return readLock;
    }

    @Override
    public Lock writeLock() {
        return writeLock;
    }

    class ReadLock implements Lock {
        @Override
        public void lock() {
            SimpleReadWriteLock_K_readers.this.lock.lock();
            try {
                while (writer || readers >= maxReaders) {
                    condition.await();
                }
                readers++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                SimpleReadWriteLock_K_readers.this.lock.unlock();
            }
        }

        @Override
        public void unlock() {
            SimpleReadWriteLock_K_readers.this.lock.lock();
            try {
                readers--;
                condition.signalAll();
            } finally {
                SimpleReadWriteLock_K_readers.this.lock.unlock();
            }
        }

        @Override
        public void lockInterruptibly() { throw new UnsupportedOperationException(); }
        @Override
        public boolean tryLock() { throw new UnsupportedOperationException(); }
        @Override
        public boolean tryLock(long time, TimeUnit unit) { throw new UnsupportedOperationException(); }
        @Override
        public Condition newCondition() { throw new UnsupportedOperationException(); }
    }

    class WriteLock implements Lock {
        @Override
        public void lock() {
            SimpleReadWriteLock_K_readers.this.lock.lock();
            try {
                while (readers > 0 || writer) {
                    condition.await();
                }
                writer = true;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                SimpleReadWriteLock_K_readers.this.lock.unlock();
            }
        }

        @Override
        public void unlock() {
            SimpleReadWriteLock_K_readers.this.lock.lock();
            try {
                writer = false;
                condition.signalAll();
            } finally {
                SimpleReadWriteLock_K_readers.this.lock.unlock();
            }
        }

        @Override
        public void lockInterruptibly() { throw new UnsupportedOperationException(); }
        @Override
        public boolean tryLock() { throw new UnsupportedOperationException(); }
        @Override
        public boolean tryLock(long time, TimeUnit unit) { throw new UnsupportedOperationException(); }
        @Override
        public Condition newCondition() { throw new UnsupportedOperationException(); }
    }
}
