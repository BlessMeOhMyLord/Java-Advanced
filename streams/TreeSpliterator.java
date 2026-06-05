package info.kgeorgiy.ja.Seleznev.streams;

import info.kgeorgiy.java.advanced.streams.Trees;

import java.util.Deque;
import java.util.Spliterator;
import java.util.function.Consumer;

public abstract class TreeSpliterator<T, N> extends AbstractTreeSpliterator<T, N>{
    TreeSpliterator(N tree) {
        super(tree);
    }

    TreeSpliterator(Deque<N> deque_) {
        super(deque_);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void actionAccept(Consumer<? super T> action, N element) {
        action.accept(((Trees.Leaf<T>) element).value());
    }

    @Override
    public int  characteristics() {
        return Spliterator.ORDERED | Spliterator.IMMUTABLE | Spliterator.SIZED | Spliterator.SUBSIZED;
    }

    @Override
    public long getExactSizeIfKnown(){
        return (deque.size()==1 && isLeafe(deque.getFirst())) ? 1 : -1;
    }

    public long estimateSize() {
        return getExactSizeIfKnown();
    }
}
