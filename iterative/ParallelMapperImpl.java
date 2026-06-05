package info.kgeorgiy.ja.Seleznev.iterative;

import info.kgeorgiy.java.advanced.mapper.ParallelMapper;

import java.util.*;
import java.util.function.Function;

public class ParallelMapperImpl implements ParallelMapper {
    private final List<Thread> workers;
    private final Deque<Runnable> queue;
    private volatile boolean closed;

    public ParallelMapperImpl (int threads_) {
        workers = new ArrayList<>();
        queue = new ArrayDeque<>();
        closed = false;

        for (int i = 0; i < threads_; i++) {
            Thread worker = new Thread(this::threadWork);
            workers.add(worker);
            worker.start();
        }
    }

    public ParallelMapperImpl() {
        this(1);
    }

    private void threadWork() throws RuntimeException {
        while (!closed) {
            Runnable task;
            synchronized (queue) {
                while (queue.isEmpty()) {
                    try {
                        queue.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }

                task = queue.removeFirst();
            }

            task.run();
        }
    }

    private static class Counter {
        int count = 0;
    }

    @Override
    public <T, R> List<R> map(Function<? super T, ? extends R> function, List<? extends T> list) throws InterruptedException {
        List<R> result = new ArrayList<>(Collections.nCopies(list.size(), null));
        Counter counter = new Counter();
        final RuntimeException[] exception = {null};

        synchronized (queue) {
            if (closed) {
                throw new IllegalStateException("workers closed");
            }
            for (int i = 0; i < list.size(); i++) {
                int finalI = i;
                queue.addLast(() -> {
                    try {
                        result.set(finalI, function.apply(list.get(finalI)));
                    } catch (RuntimeException e) {
                        synchronized (exception) {
                            if (exception[0] == null) {
                                exception[0] = e;
                            } else {
                                exception[0].addSuppressed(e);
                            }
                        }
                    } finally {
                        synchronized (queue) {
                            if (++counter.count == list.size() || closed) {
                                queue.notifyAll();
                            }
                        }
                    }
                });
            }
            queue.notifyAll();

            while (!closed && counter.count < list.size()) {
                queue.wait();
            }

            if (closed && counter.count < list.size()) {
                throw new IllegalStateException("workers closed");
            }
        }

        if (exception[0] != null) {
            throw exception[0];
        }

        return result;
    }

    @Override
    public void close() {
        closed = true;
        synchronized (queue) {
            queue.notifyAll();
        }
        for (Thread worker : workers) {
            worker.interrupt();
        }
        for (Thread worker : workers) {
            try {
                worker.join();
            } catch (InterruptedException _) {
                worker.interrupt();
            }
        }
    }
}
