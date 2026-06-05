package info.kgeorgiy.ja.Seleznev.iterative;

import info.kgeorgiy.java.advanced.iterative.ListIP;
import info.kgeorgiy.java.advanced.iterative.NewListIP;
import info.kgeorgiy.java.advanced.mapper.ParallelMapper;

import java.util.*;
import java.util.function.*;

public class IterativeParallelism implements NewListIP {
    private final ParallelMapper mapper;
    public IterativeParallelism(ParallelMapper mapper_) {
        mapper = mapper_;
    }
    public IterativeParallelism() {
        this(null);
    }

    private static final class StepList<T> extends AbstractList<T> {
        private final List<? extends T> list;
        private final int step;

        private StepList(List<? extends T> list_, int step_) {
            list = list_;
            step = step_;
        }

        @Override
        public T get(int index) {
            return list.get(realIndex(index));
        }

        @Override
        public int size() {
            return (list.size() + step - 1) / step;
        }

        public int realIndex(int index) {
            return index * step;
        }
    }

    private <T> List<T> threadsWork(int threads, int n, BiFunction <Integer, Integer, T> threadFunc)
            throws InterruptedException{
        int actualThreads = Math.max(Math.min(threads, n), 1);
        Thread[] workers = new Thread[actualThreads];
        RuntimeException[] errors = new RuntimeException[actualThreads];

        int startRow = 0;
        int elementsPerThread = n / actualThreads;
        int extraElements = n % actualThreads;

        if (mapper != null) {
            List<Integer> list = new ArrayList<>();
            for (int i = 0; i < actualThreads; i++) {
                list.add(i);
            }

            return new ArrayList<>(mapper.map(t -> {
                int from = t * elementsPerThread + Math.min(t, extraElements);
                int to = from + elementsPerThread + (t < extraElements ? 1 : 0);
                return threadFunc.apply(from, to);
            }, list));
        }

        List<T> workerResult = new ArrayList<>(Collections.nCopies(actualThreads, null));
        for (int t = 0; t < actualThreads; t++) {
            int blockSize = elementsPerThread + (t < extraElements ? 1 : 0);
            int from = startRow;
            int to = startRow + blockSize;
            startRow += blockSize;

            int finalT = t;

            workers[t] = Thread.ofPlatform().start(() -> {
                try {
                    workerResult.set(finalT, threadFunc.apply(from, to));
                } catch (RuntimeException e) {
                    errors[finalT] = e;
                }
            });
        }


        InterruptedException interruptedError = null;
        for (Thread worker : workers) {
            while (true)
                try {
                    worker.join();
                    break;
                } catch (InterruptedException e) {
                    if (interruptedError == null) {
                        interruptedError = e;
                    } else {
                        interruptedError.addSuppressed(e);
                    }

                    // :NOTE: worker.interrupt();
                }
        }

        if (interruptedError != null) {
            throw interruptedError;
        }

        RuntimeException error = null;
        for (RuntimeException e : errors) {
            if (e != null ) {
                if (error == null) {
                    error = e;
                } else {
                    error.addSuppressed(e);
                }
            }
        }

        if (error != null) {
            throw error;
        }

        return workerResult;
    }

    private <T> T scalarReduce(int threads, int n, IntFunction<T> init,
                               BiFunction <T, Integer, T> threadOp, BinaryOperator <T> finalOp)
            throws InterruptedException {
        List<T> workerResult = threadsWork(threads, n, (from, to) -> {
            T curr = init.apply(from);
            for (int i = from; i < to; i++) {
                curr = threadOp.apply(curr, i);
            }
            return curr;
        });
        T result = workerResult.getFirst();
        for (int i = 1; i < workerResult.size(); i++) {
            result = finalOp.apply(result, workerResult.get(i));
        }

        return result;
    }

    private <T> List<T> listReduce(int threads, int n, ObjIntConsumer<List<T>> action)
            throws InterruptedException {
        List<List<T>> workerResult = threadsWork(threads, n, (from, to) -> {
            List<T> list = new ArrayList<>();
            for (int i = from; i < to; i++) {
                action.accept(list, i);
            }
            return list;
        });
        List<T> result = new ArrayList<>();
        for (List<T> list : workerResult) {
            result.addAll(list);
        }
        return result;
    }

    @Override
    public <T> int[] indices(int threads, List<? extends T> list, Predicate<? super T> predicate, int step)
            throws InterruptedException {
        StepList<T> stepList = new StepList<>(list, step);
        List<Integer> result = listReduce(threads, stepList.size(), (listThread, i) -> {
            if (predicate.test(stepList.get(i))) {
                listThread.add(stepList.realIndex(i));
            }
        });

        return result.stream().mapToInt(Integer::intValue).toArray();
    }

