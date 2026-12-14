import java.util.concurrent.CountDownLatch;

public class Demo {
    static int count = 0;

    public static void main(String[] args) throws Exception {
        int threads = 10;
        int loops = 100000;
        int expected = threads * loops;

        for (int round = 1; round <= 5; round++) {
            count = 0;
            CountDownLatch start = new CountDownLatch(1);
            CountDownLatch done = new CountDownLatch(threads);

            for (int i = 0; i < threads; i++) {
                new Thread(() -> {
                    try {
                        start.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    for (int j = 0; j < loops; j++) {
                        count++;
                    }
                    done.countDown();
                }).start();
            }

            start.countDown();
            done.await();
            System.out.println("round " + round + " -> count = " + count
                    + "  (expected " + expected + ", lost " + (expected - count) + ")");
        }
    }
}
