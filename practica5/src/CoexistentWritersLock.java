import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantLock;

public class CoexistentWritersLock implements ReadWriteLock {
    int readAcquires; 
    int readReleases; 
    int writers; // Ahora es un contador en lugar de un boolean
    Lock metaLock;    
    Condition condition;
    Lock readLock;    
    Lock writeLock;   
    
    public CoexistentWritersLock() {
        readAcquires = 0;
        readReleases = 0;
        writers = 0;
        metaLock = new ReentrantLock();
        condition = metaLock.newCondition();
        readLock = new ReadLock();
        writeLock = new WriteLock();
    }
    
    public Lock readLock() { return readLock; }
    public Lock writeLock() { return writeLock; }
    
    private class ReadLock implements Lock {
        public void lock() {
            metaLock.lock();
            try {
                // Un lector espera si hay al menos un escritor activo o esperando
                while (writers > 0) {
                    try { condition.await(); } 
                    catch (InterruptedException ex) {}
                }
                readAcquires++;
            } finally { metaLock.unlock(); }
        }
        
        public void unlock() {
            metaLock.lock();
            try {
                readReleases++;
                // Si es el ultimo lector, despierta a los escritores que esperan
                if (readAcquires == readReleases)
                    condition.signalAll();
            } finally { metaLock.unlock(); }
        }
        
        // Metodos omitidos de la interfaz Lock...
        public void lockInterruptibly() throws InterruptedException { throw new UnsupportedOperationException(); }
        public boolean tryLock() { throw new UnsupportedOperationException(); }
        public boolean tryLock(long time, java.util.concurrent.TimeUnit unit) throws InterruptedException { throw new UnsupportedOperationException(); }
        public Condition newCondition() { throw new UnsupportedOperationException(); }
    }
    
    private class WriteLock implements Lock {
        public void lock() {
            metaLock.lock();
            try {
                // 1. Levanta la mano y se suma a la cuenta de escritores
                writers++;
                
                // 2. Solo espera a que salgan los lectores actuales
                while (readAcquires != readReleases) {
                    try { condition.await(); } 
                    catch (InterruptedException e) {}
                }
            } finally { metaLock.unlock(); }
        }
        
        public void unlock() {
            metaLock.lock();
            try {
                writers--;
                // Si es el ultimo escritor en salir, despierta a los lectores
                if (writers == 0)
                    condition.signalAll();
            } finally { metaLock.unlock(); }
        }
        
        // Metodos omitidos de la interfaz Lock...
        public void lockInterruptibly() throws InterruptedException { throw new UnsupportedOperationException(); }
        public boolean tryLock() { throw new UnsupportedOperationException(); }
        public boolean tryLock(long time, java.util.concurrent.TimeUnit unit) throws InterruptedException { throw new UnsupportedOperationException(); }
        public Condition newCondition() { throw new UnsupportedOperationException(); }
    }
}