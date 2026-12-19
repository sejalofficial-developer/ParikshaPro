package com.exam.web;

import com.exam.exception.InvalidCredentialsException;
import com.exam.exception.QuestionNotFoundException;
import com.exam.exception.UserAlreadyExistsException;
import com.exam.model.*;
import com.exam.repository.QuestionRepository;
import com.exam.repository.ResultRepository;
import com.exam.repository.StorageManager;
import com.exam.repository.UserRepository;
import com.exam.service.AdminService;
import com.exam.service.AuthService;
import com.exam.service.ExamService;
import com.exam.service.StudentService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

/**
 * Built-in Core Java Web Server powered by com.sun.net.httpserver.HttpServer.
 * Provides a modern Web Dashboard on http://localhost:8080 with 0 external dependencies.
 */
public class WebServer {
    private final int port;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final ResultRepository resultRepository;
    private final AuthService authService;
    private final AdminService adminService;
    private final StudentService studentService;
    private final ExamService examService;

    // Active in-memory exam sessions
    private final Map<String, ActiveExamSession> activeSessions = new ConcurrentHashMap<>();

    private record ActiveExamSession(
            String sessionToken,
            Student student,
            String subject,
            int durationSeconds,
            long startTimeMillis,
            List<Question> questions
    ) {}

    public WebServer(int port) {
        this.port = port;
        StorageManager storageManager = new StorageManager("data");
        this.userRepository = new UserRepository(storageManager);
        this.questionRepository = new QuestionRepository(storageManager);
        this.resultRepository = new ResultRepository(storageManager);

        this.authService = new AuthService(userRepository);
        this.adminService = new AdminService(questionRepository, userRepository, resultRepository, authService);
        this.studentService = new StudentService(userRepository, resultRepository);
        this.examService = new ExamService(questionRepository, resultRepository);
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());

