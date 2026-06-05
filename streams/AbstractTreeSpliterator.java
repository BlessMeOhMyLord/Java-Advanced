package info.kgeorgiy.ja.Seleznev.streams;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;

public abstract class AbstractTreeSpliterator<T, N> implements Spliterator<T> {
    protected Deque<N> deque;
    AbstractTreeSpliterator (N tree) {
        deque = new ArrayDeque<>();
        deque.push(tree);
    }

    AbstractTreeSpliterator (Deque <N> deque_) {
        deque = deque_;
    }

    protected abstract boolean isLeafe(N element);

    protected abstract void tryAdvanceAction();

    protected abstract void actionAccept(Consumer<? super T> action, N element);

    protected boolean preTryAdvance(Consumer<? super T> action) {
        return false;
    }

    protected void updateSize() {}

    @Override
    public boolean tryAdvance(Consumer<? super T> action) {
        if (preTryAdvance(action)) {
            updateSize();
            return true;
        }
        while (!deque.isEmpty() && !isLeafe(deque.getFirst())) {
            tryAdvanceAction();
        }
        if (deque.isEmpty()) return false;
        actionAccept(action, deque.pop());
        updateSize();
        return true;
    }

    protected abstract Spliterator<T> newSpliterator(Deque<N> deque_);

    @Override
    public Spliterator<T> trySplit() {
        // :NOTE: Spliterators.AbstractSpliterator
        if (deque.isEmpty()) {
            return null;
        }
        Deque<N> deque_ =new ArrayDeque<>();
        deque_.push(deque.pop());
        return newSpliterator(deque_);
    }

    @Override
    public abstract int characteristics();
}
