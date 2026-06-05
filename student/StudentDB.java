package info.kgeorgiy.ja.Seleznev.student;

import info.kgeorgiy.java.advanced.student.*;

import java.util.*;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.*;


public class StudentDB implements GroupQuery {
    private final Comparator<Student> BY_NAME = Comparator.comparing(Student::lastName, Comparator.reverseOrder())
            .thenComparing(Student::firstName, Comparator.reverseOrder()).thenComparing(Student::id);
    private final Comparator<Student> byId = Comparator.comparing(Student::id); // :NOTE: naming

    private List<Group> getGroups(Collection<Student> students, Comparator<Student> cmp) {
        return students.stream().collect(Collectors.groupingBy(Student::groupName, TreeMap::new, Collectors.toList()))
                .entrySet().stream().map(g -> new Group(g.getKey(), g.getValue().stream().sorted(cmp).toList()))
                .toList();
    }

    @Override
    public List<Group> getGroupsByName(Collection<Student> students) {
        return getGroups(students, BY_NAME);
    }

    @Override
    public List<Group> getGroupsById(Collection<Student> students) {
        return getGroups(students, byId);
    }

    private GroupName getLargestGroup(Collection<Student> students, Collector<Student, ?,
            Map<GroupName, Long>> collector, Comparator<Map.Entry<GroupName, Long>> cmp) {
        return students.stream().collect(collector).entrySet().stream().max(cmp).map(Map.Entry::getKey).orElse(null);
    }

    @Override
    public GroupName getLargestGroup(Collection<Student> students) {
        return getLargestGroup(students, Collectors.groupingBy(Student::groupName, Collectors.counting()),
                Map.Entry.<GroupName, Long>comparingByValue().thenComparing(Map.Entry.comparingByKey()));
    }

    @Override
    public GroupName getLargestGroupFirstName(Collection<Student> students) {
        return getLargestGroup(students, Collectors.groupingBy(Student::groupName, Collectors.collectingAndThen(
                Collectors.mapping(Student::firstName, Collectors.toSet()), x -> (long) x.size())),
                Map.Entry.<GroupName, Long>comparingByValue().thenComparing(Map.Entry::getKey, Comparator.reverseOrder()));
    }

    private <T> List<T> getList(List<Student> students, Function<Student, T> mapper) {
        return students.stream().map(mapper).toList();
    }

    @Override
    public List<String> getFirstNames(List<Student> students) {
        return getList(students, Student::firstName);
    }

    @Override
    public List<String> getLastNames(List<Student> students) {
        return getList(students, Student::lastName);
    }

    @Override
    public List<GroupName> getGroupNames(List<Student> students) {
        return getList(students, Student::groupName);
    }

    @Override
    public List<String> getFullNames(List<Student> students) {
        return getList(students, s -> s.firstName() + " " + s.lastName());
    }

    @Override
    public Set<String> getDistinctFirstNames(List<Student> students) {
        return new TreeSet<>(getFirstNames(students));
    }

    @Override
    public String getMaxStudentFirstName(List<Student> students) {
        return students.stream().max(Comparator.naturalOrder()).map(Student::firstName).orElse("");
    }

   private List<Student> sortStudent(Collection<Student> students, Comparator<Student> cmp) {
        return students.stream().sorted(cmp).toList();
   }

    @Override
    public List<Student> sortStudentsById(Collection<Student> students) {
        return sortStudent(students, byId);
    }

    @Override
    public List<Student> sortStudentsByName(Collection<Student> students) {
        return sortStudent(students, BY_NAME);
    }

    private List<Student> findStudentsFiltered(Collection<Student> students, Predicate<Student> filter) {
        return students.stream().filter(filter).sorted(BY_NAME).toList();
    }

    @Override
    public List<Student> findStudentsByFirstName(Collection<Student> students, String name) {
        return findStudentsFiltered(students, s -> s.firstName().equals(name));
    }

    @Override
    public List<Student> findStudentsByLastName(Collection<Student> students, String name) {
        return findStudentsFiltered(students, s -> s.lastName().equals(name));
    }

    @Override
    public List<Student> findStudentsByGroup(Collection<Student> students, GroupName group) {
        return findStudentsFiltered(students, s -> s.groupName().equals(group));
    }

    @Override
    public Map<String, String> findStudentNamesByGroup(Collection<Student> students, GroupName group) {
        return students.stream().filter(s -> s.groupName().equals(group))
                .collect(Collectors.toMap(Student::lastName, Student::firstName,
                        BinaryOperator.minBy(String::compareTo)));
    }
}
