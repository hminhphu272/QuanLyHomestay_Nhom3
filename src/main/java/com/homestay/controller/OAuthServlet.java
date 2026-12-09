package com.homestay.controller;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Properties;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.homestay.dao.TaiKhoanDAO;
import com.homestay.entity.TaiKhoan;
import com.homestay.util.AuthUtil;
import com.homestay.util.MailUtil;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet({
    "/oauth/google",
    "/oauth/google/callback",
    "/oauth/github",
    "/oauth/github/callback"
})
public class OAuthServlet extends HttpServlet {
    private static final String STATE_KEY = "oauthState";
    private static final String ORIGIN_KEY = "oauthOrigin";
    private static final String OAUTH_RESOURCE_PATH = "/com/homestay/resources/oauth.properties";

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/oauth/google" -> startGoogle(req, resp);
            case "/oauth/google/callback" -> handleGoogleCallback(req, resp);
            case "/oauth/github" -> startGithub(req, resp);
            case "/oauth/github/callback" -> handleGithubCallback(req, resp);
            default -> resp.sendRedirect(req.getContextPath() + "/login");
        }
    }

    private void startGoogle(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String origin = resolveOrigin(req);
        String clientId = config("GOOGLE_CLIENT_ID");
        String clientSecret = config("GOOGLE_CLIENT_SECRET");
        if (clientId.isEmpty() || clientSecret.isEmpty()) {
            fail(req, resp, origin, "Chưa cấu hình GOOGLE_CLIENT_ID / GOOGLE_CLIENT_SECRET trong com.homestay.resources.oauth.properties!");
            return;
        }
        String state = createState(req, origin);
        String redirectUri = buildBaseUrl(req) + "/oauth/google/callback";
        String authUrl = "https://accounts.google.com/o/oauth2/v2/auth"
                + "?client_id=" + enc(clientId)
                + "&redirect_uri=" + enc(redirectUri)
                + "&response_type=code"
                + "&scope=" + enc("openid email profile")
                + "&state=" + enc(state)
                + "&prompt=select_account";
        resp.sendRedirect(authUrl);
    }

    private void startGithub(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String origin = resolveOrigin(req);
        String clientId = config("GITHUB_CLIENT_ID");
        String clientSecret = config("GITHUB_CLIENT_SECRET");
        if (clientId.isEmpty() || clientSecret.isEmpty()) {
            fail(req, resp, origin, "Chưa cấu hình GITHUB_CLIENT_ID / GITHUB_CLIENT_SECRET trong com.homestay.resources.oauth.properties!");
            return;
        }
        String state = createState(req, origin);
        String redirectUri = buildBaseUrl(req) + "/oauth/github/callback";
        String authUrl = "https://github.com/login/oauth/authorize"
                + "?client_id=" + enc(clientId)
                + "&redirect_uri=" + enc(redirectUri)
                + "&scope=" + enc("read:user user:email")
                + "&state=" + enc(state);
        resp.sendRedirect(authUrl);
    }

    private void handleGoogleCallback(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String origin = popOrigin(req);
        if (!isValidCallback(req)) {
            fail(req, resp, origin, "Xác thực Google bị hủy hoặc không hợp lệ!");
            return;
        }
        try {
            String clientId = config("GOOGLE_CLIENT_ID");
            String clientSecret = config("GOOGLE_CLIENT_SECRET");
            String code = ParamUtil.getString(req, "code", "");
            String redirectUri = buildBaseUrl(req) + "/oauth/google/callback";
            String body = "code=" + enc(code)
                    + "&client_id=" + enc(clientId)
                    + "&client_secret=" + enc(clientSecret)
                    + "&redirect_uri=" + enc(redirectUri)
                    + "&grant_type=authorization_code";

            String tokenJson = postForm("https://oauth2.googleapis.com/token", body);
            String accessToken = extractJsonString(tokenJson, "access_token");
            if (accessToken == null || accessToken.isEmpty()) {
                fail(req, resp, origin, "Không lấy được mã truy cập từ Google!");
                return;
            }

            String userJson = getWithBearer("https://www.googleapis.com/oauth2/v2/userinfo", accessToken);
            String email = extractJsonString(userJson, "email");
            String name = extractJsonString(userJson, "name");
            completeOAuthLogin(req, resp, origin, email, name, "Google");
        } catch (Exception e) {
            fail(req, resp, origin, "Kết nối Google thất bại, vui lòng thử lại!");
        }
    }

    private void handleGithubCallback(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String origin = popOrigin(req);
        if (!isValidCallback(req)) {
            fail(req, resp, origin, "Xác thực GitHub bị hủy hoặc không hợp lệ!");
            return;
        }
        try {
            String clientId = config("GITHUB_CLIENT_ID");
            String clientSecret = config("GITHUB_CLIENT_SECRET");
            String code = ParamUtil.getString(req, "code", "");
            String redirectUri = buildBaseUrl(req) + "/oauth/github/callback";
            String body = "client_id=" + enc(clientId)
                    + "&client_secret=" + enc(clientSecret)
                    + "&code=" + enc(code)
                    + "&redirect_uri=" + enc(redirectUri);

            String tokenJson = postForm("https://github.com/login/oauth/access_token", body);
            String accessToken = extractJsonString(tokenJson, "access_token");
            if (accessToken == null || accessToken.isEmpty()) {
                fail(req, resp, origin, "Không lấy được mã truy cập từ GitHub!");
                return;
            }

            String userJson = getWithBearer("https://api.github.com/user", accessToken);
            String email = extractJsonString(userJson, "email");
            String name = extractJsonString(userJson, "name");
            String login = extractJsonString(userJson, "login");
            if (name == null || name.isBlank()) {
                name = login;
            }
            if (email == null || email.isBlank()) {
                String emailsJson = getWithBearer("https://api.github.com/user/emails", accessToken);
                email = extractPrimaryGithubEmail(emailsJson);
            }
            completeOAuthLogin(req, resp, origin, email, name, "GitHub");
        } catch (Exception e) {
            fail(req, resp, origin, "Kết nối GitHub thất bại, vui lòng thử lại!");
        }
    }

    private void completeOAuthLogin(HttpServletRequest req, HttpServletResponse resp, String origin,
            String email, String displayName, String provider) throws IOException {
        if (email == null || email.isBlank() || !email.contains("@")) {
            fail(req, resp, origin, "Tài khoản " + provider + " không cung cấp địa chỉ email xác thực!");
            return;
        }

        String cleanEmail = email.trim().toLowerCase();
        TaiKhoan user = taiKhoanDAO.findByEmail(cleanEmail);

        if (user != null) {
            if (!"Hoạt động".equals(user.getTrangThai())) {
                fail(req, resp, origin, "Tài khoản của bạn đang ở trạng thái Bị khóa!");
                return;
            }
            String securityUri = AuthUtil.getSecurityUri(req);
            req.getSession(true);
            req.changeSessionId();
            AuthUtil.setUser(req, user);
            redirectAfterAuth(req, resp, securityUri, "/home");
            return;
        }

        String hoTen = (displayName == null || displayName.isBlank())
                ? cleanEmail.substring(0, cleanEmail.indexOf('@'))
                : displayName.trim();
        if (hoTen.length() > 100) {
            hoTen = hoTen.substring(0, 100);
        }

        String username = generateUniqueUsername(cleanEmail);
        String randomPassword = UUID.randomUUID().toString().replace("-", "");

        int created = taiKhoanDAO.registerCustomer(username, randomPassword, cleanEmail, hoTen, null, null, null);
        if (created <= 0) {
            fail(req, resp, origin, "Không thể tạo tài khoản từ " + provider + ", vui lòng thử lại!");
            return;
        }

        TaiKhoan newUser = taiKhoanDAO.findByEmail(cleanEmail);
        if (newUser == null) {
            fail(req, resp, origin, "Tạo tài khoản thành công nhưng không thể đăng nhập tự động!");
            return;
        }

        MailUtil.sendWelcomeEmailAsync(cleanEmail, hoTen, username);
        String securityUri = AuthUtil.getSecurityUri(req);
        req.getSession(true);
        req.changeSessionId();
        AuthUtil.setUser(req, newUser);
        req.getSession().setAttribute("flash",
                "Đăng ký bằng " + provider + " thành công! Bạn có thể bổ sung số điện thoại trong Hồ sơ cá nhân.");
        redirectAfterAuth(req, resp, securityUri, "/account/ho-so");
    }

    private void redirectAfterAuth(HttpServletRequest req, HttpServletResponse resp,
            String securityUri, String defaultPath) throws IOException {
        AuthUtil.removeSecurityUri(req);
        if (securityUri != null && !securityUri.isBlank()
                && securityUri.startsWith("/") && !securityUri.startsWith("//")) {
            resp.sendRedirect(req.getContextPath() + securityUri);
            return;
        }
        resp.sendRedirect(req.getContextPath() + defaultPath);
    }

    private String generateUniqueUsername(String email) {
        String prefix = email.substring(0, email.indexOf('@')).replaceAll("[^A-Za-z0-9._-]", "");
        if (prefix.length() < 3) {
            prefix = "luna" + prefix;
        }
        if (prefix.length() > 40) {
            prefix = prefix.substring(0, 40);
        }
        String candidate = prefix;
        int suffix = 1;
        while (taiKhoanDAO.findByUsername(candidate) != null) {
            candidate = prefix + suffix++;
        }
        return candidate;
    }

    private String postForm(String url, String formBody) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formBody))
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)).body();
    }

    private String getWithBearer(String url, String token) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + token)
                .header("User-Agent", "LUNA-Homestay-App")
                .GET()
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)).body();
    }

    private boolean isValidCallback(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        String expectedState = session == null ? null : (String) session.getAttribute(STATE_KEY);
        if (session != null) {
            session.removeAttribute(STATE_KEY);
        }
        String actualState = ParamUtil.getString(req, "state", "");
        String code = ParamUtil.getString(req, "code", "");
        String oauthError = ParamUtil.getString(req, "error", "");
        return oauthError.isEmpty() && !code.isEmpty() && expectedState != null && expectedState.equals(actualState);
    }

    private String createState(HttpServletRequest req, String origin) {
        byte[] bytes = new byte[24];
        new SecureRandom().nextBytes(bytes);
        String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        HttpSession session = req.getSession(true);
        session.setAttribute(STATE_KEY, state);
        session.setAttribute(ORIGIN_KEY, origin);
        return state;
    }

    private String resolveOrigin(HttpServletRequest req) {
        String from = ParamUtil.getString(req, "from", "");
        return "register".equals(from) ? "/register" : "/login";
    }

    private String popOrigin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return "/login";
        Object origin = session.getAttribute(ORIGIN_KEY);
        session.removeAttribute(ORIGIN_KEY);
        return "/register".equals(origin) ? "/register" : "/login";
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp, String origin, String msg) throws IOException {
        if ("/register".equals(origin)) {
            req.getSession().setAttribute("flashError", msg);
            resp.sendRedirect(req.getContextPath() + "/register");
        } else {
            resp.sendRedirect(req.getContextPath() + "/login?message=" + enc(msg));
        }
    }

    private String buildBaseUrl(HttpServletRequest req) {
        String scheme = req.getScheme();
        String host = req.getServerName();
        int port = req.getServerPort();
        boolean defaultPort = ("http".equalsIgnoreCase(scheme) && port == 80)
                || ("https".equalsIgnoreCase(scheme) && port == 443);
        return scheme + "://" + host + (defaultPort ? "" : ":" + port) + req.getContextPath();
    }

    private static String extractPrimaryGithubEmail(String json) {
        if (json == null || json.isEmpty()) return null;
        Pattern objPattern = Pattern.compile("\\{[^}]*\\}");
        Matcher matcher = objPattern.matcher(json);
        String fallback = null;
        while (matcher.find()) {
            String obj = matcher.group();
            String email = extractJsonString(obj, "email");
            boolean verified = obj.contains("\"verified\":true") || obj.contains("\"verified\": true");
            boolean primary = obj.contains("\"primary\":true") || obj.contains("\"primary\": true");
            if (email != null && verified) {
                if (primary) return email;
                if (fallback == null) fallback = email;
            }
        }
        return fallback;
    }

    private static String extractJsonString(String json, String key) {
        if (json == null || json.isEmpty()) return null;
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? unescapeJson(matcher.group(1)) : null;
    }

    private static String unescapeJson(String raw) {
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\\' && i + 1 < raw.length()) {
                char next = raw.charAt(++i);
                switch (next) {
                    case '"', '\\', '/' -> sb.append(next);
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        if (i + 4 < raw.length()) {
                            String hex = raw.substring(i + 1, i + 5);
                            sb.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        }
                    }
                    default -> sb.append(next);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static Properties loadCurrentProperties() {
        Properties props = new Properties();
        try (InputStream in = OAuthServlet.class.getResourceAsStream(OAUTH_RESOURCE_PATH)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ignored) {
        }
        return props;
    }

    private static String config(String key) {
        Properties props = loadCurrentProperties();
        String val = props.getProperty(key);
        if (val == null || val.isBlank()) {
            val = System.getenv(key);
        }
        if (val == null || val.isBlank()) {
            val = System.getProperty(key);
        }
        return val == null ? "" : val.trim();
    }

    private static String enc(String val) {
        return URLEncoder.encode(val, StandardCharsets.UTF_8);
    }
}