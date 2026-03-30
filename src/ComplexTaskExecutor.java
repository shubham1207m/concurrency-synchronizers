import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ComplexTaskExecutor {

    private final int numberOfTasks;

    public ComplexTaskExecutor(int numberOfTasks) {
        this.numberOfTasks = numberOfTasks;
    }

    public void executeTasks(int numberOfTasks) {

        ExecutorService executor = Executors.newFixedThreadPool(numberOfTasks);
        List<Integer> results = new ArrayList<>();

        CyclicBarrier barrier = new CyclicBarrier(numberOfTasks, () -> {
            System.out.println("All tasks reached barrier. Combining results...");
            int sum = results.stream().mapToInt(Integer::intValue).sum();
            System.out.println("Final Result: " + sum);
        });

        for (int i = 1; i <= numberOfTasks; i++) {
            int taskId = i;

            executor.submit(() -> {
                ComplexTask task = new ComplexTask(taskId);

                int result = task.execute();

                synchronized (results) {
                    results.add(result);
                }

                try {
                    barrier.await(); // wait for all threads
                } catch (InterruptedException | BrokenBarrierException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        executor.shutdown();
    }
}