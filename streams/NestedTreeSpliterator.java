package info.kgeorgiy.ja.Seleznev.streams;

import info.kgeorgiy.java.advanced.streams.Trees;

import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterator;
import java.util.function.Consumer;

public abstract class NestedTreeSpliterator<T, N> extends AbstractTreeSpliterator<T, N>{
    protected Iterator<T> iter;

    NestedTreeSpliterator(N tree) {
        super(tree);
        iter = null;
    }

    NestedTreeSpliterator(Deque<N> deque_) {
        super(deque_);
        iter = null;
    }

    @Override
    protected boolean preTryAdvance(Consumer<? super T> action) {
        if (iter != null && iter.hasNext()) {
            action.accept(iter.next());
            return true;
        }
        return false;
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void actionAccept(Consumer<? super T> action, N element) {
        iter = ((Trees.Leaf<List<T>>) element).value().iterator();
        action.accept(iter.next());
    }

    @Override
    public long estimateSize() {
        return Long.MAX_VALUE;
    }

    @Override
    public int characteristics() {
        return Spliterator.ORDERED;
    }
}
