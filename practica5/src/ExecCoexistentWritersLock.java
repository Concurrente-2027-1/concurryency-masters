import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExecCoexistentWritersLock {
    
    private static void taskR(CoexistentWritersLock rw) {
        String threadName = Thread.currentThread().getName();
        try {
            rw.readLock().lock();
            System.out.println("Lector DENTRO de la SC: " + threadName);
            Thread.sleep((long)(Math.random() * 500)); // Simulando trabajo
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            System.out.println("Lector SALIENDO de la SC: " + threadName);
            rw.readLock().unlock();    
        }
    }

    private static void taskW(CoexistentWritersLock rw) {
        String threadName = Thread.currentThread().getName();
        try {
            rw.writeLock().lock();    
            System.out.println("Escritor DENTRO de la SC: " + threadName);
            Thread.sleep((long)(Math.random() * 500)); // Simulando escritura
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            System.out.println("Escritor SALIENDO de la SC: " + threadName);
            rw.writeLock().unlock();    
        }
    }
    
    public static void main(String[] args) {
        CoexistentWritersLock rwLock = new CoexistentWritersLock(); 
        ExecutorService executor = Executors.newFixedThreadPool(6);
        
        // Lanzamos una mezcla de lectores y escritores
        executor.execute(() -> taskR(rwLock)); 
        executor.execute(() -> taskR(rwLock)); 
        
        executor.execute(() -> taskW(rwLock)); 
        executor.execute(() -> taskW(rwLock)); 
        executor.execute(() -> taskW(rwLock));
        
        executor.execute(() -> taskR(rwLock)); 
        
        executor.shutdown();
    }
}