    @Override
    public <T> List<T> filter(int threads, List<? extends T> list, Predicate<? super T> predicate, int step)
            throws InterruptedException {
        StepList<T> stepList = new StepList<>(list, step);
        return listReduce(threads, stepList.size(), (listThread, i) -> {
            if (predicate.test(stepList.get(i))) {
                listThread.add(stepList.get(i));
            }
        });
    }

    @Override
    public <T, U> List<U> map(int threads, List<? extends T> list, Function<? super T, ? extends U> function, int step)
            throws InterruptedException {
        StepList<T> stepList = new StepList<>(list, step);
        return listReduce(threads, stepList.size(),
                (listThread, i) -> listThread.add(function.apply(stepList.get(i))));
    }

    @Override
    public <T> int argMax(int threads, List<T> list, Comparator<? super T> comparator, int step)
            throws InterruptedException {
        StepList<T> stepList = new StepList<>(list, step);
        BinaryOperator <Integer> op = (curr, i) ->
                comparator.compare(stepList.get(curr), stepList.get(i)) < 0 ? i : curr;
        return stepList.realIndex(scalarReduce(threads, stepList.size(), from -> from, op, op));
    }

    @Override
    public <T> int argMin(int threads, List<T> list, Comparator<? super T> comparator, int step)
            throws InterruptedException {
        StepList<T> stepList = new StepList<>(list, step);
        BinaryOperator <Integer> op = (curr, i) ->
                comparator.compare(stepList.get(curr), stepList.get(i)) > 0 ? i : curr;
        return stepList.realIndex(scalarReduce(threads, stepList.size(), from -> from, op, op));
    }

    @Override
    public <T> int indexOf(int threads, List<T> list, Predicate<? super T> predicate, int step)
            throws InterruptedException {
        StepList<T> stepList = new StepList<>(list, step);
        return scalarReduce(threads, stepList.size(), _ -> -1,
                (curr, i) -> curr != -1 ? curr : predicate.test(stepList.get(i)) ?
                        stepList.realIndex(i) : curr,
                (curr, i) -> curr != -1 ? curr : i);
    }

    @Override
    public <T> int lastIndexOf(int threads, List<T> list, Predicate<? super T> predicate, int step)
            throws InterruptedException {
        StepList<T> stepList = new StepList<>(list, step);
        return scalarReduce(threads, stepList.size(), _ -> -1, (curr, i) ->
                predicate.test(stepList.get(i)) ? stepList.realIndex(i) : curr, Math::max);
    }

    @Override
    public <T> long sumIndices(int threads, List<? extends T> list, Predicate<? super T> predicate, int step)
            throws InterruptedException {
        StepList<T> stepList = new StepList<>(list, step);
        return scalarReduce(threads, stepList.size(), _ -> 0L,
                (curr, i) ->
                        predicate.test(stepList.get(i)) ? curr + stepList.realIndex(i) : curr, Long::sum);
    }

    @Override
    public <T> int[] indices(int threads, List<? extends T> list, Predicate<? super T> predicate) throws InterruptedException {
        return indices(threads, list, predicate, 1);
    }

    @Override
    public <T> List<T> filter(int threads, List<? extends T> list, Predicate<? super T> predicate) throws InterruptedException {
        return filter(threads, list, predicate, 1);
    }

    @Override
    public <T, U> List<U> map(int threads, List<? extends T> list, Function<? super T, ? extends U> function) throws InterruptedException {
        return map(threads, list, function, 1);
    }

    @Override
    public <T> int argMax(int threads, List<T> list, Comparator<? super T> comparator) throws InterruptedException {
        return argMax(threads, list, comparator, 1);
    }

    @Override
    public <T> int argMin(int threads, List<T> list, Comparator<? super T> comparator) throws InterruptedException {
        return argMin(threads, list, comparator, 1);
    }

    @Override
    public <T> int indexOf(int threads, List<T> list, Predicate<? super T> predicate) throws InterruptedException {
        return indexOf(threads, list, predicate, 1);
    }

    @Override
    public <T> int lastIndexOf(int threads, List<T> list, Predicate<? super T> predicate) throws InterruptedException {
        return lastIndexOf(threads, list, predicate, 1);
    }

    @Override
    public <T> long sumIndices(int threads, List<? extends T> list, Predicate<? super T> predicate) throws InterruptedException {
        return sumIndices(threads, list, predicate, 1);
    }
}
