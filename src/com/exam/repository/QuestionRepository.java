package com.exam.repository;

import com.exam.model.Question;

import java.io.Serializable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Data access repository for Multiple-Choice Questions, backed by Java Serialization.
 */
public class QuestionRepository {
    private static final String FILE_NAME = "questions.ser";
    private final StorageManager storageManager;
    private final Map<Integer, Question> questions = new ConcurrentHashMap<>();

    public QuestionRepository(StorageManager storageManager) {
        this.storageManager = storageManager;
        loadData();
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        Serializable loaded = storageManager.loadFromFile(FILE_NAME);
        if (loaded instanceof Map<?, ?> loadedMap) {
            loadedMap.forEach((k, v) -> {
                if (k instanceof Integer id && v instanceof Question q) {
                    questions.put(id, q);
                }
            });
        }

        if (questions.isEmpty()) {
            seedDefaultQuestions();
        }
    }

    private void seedDefaultQuestions() {
        // --- Subject: Java Programming ---
        addInternal(new Question(1, "Java Programming",
                "Which feature was officially finalized in Java 17 for pattern matching?",
                List.of("Pattern Matching for switch (Preview)", "Sealed Classes", "Virtual Threads", "Lambda Expressions"),
                2, "Sealed classes were finalized in Java 17 (JEP 409).", 1));

        addInternal(new Question(2, "Java Programming",
                "What is the time complexity of retrieving an element by index in an ArrayList?",
                List.of("O(n)", "O(log n)", "O(1)", "O(n^2)"),
                3, "ArrayList is backed by an array, offering direct O(1) random access.", 1));

        addInternal(new Question(3, "Java Programming",
                "Which interface does java.util.HashMap implement?",
                List.of("java.util.Collection", "java.util.List", "java.util.Map", "java.util.Set"),
                3, "HashMap implements java.util.Map, not java.util.Collection.", 1));

        addInternal(new Question(4, "Java Programming",
                "What happens if an unhandled RuntimeException occurs in a thread?",
                List.of("Program terminates immediately", "The thread terminates, but other threads continue running", "The thread restarts automatically", "Compile-time error"),
                2, "An uncaught runtime exception terminates only that specific thread unless caught by an UncaughtExceptionHandler.", 1));

        addInternal(new Question(5, "Java Programming",
                "Which keyword prevents a class from being inherited in Java?",
                List.of("static", "final", "abstract", "const"),
                2, "Declaring a class as 'final' prohibits subclassing.", 1));

        // --- Subject: Data Structures ---
        addInternal(new Question(6, "Data Structures",
                "Which data structure follows the Last In, First Out (LIFO) principle?",
                List.of("Queue", "Stack", "Binary Tree", "Heap"),
                2, "Stack operates strictly on LIFO (Last In First Out).", 1));

        addInternal(new Question(7, "Data Structures",
                "What is the average time complexity of searching in a Balanced Binary Search Tree (AVL / Red-Black)?",
                List.of("O(1)", "O(log n)", "O(n)", "O(n log n)"),
                2, "Balanced BSTs guarantee O(log n) height and search complexity.", 1));

        addInternal(new Question(8, "Data Structures",
                "Which queue variant allows insertion and deletion from both ends?",
                List.of("PriorityQueue", "Deque (Double Ended Queue)", "Circular Queue", "Simple Queue"),
                2, "Deque allows elements to be inserted and deleted at both ends.", 1));

        addInternal(new Question(9, "Data Structures",
                "What is the worst-case time complexity of QuickSort?",
                List.of("O(n log n)", "O(n)", "O(n^2)", "O(2^n)"),
                3, "QuickSort degrades to O(n^2) when poor pivot selection leads to skewed partitions.", 1));

        addInternal(new Question(10, "Data Structures",
                "Which data structure is primarily used to implement Breadth-First Search (BFS)?",
                List.of("Stack", "Queue", "PriorityQueue", "Set"),
                2, "Breadth-First Search utilizes a Queue to process nodes level-by-level.", 1));

        // --- Subject: SQL & Databases ---
        addInternal(new Question(11, "SQL & Databases",
                "Which SQL clause is used to filter records after aggregation with GROUP BY?",
                List.of("WHERE", "HAVING", "ORDER BY", "FILTER"),
                2, "HAVING filters groups post-aggregation; WHERE filters rows before aggregation.", 1));

        addInternal(new Question(12, "SQL & Databases",
                "What does the 'A' in the ACID transaction properties stand for?",
                List.of("Availability", "Atomicity", "Accuracy", "Authentication"),
                2, "Atomicity ensures all-or-nothing transaction execution.", 1));

        addInternal(new Question(13, "SQL & Databases",
                "Which type of JOIN returns all records from both tables, filling missing matches with NULL?",
                List.of("INNER JOIN", "LEFT JOIN", "RIGHT JOIN", "FULL OUTER JOIN"),
                4, "FULL OUTER JOIN produces combined results from both tables with NULLs for unmatched rows.", 1));

        addInternal(new Question(14, "SQL & Databases",
                "Which normal form eliminates transitive functional dependencies?",
                List.of("1NF", "2NF", "3NF", "BCNF"),
                3, "Third Normal Form (3NF) requires 2NF and removes transitive dependencies.", 1));

        addInternal(new Question(15, "SQL & Databases",
                "Which SQL command is used to remove an entire table structure and its data?",
                List.of("DELETE", "TRUNCATE", "DROP", "ALTER"),
                3, "DROP TABLE removes both table structure and all data permanently.", 1));

        persist();
    }

    private void addInternal(Question q) {
        questions.put(q.getId(), q);
    }

    public synchronized void persist() {
        storageManager.saveToFile(FILE_NAME, new HashMap<>(questions));
    }

    public synchronized int getNextId() {
        return questions.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }

    public Optional<Question> findById(int id) {
        return Optional.ofNullable(questions.get(id));
    }

    public List<Question> findAll() {
        return questions.values().stream()
                .sorted(Comparator.comparing(Question::getSubject).thenComparing(Question::getId))
                .collect(Collectors.toList());
    }

    public List<Question> findBySubject(String subject) {
        if (subject == null) return Collections.emptyList();
        return questions.values().stream()
                .filter(q -> q.getSubject().equalsIgnoreCase(subject.trim()))
                .sorted(Comparator.comparing(Question::getId))
                .collect(Collectors.toList());
    }

    public Set<String> getAllSubjects() {
        return questions.values().stream()
                .map(Question::getSubject)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    public synchronized void saveQuestion(Question question) {
        if (question.getId() <= 0) {
            question.setId(getNextId());
        }
        questions.put(question.getId(), question);
        persist();
    }

    public synchronized boolean deleteQuestion(int id) {
        if (questions.containsKey(id)) {
            questions.remove(id);
            persist();
            return true;
        }
        return false;
    }

    public int count() {
        return questions.size();
    }
}
