package com.homestay.test;

import java.io.File;
import java.time.Duration;
import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

/**
 * Tạo WebDriver dùng chung cho bộ kiểm thử Selenium + JUnit 6.
 * Tự động nhận diện trình duyệt trên máy theo thứ tự: Brave -> Chrome -> Edge.
 * Có thể chọn thủ công qua -Dbrowser=brave|chrome|edge|auto và -Dheadless=true|false.
 */
public final class DriverFactory {

    private static String actualBrowserName = "Chưa khởi tạo";

    private DriverFactory() {
    }

    public static String getActualBrowserName() {
        return actualBrowserName;
    }

    public static WebDriver createDriver() {
        String requested = System.getProperty("browser", "auto").trim().toLowerCase();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));

        if ("edge".equals(requested)) {
            return startEdge(headless);
        }
        if ("chrome".equals(requested)) {
            return startChromeOrFallback(null, "Google Chrome", headless);
        }
        if ("brave".equals(requested)) {
            String bravePath = findBraveBinary();
            if (bravePath == null) {
                throw new IllegalStateException("Không tìm thấy trình duyệt Brave trên máy.");
            }
            return startChromeOrFallback(bravePath, "Brave Browser", headless);
        }

        // Chế độ auto: Brave -> Chrome -> Edge
        String bravePath = findBraveBinary();
        if (bravePath != null) {
            return startChromeOrFallback(bravePath, "Brave Browser", headless);
        }
        String chromePath = findChromeBinary();
        if (chromePath != null) {
            return startChromeOrFallback(chromePath, "Google Chrome", headless);
        }
        return startEdge(headless);
    }

    private static WebDriver startChromeOrFallback(String binaryPath, String label, boolean headless) {
        try {
            ChromeOptions options = new ChromeOptions();
            if (binaryPath != null) {
                options.setBinary(binaryPath);
            }
            if (headless) {
                options.addArguments("--headless=new");
            }
            options.addArguments(
                    "--window-size=1366,900",
                    "--disable-gpu",
                    "--no-sandbox",
                    "--disable-dev-shm-usage",
                    "--remote-allow-origins=*",
                    "--lang=vi");
            WebDriver driver = new ChromeDriver(options);
            configureTimeouts(driver);
            actualBrowserName = label + (headless ? " (Headless)" : "");
            return driver;
        } catch (Exception ex) {
            System.err.println("[DriverFactory] Không khởi chạy được " + label
                    + " (" + ex.getMessage() + "), tự động chuyển sang Microsoft Edge.");
            return startEdge(headless);
        }
    }

    private static WebDriver startEdge(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--window-size=1366,900",
                "--disable-gpu",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--remote-allow-origins=*",
                "--lang=vi");
        WebDriver driver = new EdgeDriver(options);
        configureTimeouts(driver);
        actualBrowserName = "Microsoft Edge" + (headless ? " (Headless)" : "");
        return driver;
    }

    private static void configureTimeouts(WebDriver driver) {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(25));
    }

    private static String findBraveBinary() {
        String localAppData = System.getenv("LOCALAPPDATA");
        List<String> candidates = List.of(
                "C:\\Program Files\\BraveSoftware\\Brave-Browser\\Application\\brave.exe",
                "C:\\Program Files (x86)\\BraveSoftware\\Brave-Browser\\Application\\brave.exe",
                localAppData != null
                        ? localAppData + "\\BraveSoftware\\Brave-Browser\\Application\\brave.exe"
                        : "");
        return findExisting(candidates);
    }

    private static String findChromeBinary() {
        String localAppData = System.getenv("LOCALAPPDATA");
        List<String> candidates = List.of(
                "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
                "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe",
                localAppData != null
                        ? localAppData + "\\Google\\Chrome\\Application\\chrome.exe"
                        : "");
        return findExisting(candidates);
    }

    private static String findExisting(List<String> paths) {
        for (String path : paths) {
            if (path != null && !path.isBlank() && new File(path).isFile()) {
                return path;
            }
        }
        return null;
    }
}
