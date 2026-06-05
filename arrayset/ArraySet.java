package info.kgeorgiy.ja.Seleznev.arrayset;

import java.util.*;

public class ArraySet<E> extends AbstractSet<E> implements NavigableSet<E>{
    private final List<E> list;
    private final Comparator<? super E> comparator;

    public ArraySet(Collection<E> list, Comparator<? super E> comparator) {
        TreeSet<E> templTreeSet = new TreeSet<>(comparator);
        templTreeSet.addAll(list);
        this.list = Collections.unmodifiableList(new ArrayList<>(templTreeSet));
        this.comparator = comparator;
    }

    public ArraySet(Collection<E> list) {
        this(list, null);
    }

    public ArraySet() {
        this(List.of(), null);
    }

    public ArraySet(Comparator<? super E> comparator) {
        this(List.of(), comparator);
    }

    private ArraySet(List<E> list, Comparator<? super E> comparator) {
        this.list = list;
        this.comparator = comparator;
    }

    // note -- you can make compare without unchecked cast
    private int compare(E e1, E e2) {
        return Collections.reverseOrder(Collections.reverseOrder(comparator)).compare(e1, e2);
    }

    private int lowerBound(E e) {
        int i = Collections.binarySearch(list, e, comparator);
        return i >= 0 ? i : -i - 1;
    }

    private int upperBound(E e) {
        int i = Collections.binarySearch(list, e, comparator);
        return i >= 0 ? i + 1 : -i - 1;
    }

    @Override
    public E lower(E e) {
        NavigableSet<E> tmpSet = headSet(e, false);
        return tmpSet.isEmpty() ? null : tmpSet.last();
    }

    @Override
    public E floor(E e) {
        NavigableSet<E> tmpSet = headSet(e, true);
        return tmpSet.isEmpty() ? null : tmpSet.last();
    }

    @Override
    public E ceiling(E e) {
        NavigableSet<E> tmpSet = tailSet(e, true);
        return tmpSet.isEmpty() ? null : tmpSet.first();
    }

