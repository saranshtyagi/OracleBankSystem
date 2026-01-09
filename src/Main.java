import service.BankService;
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(5);

        for(int i=0;i<10;i++) {
            pool.submit(() -> {
                try {
                    BankService.transfer(1, 2, 100);
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            });
        }
        pool.shutdown();
    }
}
