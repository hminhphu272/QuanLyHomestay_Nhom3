package com.homestay.test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Ghi nhận kết quả chạy thực tế của từng Test Case JUnit 6 để xuất báo cáo Excel và Word.
 */
public final class TestResultRecorder {

    @FunctionalInterface
    public interface ThrowingAction {
        String execute() throws Exception;
    }

    public static final class TestCaseRecord {
        public final int stt;
        public final String group;
        public final String process;
        public final String testCase;
        public final String steps;
        public final String inputData;
        public final String expected;
        public final String actual;
        public final String status;
        public final String comment;
        public final String screenshot;

        public TestCaseRecord(int stt, String group, String process, String testCase, String steps,
                String inputData, String expected, String actual, String status, String comment, String screenshot) {
            this.stt = stt;
            this.group = group;
            this.process = process;
            this.testCase = testCase;
            this.steps = steps;
            this.inputData = inputData;
            this.expected = expected;
            this.actual = actual;
            this.status = status;
            this.comment = comment;
            this.screenshot = screenshot;
        }
    }

    private static final AtomicInteger COUNTER = new AtomicInteger(0);
    private static final List<TestCaseRecord> RECORDS = Collections.synchronizedList(new ArrayList<>());
    private static final Path RESULT_DIR = Paths.get("target", "test-results");
    private static final Path SCREENSHOT_DIR = RESULT_DIR.resolve("screenshots");
    private static volatile String browserName = "JUnit 6";
    private static volatile String baseUrl = "http://localhost:8080/QuanLyHomestay_Nhom3";

    private TestResultRecorder() {
    }

    public static void setEnvironment(String browser, String url) {
        if (browser != null && !browser.isBlank()) {
            browserName = browser;
        }
        if (url != null && !url.isBlank()) {
            baseUrl = url;
        }
    }

    public static String record(String group, String process, String testCase, String steps,
            String inputData, String expected, String comment, ThrowingAction action) {
        return record(null, null, group, process, testCase, steps, inputData, expected, comment, action);
    }

    public static String record(WebDriver driver, String screenshotFile, String group, String process,
            String testCase, String steps, String inputData, String expected, String comment, ThrowingAction action) {
        String actual;
        String status;
        String savedShot = "";
        try {
            actual = action.execute();
            status = "Pass";
            if (driver != null && screenshotFile != null && !screenshotFile.isBlank()) {
                savedShot = captureScreenshot(driver, screenshotFile);
            }
            RECORDS.add(new TestCaseRecord(COUNTER.incrementAndGet(), group, process, testCase, steps,
                    inputData, expected, actual, status, comment == null ? "" : comment, savedShot));
            return actual;
        } catch (AssertionError ae) {
            actual = "Lỗi kiểm tra: " + safeMsg(ae.getMessage());
            if (driver != null) {
                String failShot = (screenshotFile != null && !screenshotFile.isBlank())
                        ? "fail_" + screenshotFile
                        : "fail_tc_" + (COUNTER.get() + 1) + ".png";
                savedShot = captureScreenshot(driver, failShot);
            }
            RECORDS.add(new TestCaseRecord(COUNTER.incrementAndGet(), group, process, testCase, steps,
                    inputData, expected, actual, "Fail", comment == null ? "" : comment, savedShot));
            throw ae;
        } catch (Exception ex) {
            actual = "Ngoại lệ: " + ex.getClass().getSimpleName() + " - " + safeMsg(ex.getMessage());
            if (driver != null) {
                String failShot = (screenshotFile != null && !screenshotFile.isBlank())
                        ? "fail_" + screenshotFile
                        : "fail_tc_" + (COUNTER.get() + 1) + ".png";
                savedShot = captureScreenshot(driver, failShot);
            }
            RECORDS.add(new TestCaseRecord(COUNTER.incrementAndGet(), group, process, testCase, steps,
                    inputData, expected, actual, "Fail", comment == null ? "" : comment, savedShot));
            throw new RuntimeException(ex);
        }
    }

    public static String captureScreenshot(WebDriver driver, String fileName) {
        if (driver == null || !(driver instanceof TakesScreenshot ts)) {
            return "";
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            Path out = SCREENSHOT_DIR.resolve(fileName);
            byte[] png = ts.getScreenshotAs(OutputType.BYTES);
            Files.write(out, png);
            return out.toString().replace('\\', '/');
        } catch (Exception e) {
            return "";
        }
    }

    public static void exportDefaultJson() {
        exportJson(RESULT_DIR.resolve("test-results.json"));
    }

    public static synchronized void exportJson(Path output) {
        try {
            Files.createDirectories(output.getParent());
            StringBuilder sb = new StringBuilder();
            sb.append("{\n");
            sb.append("  \"generatedAt\": \"").append(escape(LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))).append("\",\n");
            sb.append("  \"junitVersion\": \"6.1.3\",\n");
            sb.append("  \"browser\": \"").append(escape(browserName)).append("\",\n");
            sb.append("  \"baseUrl\": \"").append(escape(baseUrl)).append("\",\n");
            sb.append("  \"records\": [\n");
            for (int i = 0; i < RECORDS.size(); i++) {
                TestCaseRecord r = RECORDS.get(i);
                sb.append("    {\n");
                sb.append("      \"stt\": ").append(r.stt).append(",\n");
                sb.append("      \"group\": \"").append(escape(r.group)).append("\",\n");
                sb.append("      \"process\": \"").append(escape(r.process)).append("\",\n");
                sb.append("      \"testCase\": \"").append(escape(r.testCase)).append("\",\n");
                sb.append("      \"steps\": \"").append(escape(r.steps)).append("\",\n");
                sb.append("      \"inputData\": \"").append(escape(r.inputData)).append("\",\n");
                sb.append("      \"expected\": \"").append(escape(r.expected)).append("\",\n");
                sb.append("      \"actual\": \"").append(escape(r.actual)).append("\",\n");
                sb.append("      \"status\": \"").append(escape(r.status)).append("\",\n");
                sb.append("      \"comment\": \"").append(escape(r.comment)).append("\",\n");
                sb.append("      \"screenshot\": \"").append(escape(r.screenshot)).append("\"\n");
                sb.append("    }").append(i + 1 < RECORDS.size() ? "," : "").append("\n");
            }
            sb.append("  ]\n");
            sb.append("}\n");
            Files.writeString(output, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Không thể ghi file kết quả test: " + output, e);
        }
    }

    private static String safeMsg(String msg) {
        if (msg == null) {
            return "(không có chi tiết)";
        }
        String single = msg.replace('\r', ' ').replace('\n', ' ').trim();
        return single.length() > 260 ? single.substring(0, 260) + "..." : single;
    }

    private static String escape(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        return out.toString();
    }
}