    @Override
    public E higher(E e) {
        NavigableSet<E> tmpSet = tailSet(e, false);
        return tmpSet.isEmpty() ? null : tmpSet.first();
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean contains(Object e) {
        int i = lowerBound((E) e);
        return i < list.size() && compare(list.get(i), (E) e) == 0;
    }

    @Override
    public E pollFirst() {
        throw new UnsupportedOperationException();
    }

    @Override
    public E pollLast() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator<E> iterator() {
        return list.iterator();
    }

    @Override
    public boolean add(E e) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(Object o) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(Collection<? extends E> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(Collection<?> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<E> descendingSet() {
        return new ArraySet<>(list.reversed(), Collections.reverseOrder(comparator));
    }

    @Override
    public Iterator<E> descendingIterator() {
        return descendingSet().iterator();
    }

    private NavigableSet<E> customSubSet(int e, int e1) {
        if (e > e1) {
            return new ArraySet<E>(List.of(), comparator);
        }
        return new ArraySet<>(list.subList(e, e1), comparator);
    }

    @Override
    public NavigableSet<E> subSet(E e, boolean b, E e1, boolean b1) {
        if (compare(e, e1) > 0) {
            throw new IllegalArgumentException();
        }
        return customSubSet(
                b ? lowerBound(e) : upperBound(e),
                b1 ? upperBound(e1) : lowerBound(e1));
    }

    @Override
    public NavigableSet<E> headSet(E e, boolean b) {
        return customSubSet(0, b ? upperBound(e) : lowerBound(e));
    }

    @Override
    public NavigableSet<E> tailSet(E e, boolean b) {
        return customSubSet(b ? lowerBound(e) : upperBound(e), list.size());
    }

    @Override
    public Comparator<? super E> comparator() {
        return comparator;
    }

    @Override
    public SortedSet<E> subSet(E e, E e1) {
        return subSet(e, true, e1, false);
    }

    @Override
    public SortedSet<E> headSet(E e) {
        return headSet(e, false);
    }

    @Override
    public SortedSet<E> tailSet(E e) {
        return tailSet(e, true);
    }

    @Override
    public E first() {
        return list.getFirst();
    }

    @Override
    public E last() {
        return list.getLast();
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }
}


// MacBook-Pro-dmitriy-4:test erzherzog$ ./tuna.sh ht Seleznev_Nikita arrayset
//java-advancedjava-advanced
//java-advanced homework-testjava-advanced homework-test
//Committing __current-repo
//On branch main
//Your branch is up to date with 'origin/main'.
//
//nothing to commit, working tree clean
//Pushing __current-repo
//Everything up-to-date
//Cloning to __local/git/Seleznev_Nikita
//Cloning into '__local/git/Seleznev_Nikita'...
//remote: Enumerating objects: 84, done.
//remote: Counting objects: 100% (84/84), done.
//remote: Compressing objects: 100% (49/49), done.
//remote: Total 84 (delta 24), reused 0 (delta 0)
//Unpacking objects: 100% (84/84), 9.79 KiB | 222.00 KiB/s, done.
//Removing __current-repo
//Copying __local/git/Seleznev_Nikita to __current-repo
//commit f7097d77a3aad28ccfac11f8df9d02a05eec070e
//Author: Nikita Seleznev <inikita42@yandex.ru>
//Date:   Fri Feb 20 12:55:18 2026 +0300
//
//    choto tam 2
//Compiling 1 Java sources
//LinuxDockerSandbox[NATIVE]: Exec compile
//Test: running
//LinuxDockerSandbox[NATIVE]: Exec test
//>>> NavigableSetTest NavigableSet for info.kgeorgiy.ja.Seleznev.arrayset.ArraySet
//    === test01_implements()
//        test01_implements() done in 6ms
//    === test02_constructors()
//        test02_constructors() done in 1ms
//    === test03_empty()
//        test03_empty() done in 1ms
//    === test03_naturalOrder()
//        test03_naturalOrder() done in 6ms
//    === test04_externalOrder()
//        test04_externalOrder() done in 5ms
//    === test05_constructorPerformance()
//        constructor performance
//            Done in 121ms
//        test05_constructorPerformance() done in 223ms
//    === test10_contains()
//        test10_contains() done in 20ms
//    === test11_containsPerformance()
//        contains performance
//            Done in 136ms
//        test11_containsPerformance() done in 270ms
//    === test12_containsAll()
//        test12_containsAll() done in 13ms
//    === test21_comparator()
//        test21_comparator() done in 2ms
//    === test22_headSet()
//        test22_headSet() done in 33ms
//    === test23_tailSet()
//        test23_tailSet() done in 14ms
//    === test24_subSet()
//        test24_subSet() done in 120ms
//    === test25_first()
//        test25_first() done in 1ms
//    === test26_last()
//        test26_last() done in 1ms
//    === test27_iterator()
//        test27_iterator() done in 1ms
//    === test31_lower()
//        test31_lower() done in 6ms
//    === test32_ceiling()
//        test32_ceiling() done in 4ms
//    === test33_higher()
//        test33_higher() done in 6ms
//    === test34_floor()
//        test34_floor() done in 5ms
//    === test35_navigableTailSet()
//        test35_navigableTailSet() done in 18ms
//    === test36_navigableHeadSet()
//        test36_navigableHeadSet() done in 20ms
//    === test37_navigableSubSet()
//        test37_navigableSubSet() done in 477ms
//    === test38_descendingSet()
//        test38_descendingSet() done in 3ms
//    === test41_immutable()
//        test41_immutable() done in 6ms
//    === test42_containsAllPerformance()
//        containsAll performance
//            Done in 120ms
//        test42_containsAllPerformance() done in 246ms
//    === test43_tailSetPerformance()
//        tailSet performance
//            Done in 147ms
//        test43_tailSetPerformance() done in 298ms
//    === test44_headSetPerformance()
//        headSet performance
//            Done in 241ms
//        test44_headSetPerformance() done in 423ms
//    === test71_sequencedFirst()
//        test71_sequencedFirst() done in 7ms
//    === test72_sequencedLast()
//        test72_sequencedLast() done in 5ms
//    === test73_reversed()
//        test73_reversed() done in 13ms
//    === test74_reversedPerformance()
//        reversed performance
//            Done in 96ms
//        test74_reversedPerformance() done in 213ms
//    ERROR: Test NavigableSetTest.test41_immutable() failed: removeAll[comparator = AllEqual.nullsFirst, elements = [null]] ==> Unexpected exception type thrown, expected: <java.lang.UnsupportedOperationException> but was: <java.lang.NullPointerException>
//
//    org.opentest4j.AssertionFailedError: removeAll[comparator = AllEqual.nullsFirst, elements = [null]] ==> Unexpected exception type thrown, expected: <java.lang.UnsupportedOperationException> but was: <java.lang.NullPointerException>
//        at org.junit.jupiter.api@5.10.2/org.junit.jupiter.api.AssertionFailureBuilder.build(AssertionFailureBuilder.java:151)
//        at org.junit.jupiter.api@5.10.2/org.junit.jupiter.api.AssertThrows.assertThrows(AssertThrows.java:67)
//        at org.junit.jupiter.api@5.10.2/org.junit.jupiter.api.AssertThrows.assertThrows(AssertThrows.java:39)
//        at org.junit.jupiter.api@5.10.2/org.junit.jupiter.api.Assertions.assertThrows(Assertions.java:3131)
//        at info.kgeorgiy.java.advanced.arrayset/info.kgeorgiy.java.advanced.arrayset.BaseSetTest$SetPair.testUnsupported(BaseSetTest.java:249)
//        at info.kgeorgiy.java.advanced.arrayset/info.kgeorgiy.java.advanced.arrayset.NavigableSetTest.lambda$test41_immutable$0(NavigableSetTest.java:135)
//        at info.kgeorgiy.java.advanced.arrayset/info.kgeorgiy.java.advanced.arrayset.BaseSetTest.lambda$test$0(BaseSetTest.java:111)
//        at java.base/java.lang.Iterable.forEach(Iterable.java:75)
//        at info.kgeorgiy.java.advanced.arrayset/info.kgeorgiy.java.advanced.arrayset.BaseSetTest.test(BaseSetTest.java:110)
//        at info.kgeorgiy.java.advanced.arrayset/info.kgeorgiy.java.advanced.arrayset.NavigableSetTest.test41_immutable(NavigableSetTest.java:121)
//        at java.base/java.lang.reflect.Method.invoke(Method.java:565)
//        at java.base/java.util.ArrayList.forEach(ArrayList.java:1604)
//        at java.base/java.util.ArrayList.forEach(ArrayList.java:1604)
//    Caused by: java.lang.NullPointerException
//        at java.base/java.util.Objects.requireNonNull(Objects.java:220)
//        at java.base/java.util.ImmutableCollections$List12.<init>(ImmutableCollections.java:583)
//        at java.base/java.util.List.of(List.java:935)
//        at info.kgeorgiy.java.advanced.arrayset/info.kgeorgiy.java.advanced.arrayset.NavigableSetTest.lambda$test41_immutable$5(NavigableSetTest.java:135)
//        at info.kgeorgiy.java.advanced.arrayset/info.kgeorgiy.java.advanced.arrayset.BaseSetTest$SetPair.lambda$testUnsupported$0(BaseSetTest.java:251)
//        at org.junit.jupiter.api@5.10.2/org.junit.jupiter.api.AssertThrows.assertThrows(AssertThrows.java:53)
//        ... 11 more
//ERROR: Test: failed