        // Single Page Application Root
        server.createContext("/", exchange -> {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                byte[] bytes = WebPage.HTML_CONTENT.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            } else {
                sendResponse(exchange, 405, "Method Not Allowed");
            }
        });

        // REST API Endpoints
        server.createContext("/api/auth/login", this::handleLogin);
        server.createContext("/api/auth/register", this::handleRegister);
        server.createContext("/api/auth/change-password", this::handleChangePassword);
        server.createContext("/api/student/profile", this::handleUpdateProfile);
        server.createContext("/api/student/history", this::handleStudentHistory);
        server.createContext("/api/questions/subjects", this::handleSubjects);
        server.createContext("/api/admin/questions", this::handleAdminQuestions);
        server.createContext("/api/admin/students", this::handleAdminStudents);
        server.createContext("/api/admin/results", this::handleAdminResults);
        server.createContext("/api/exam/start", this::handleStartExam);
        server.createContext("/api/exam/submit", this::handleSubmitExam);

        server.start();
        System.out.println("================================================================================");
        System.out.println(" 🚀 PARIKSHAPRO WEB SERVER RUNNING AT:");
        System.out.println("    http://localhost:" + port);
        System.out.println("================================================================================");
        System.out.println(" Default Accounts:");
        System.out.println("   • Admin   : admin / admin123");
        System.out.println("   • Student : student1 / student123");
        System.out.println("================================================================================");
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed");
            return;
        }
        Map<String, Object> req = SimpleJson.parseObject(readBody(exchange));
        String username = (String) req.get("username");
        String password = (String) req.get("password");

        try {
            User user = authService.login(username, password);
            Map<String, Object> userMap = new LinkedHashMap<>();
            userMap.put("username", user.getUsername());
            userMap.put("fullName", user.getFullName());
            userMap.put("email", user.getEmail());
            userMap.put("role", user.getRole().name());
            if (user instanceof Student s) {
                userMap.put("studentId", s.getStudentId());
                userMap.put("major", s.getMajor());
            }

            Map<String, Object> res = new LinkedHashMap<>();
            res.put("success", true);
            res.put("user", userMap);
            sendJson(exchange, 200, res);
        } catch (InvalidCredentialsException e) {
            Map<String, Object> res = Map.of("success", false, "error", e.getMessage());
            sendJson(exchange, 401, res);
        }
    }

    private void handleRegister(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed");
            return;
        }
        Map<String, Object> req = SimpleJson.parseObject(readBody(exchange));
        try {
            Student student = new Student(
                    (String) req.get("username"),
                    (String) req.get("password"),
                    (String) req.get("fullName"),
                    (String) req.get("email"),
                    (String) req.get("studentId"),
                    (String) req.get("major")
            );
            authService.registerStudent(student);
            sendJson(exchange, 200, Map.of("success", true));
        } catch (IllegalArgumentException | UserAlreadyExistsException e) {
            sendJson(exchange, 400, Map.of("success", false, "error", e.getMessage()));
        }
    }

    private void handleChangePassword(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed");
            return;
        }
        Map<String, Object> req = SimpleJson.parseObject(readBody(exchange));
        try {
            authService.updatePassword(
                    (String) req.get("username"),
                    (String) req.get("oldPassword"),
                    (String) req.get("newPassword")
            );
            sendJson(exchange, 200, Map.of("success", true));
        } catch (InvalidCredentialsException | IllegalArgumentException e) {
            sendJson(exchange, 400, Map.of("success", false, "error", e.getMessage()));
        }
    }

    private void handleUpdateProfile(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed");
            return;
        }
        Map<String, Object> req = SimpleJson.parseObject(readBody(exchange));
        String username = (String) req.get("username");
        Optional<Student> studentOpt = studentService.getStudent(username);
        if (studentOpt.isEmpty()) {
            sendJson(exchange, 404, Map.of("success", false, "error", "Student not found"));
            return;
        }

        try {
            studentService.updateProfile(
                    studentOpt.get(),
                    (String) req.get("fullName"),
                    (String) req.get("email"),
                    (String) req.get("major")
            );
            sendJson(exchange, 200, Map.of("success", true));
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, Map.of("success", false, "error", e.getMessage()));
        }
    }

    private void handleStudentHistory(HttpExchange exchange) throws IOException {
        String username = getQueryParam(exchange.getRequestURI().getRawQuery(), "username");

        List<ExamResult> results = studentService.getStudentExamHistory(username);
        List<Map<String, Object>> list = results.stream().map(this::serializeExamResult).toList();
        sendJson(exchange, 200, list);
    }

    private void handleSubjects(HttpExchange exchange) throws IOException {
        Set<String> subjects = examService.getAvailableSubjects();
        List<Map<String, Object>> list = new ArrayList<>();
        for (String s : subjects) {
            int count = examService.getQuestionsForSubject(s).size();
            list.add(Map.of("name", s, "count", count));
        }
        sendJson(exchange, 200, list);
    }

    private void handleAdminQuestions(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod().toUpperCase();
        switch (method) {
            case "GET" -> {
                List<Question> questions = adminService.getAllQuestions();
                List<Map<String, Object>> list = questions.stream().map(this::serializeQuestion).toList();
                sendJson(exchange, 200, list);
            }
            case "POST" -> {
                try {
                    Map<String, Object> req = SimpleJson.parseObject(readBody(exchange));
                    List<?> opts = (List<?>) req.get("options");
                    if (opts == null) {
                        throw new IllegalArgumentException("Question options are required.");
                    }
                    List<String> optionsList = opts.stream().map(String::valueOf).toList();
                    Question q = new Question(
                            0,
                            (String) req.get("subject"),
                            (String) req.get("questionText"),
                            optionsList,
                            ((Number) req.get("correctOption")).intValue(),
                            (String) req.get("explanation"),
                            req.get("marks") instanceof Number n ? n.intValue() : 1
                    );
                    adminService.addQuestion(q);
                    sendJson(exchange, 200, Map.of("success", true, "id", q.getId()));
                } catch (IllegalArgumentException | ClassCastException | NullPointerException e) {
                    sendJson(exchange, 400, Map.of("success", false, "error", e.getMessage() != null ? e.getMessage() : "Invalid question payload"));
                }
            }
            case "PUT" -> {
                try {
                    Map<String, Object> req = SimpleJson.parseObject(readBody(exchange));
                    List<?> opts = (List<?>) req.get("options");
                    if (opts == null) {
                        throw new IllegalArgumentException("Question options are required.");
                    }
                    List<String> optionsList = opts.stream().map(String::valueOf).toList();
                    Question q = new Question(
                            ((Number) req.get("id")).intValue(),
                            (String) req.get("subject"),
                            (String) req.get("questionText"),
                            optionsList,
                            ((Number) req.get("correctOption")).intValue(),
                            (String) req.get("explanation"),
                            req.get("marks") instanceof Number n ? n.intValue() : 1
                    );
                    adminService.updateQuestion(q);
                    sendJson(exchange, 200, Map.of("success", true));
                } catch (QuestionNotFoundException e) {
                    sendJson(exchange, 404, Map.of("success", false, "error", e.getMessage()));
                } catch (IllegalArgumentException | ClassCastException | NullPointerException e) {
                    sendJson(exchange, 400, Map.of("success", false, "error", e.getMessage() != null ? e.getMessage() : "Invalid question payload"));
                }
            }
            case "DELETE" -> {
                String idParam = getQueryParam(exchange.getRequestURI().getRawQuery(), "id");
                try {
                    int id = Integer.parseInt(idParam);
                    adminService.deleteQuestion(id);
                    sendJson(exchange, 200, Map.of("success", true));
                } catch (NumberFormatException e) {
                    sendJson(exchange, 400, Map.of("success", false, "error", "Invalid question ID"));
                } catch (QuestionNotFoundException e) {
                    sendJson(exchange, 404, Map.of("success", false, "error", e.getMessage()));
                }
            }
            default -> sendResponse(exchange, 405, "Method Not Allowed");
        }
    }

    private void handleAdminStudents(HttpExchange exchange) throws IOException {
        if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            List<Student> students = adminService.getAllStudents();
            List<Map<String, Object>> list = students.stream().map(s -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("username", s.getUsername());
                m.put("fullName", s.getFullName());
                m.put("email", s.getEmail());
                m.put("studentId", s.getStudentId());
                m.put("major", s.getMajor());
                return m;
            }).toList();
            sendJson(exchange, 200, list);
        } else if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            Map<String, Object> req = SimpleJson.parseObject(readBody(exchange));
            try {
                Student s = new Student(
                        (String) req.get("username"),
                        (String) req.get("password"),
                        (String) req.get("fullName"),
                        (String) req.get("email"),
                        (String) req.get("studentId"),
                        (String) req.get("major")
                );
                adminService.registerNewStudent(s);
                sendJson(exchange, 200, Map.of("success", true));
            } catch (UserAlreadyExistsException | IllegalArgumentException e) {
                sendJson(exchange, 400, Map.of("success", false, "error", e.getMessage()));
            }
        } else {
            sendResponse(exchange, 405, "Method Not Allowed");
        }
    }

    private void handleAdminResults(HttpExchange exchange) throws IOException {
        List<ExamResult> results = adminService.getAllExamResults();
        List<Map<String, Object>> list = results.stream().map(this::serializeExamResult).toList();
        sendJson(exchange, 200, list);
    }

    private void handleStartExam(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed");
            return;
        }
        Map<String, Object> req = SimpleJson.parseObject(readBody(exchange));
        String username = (String) req.get("username");
        String subject = (String) req.get("subject");
        int durationSeconds = ((Number) req.get("durationSeconds")).intValue();

        Optional<Student> studentOpt = studentService.getStudent(username);
        if (studentOpt.isEmpty()) {
            sendJson(exchange, 404, Map.of("success", false, "error", "Student candidate not found"));
            return;
        }

        List<Question> questions = new ArrayList<>(examService.getQuestionsForSubject(subject));
        if (questions.isEmpty()) {
            sendJson(exchange, 400, Map.of("success", false, "error", "No questions available for " + subject));
            return;
        }

        Collections.shuffle(questions);
        int takeCount = Math.min(questions.size(), 10);
        List<Question> examQuestions = questions.subList(0, takeCount);

        String sessionToken = UUID.randomUUID().toString();
        ActiveExamSession session = new ActiveExamSession(
                sessionToken,
                studentOpt.get(),
                subject,
                durationSeconds,
                System.currentTimeMillis(),
                examQuestions
        );
        activeSessions.put(sessionToken, session);

        // Sanitize questions for client: DO NOT expose correctOption or explanation!
        List<Map<String, Object>> sanitizedList = examQuestions.stream().map(q -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", q.getId());
            m.put("subject", q.getSubject());
            m.put("questionText", q.getQuestionText());
            m.put("options", q.getOptions());
            m.put("marks", q.getMarks());
            return m;
        }).toList();

        Map<String, Object> examData = new LinkedHashMap<>();
        examData.put("sessionToken", sessionToken);
        examData.put("subject", subject);
        examData.put("durationSeconds", durationSeconds);
        examData.put("questions", sanitizedList);

        sendJson(exchange, 200, Map.of("success", true, "exam", examData));
    }

    private void handleSubmitExam(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed");
            return;
        }
        Map<String, Object> req = SimpleJson.parseObject(readBody(exchange));
        String sessionToken = (String) req.get("sessionToken");
        ActiveExamSession session = activeSessions.remove(sessionToken);

        if (session == null) {
            sendJson(exchange, 400, Map.of("success", false, "error", "Invalid or expired exam session"));
            return;
        }

        Map<?, ?> answersMap = (Map<?, ?>) req.get("answers");
        boolean autoSubmitted = Boolean.TRUE.equals(req.get("submittedDueToTimeUp"));

        // Calculate actual time spent
        long elapsedSec = (System.currentTimeMillis() - session.startTimeMillis()) / 1000;
        long timeTaken = Math.min(elapsedSec, session.durationSeconds());

        List<QuestionAttempt> attempts = new ArrayList<>();
        for (Question q : session.questions()) {
            int selectedOption = 0;
            if (answersMap != null && answersMap.containsKey(String.valueOf(q.getId()))) {
                Object val = answersMap.get(String.valueOf(q.getId()));
                if (val instanceof Number n) {
                    selectedOption = n.intValue();
                }
            }
            attempts.add(new QuestionAttempt(q, selectedOption));
        }

        String resultId = "RES-" + System.currentTimeMillis() % 1000000;
        ExamResult result = new ExamResult(
                resultId,
                session.student().getUsername(),
                session.student().getFullName(),
                session.subject(),
                attempts,
                timeTaken,
                autoSubmitted
        );

        resultRepository.saveResult(result);
        sendJson(exchange, 200, serializeExamResult(result));
    }

    private Map<String, Object> serializeQuestion(Question q) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", q.getId());
        m.put("subject", q.getSubject());
        m.put("questionText", q.getQuestionText());
        m.put("options", q.getOptions());
        m.put("correctOption", q.getCorrectOption());
        m.put("correctOptionText", q.getCorrectOptionText());
        m.put("explanation", q.getExplanation());
        m.put("marks", q.getMarks());
        return m;
    }

    private Map<String, Object> serializeExamResult(ExamResult r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("resultId", r.getResultId());
        m.put("studentUsername", r.getStudentUsername());
        m.put("studentName", r.getStudentName());
        m.put("subject", r.getSubject());
        m.put("totalQuestions", r.getTotalQuestions());
        m.put("attemptedQuestions", r.getAttemptedQuestions());
        m.put("correctAnswers", r.getCorrectAnswers());
        m.put("incorrectAnswers", r.getIncorrectAnswers());
        m.put("skippedQuestions", r.getSkippedQuestions());
        m.put("totalMarks", r.getTotalMarks());
        m.put("obtainedMarks", r.getObtainedMarks());
        m.put("percentage", r.getPercentage());
        m.put("passed", r.isPassed());
        m.put("completedAt", r.getFormattedDate());
        m.put("timeTakenSeconds", r.getTimeTakenSeconds());
        m.put("submittedDueToTimeUp", r.isSubmittedDueToTimeUp());

        List<Map<String, Object>> attemptsList = r.getAttempts().stream().map(att -> {
            Map<String, Object> am = new LinkedHashMap<>();
            am.put("question", serializeQuestion(att.getQuestion()));
            am.put("selectedOption", att.getSelectedOption());
            am.put("selectedOptionText", att.getSelectedOptionText());
            am.put("correctOptionText", att.getCorrectOptionText());
            am.put("isCorrect", att.isCorrect());
            am.put("isSkipped", att.isSkipped());
            am.put("earnedMarks", att.getEarnedMarks());
            return am;
        }).toList();

        m.put("attempts", attemptsList);
        return m;
    }

    private String getQueryParam(String rawQuery, String key) {
        if (rawQuery == null || rawQuery.isEmpty()) return "";
        for (String pair : rawQuery.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String paramKey = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                if (key.equals(paramKey)) {
                    return URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                }
            }
        }
        return "";
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void sendJson(HttpExchange exchange, int statusCode, Object data) throws IOException {
        byte[] bytes = SimpleJson.stringify(data).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String responseText) throws IOException {
        byte[] bytes = responseText.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    public static void main(String[] args) throws IOException {
        int port = 8080;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {}
        }
        WebServer webServer = new WebServer(port);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            webServer.userRepository.persist();
            webServer.questionRepository.persist();
            webServer.resultRepository.persist();
        }, "WebServer-Shutdown-Persist"));
        webServer.start();
    }
}
