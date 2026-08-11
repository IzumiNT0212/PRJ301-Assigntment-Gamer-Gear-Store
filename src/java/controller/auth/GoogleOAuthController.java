package controller.auth;

import entity.Role;
import entity.User;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import repository.RoleRepository;
import repository.UserRepository;
import utils.AppConfig;
import utils.JsonUtil;
import utils.PasswordUtil;
import utils.TokenUtil;

@WebServlet(
        name = "GoogleOAuthController",
        urlPatterns = {
            "/google-login",
            "/google-callback"
        }
)
public class GoogleOAuthController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /* =========================
       Servlet paths
       ========================= */

    private static final String GOOGLE_LOGIN_PATH
            = "/google-login";

    private static final String GOOGLE_CALLBACK_PATH
            = "/google-callback";

    /* =========================
       Google OAuth endpoints
       ========================= */

    private static final String GOOGLE_AUTH_URL
            = "https://accounts.google.com/o/oauth2/v2/auth";

    private static final String GOOGLE_TOKEN_URL
            = "https://oauth2.googleapis.com/token";

    private static final String GOOGLE_PROFILE_URL
            = "https://www.googleapis.com/oauth2/v2/userinfo";

    private static final String GOOGLE_SCOPE
            = "openid email profile";

    /* =========================
       Configuration keys
       ========================= */

    private static final String CLIENT_ID_KEY
            = "google.clientId";

    private static final String CLIENT_SECRET_KEY
            = "google.clientSecret";

    private static final String REDIRECT_URI_KEY
            = "google.redirectUri";

    private static final String OAUTH_STATE_SESSION_KEY
            = "oauthState";

    /*
     * ID của role Customer trong database.
     * Hãy đổi giá trị này nếu role Customer có ID khác.
     */
    private static final int CUSTOMER_ROLE_ID = 3;

    private static final int CONNECT_TIMEOUT = 10000;
    private static final int READ_TIMEOUT = 15000;

    private final UserRepository userRepository
            = new UserRepository();

    private final RoleRepository roleRepository
            = new RoleRepository();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String servletPath = request.getServletPath();

        try {
            if (GOOGLE_LOGIN_PATH.equals(servletPath)) {
                startGoogleLogin(request, response);
                return;
            }

            if (GOOGLE_CALLBACK_PATH.equals(servletPath)) {
                handleGoogleCallback(request, response);
                return;
            }

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND
            );

        } catch (SecurityException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (IllegalStateException e) {
            response.sendError(
                    HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    e.getMessage()
            );

        } catch (IOException e) {
            throw new ServletException(
                    "Cannot communicate with Google OAuth service.",
                    e
            );

        } catch (Exception e) {
            throw new ServletException(
                    "Cannot process Google login.",
                    e
            );
        }
    }

    /**
     * Chuyển người dùng đến trang đăng nhập Google.
     */
    private void startGoogleLogin(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        String clientID = getRequiredConfig(CLIENT_ID_KEY);
        String redirectURI = getRequiredConfig(REDIRECT_URI_KEY);

        String state = TokenUtil.random();

        HttpSession session = request.getSession(true);
        session.setAttribute(OAUTH_STATE_SESSION_KEY, state);

        String authorizationURL
                = GOOGLE_AUTH_URL
                + "?client_id=" + encode(clientID)
                + "&redirect_uri=" + encode(redirectURI)
                + "&response_type=code"
                + "&scope=" + encode(GOOGLE_SCOPE)
                + "&state=" + encode(state)
                + "&access_type=online"
                + "&prompt=select_account";

        response.sendRedirect(authorizationURL);
    }

    /**
     * Xử lý dữ liệu Google trả về sau khi đăng nhập.
     */
    private void handleGoogleCallback(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        checkGoogleError(request);
        validateOAuthState(request);

        String authorizationCode = trim(
                request.getParameter("code")
        );

        if (authorizationCode.isEmpty()) {
            throw new IllegalArgumentException(
                    "Google authorization code is missing."
            );
        }

        String tokenResponse
                = exchangeAuthorizationCode(authorizationCode);

        String accessToken = trim(
                JsonUtil.getString(
                        tokenResponse,
                        "access_token"
                )
        );

        if (accessToken.isEmpty()) {
            throw new IOException(
                    "Google did not return an access token."
            );
        }

        String profileResponse
                = getGoogleProfile(accessToken);

        User user = findOrCreateUser(profileResponse);

        createAuthenticatedSession(request, user);

        response.sendRedirect(
                request.getContextPath()
                + "/MainController?action=home"
        );
    }

    /**
     * Kiểm tra trường hợp người dùng hủy đăng nhập
     * hoặc Google từ chối yêu cầu.
     */
    private void checkGoogleError(
            HttpServletRequest request) {

        String oauthError = trim(
                request.getParameter("error")
        );

        if (oauthError.isEmpty()) {
            return;
        }

        if ("access_denied".equals(oauthError)) {
            throw new IllegalArgumentException(
                    "Google login was cancelled."
            );
        }

        throw new IllegalArgumentException(
                "Google login failed: " + oauthError
        );
    }

    /**
     * Kiểm tra state để chống giả mạo OAuth request.
     */
    private void validateOAuthState(
            HttpServletRequest request) {

        HttpSession session
                = request.getSession(false);

        if (session == null) {
            throw new SecurityException(
                    "OAuth session does not exist or has expired."
            );
        }

        Object storedStateObject
                = session.getAttribute(
                        OAUTH_STATE_SESSION_KEY
                );

        String storedState
                = storedStateObject == null
                        ? ""
                        : storedStateObject.toString();

        String receivedState = trim(
                request.getParameter("state")
        );

        /*
         * State chỉ được sử dụng một lần.
         */
        session.removeAttribute(
                OAUTH_STATE_SESSION_KEY
        );

        if (storedState.isEmpty()
                || receivedState.isEmpty()
                || !secureEquals(
                        storedState,
                        receivedState
                )) {

            throw new SecurityException(
                    "Invalid or expired OAuth state."
            );
        }
    }

    /**
     * Đổi authorization code thành access token.
     */
    private String exchangeAuthorizationCode(
            String authorizationCode)
            throws IOException {

        String clientID
                = getRequiredConfig(CLIENT_ID_KEY);

        String clientSecret
                = getRequiredConfig(CLIENT_SECRET_KEY);

        String redirectURI
                = getRequiredConfig(REDIRECT_URI_KEY);

        String requestBody
                = "code=" + encode(authorizationCode)
                + "&client_id=" + encode(clientID)
                + "&client_secret=" + encode(clientSecret)
                + "&redirect_uri=" + encode(redirectURI)
                + "&grant_type=authorization_code";

        return postForm(
                GOOGLE_TOKEN_URL,
                requestBody
        );
    }

    /**
     * Lấy thông tin tài khoản Google.
     */
    private String getGoogleProfile(
            String accessToken)
            throws IOException {

        HttpURLConnection connection = null;

        try {
            connection = createConnection(
                    GOOGLE_PROFILE_URL
            );

            connection.setRequestMethod("GET");
            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            connection.setRequestProperty(
                    "Authorization",
                    "Bearer " + accessToken
            );

            return readResponse(connection);

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * Tìm người dùng theo email hoặc tạo tài khoản mới.
     */
    private User findOrCreateUser(
            String profileResponse) {

        String email = trim(
                JsonUtil.getString(
                        profileResponse,
                        "email"
                )
        );

        if (email.isEmpty()) {
            throw new IllegalArgumentException(
                    "Google account does not provide an email."
            );
        }

        User user = userRepository.findByEmail(email);

        if (user != null) {
            return user;
        }

        return createGoogleUser(
                email,
                profileResponse
        );
    }

    /**
     * Tạo tài khoản mới từ thông tin Google.
     */
    private User createGoogleUser(
            String email,
            String profileResponse) {

        Role customerRole
                = roleRepository.find(CUSTOMER_ROLE_ID);

        if (customerRole == null) {
            throw new IllegalStateException(
                    "Customer role does not exist."
            );
        }

        String fullName = trim(
                JsonUtil.getString(
                        profileResponse,
                        "name"
                )
        );

        String avatarURL = trim(
                JsonUtil.getString(
                        profileResponse,
                        "picture"
                )
        );

        User user = new User();

        user.setRole(customerRole);
        user.setEmail(email);
        user.setUsername(generateUsername(email));

        user.setFullName(
                fullName.isEmpty()
                        ? email
                        : fullName
        );

        user.setAvatarUrl(
                avatarURL.isEmpty()
                        ? null
                        : avatarURL
        );

        /*
         * Người dùng đăng nhập bằng Google không sử dụng
         * mật khẩu này. Giá trị ngẫu nhiên vẫn được hash
         * để không lưu mật khẩu dạng plain text.
         */
        user.setPasswordHash(
                PasswordUtil.hash(TokenUtil.random())
        );

        user.setIsEmailVerified(true);
        user.setStatus("ACTIVE");
        user.setCreatedAt(LocalDateTime.now());

        userRepository.create(user);

        return user;
    }

    /**
     * Tạo username cho tài khoản đăng nhập Google.
     */
    private String generateUsername(String email) {
        int atIndex = email.indexOf('@');

        String emailPrefix
                = atIndex > 0
                        ? email.substring(0, atIndex)
                        : "google_user";

        String safePrefix = emailPrefix.replaceAll(
                "[^A-Za-z0-9_.-]",
                ""
        );

        if (safePrefix.isEmpty()) {
            safePrefix = "google_user";
        }

        /*
         * Dùng base 36 để suffix ngắn hơn timestamp thông thường.
         */
        String suffix = Long.toString(
                System.currentTimeMillis(),
                36
        );

        return safePrefix + "_" + suffix;
    }

    /**
     * Tạo session đăng nhập mới để hạn chế session fixation.
     */
    private void createAuthenticatedSession(
            HttpServletRequest request,
            User user) {

        HttpSession oldSession
                = request.getSession(false);

        Object language = null;

        if (oldSession != null) {
            language = oldSession.getAttribute("lang");
            oldSession.invalidate();
        }

        HttpSession newSession
                = request.getSession(true);

        newSession.setAttribute("user", user);

        if (language != null) {
            newSession.setAttribute("lang", language);
        }
    }

    /**
     * Gửi POST request dạng application/x-www-form-urlencoded.
     */
    private String postForm(
            String url,
            String requestBody)
            throws IOException {

        HttpURLConnection connection = null;

        try {
            byte[] data = requestBody.getBytes(
                    StandardCharsets.UTF_8
            );

            connection = createConnection(url);

            connection.setDoOutput(true);
            connection.setRequestMethod("POST");

            connection.setRequestProperty(
                    "Content-Type",
                    "application/x-www-form-urlencoded; charset=UTF-8"
            );

            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            connection.setFixedLengthStreamingMode(
                    data.length
            );

            try (OutputStream outputStream
                    = connection.getOutputStream()) {

                outputStream.write(data);
            }

            return readResponse(connection);

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * Tạo HTTP connection với timeout.
     */
    private HttpURLConnection createConnection(
            String url)
            throws IOException {

        HttpURLConnection connection
                = (HttpURLConnection) new URL(url)
                        .openConnection();

        connection.setConnectTimeout(CONNECT_TIMEOUT);
        connection.setReadTimeout(READ_TIMEOUT);
        connection.setUseCaches(false);

        return connection;
    }

    /**
     * Đọc response và kiểm tra HTTP status.
     */
    private String readResponse(
            HttpURLConnection connection)
            throws IOException {

        int statusCode = connection.getResponseCode();

        boolean successful
                = statusCode >= 200
                && statusCode < 300;

        InputStream inputStream
                = successful
                        ? connection.getInputStream()
                        : connection.getErrorStream();

        String responseBody
                = readInputStream(inputStream);

        if (!successful) {
            throw new IOException(
                    "Google API returned HTTP "
                    + statusCode
                    + (responseBody.isEmpty()
                            ? ""
                            : ": " + responseBody)
            );
        }

        return responseBody;
    }

    /**
     * Đọc InputStream thành String UTF-8.
     */
    private String readInputStream(
            InputStream inputStream)
            throws IOException {

        if (inputStream == null) {
            return "";
        }

        StringBuilder result = new StringBuilder();

        try (BufferedReader reader
                = new BufferedReader(
                        new InputStreamReader(
                                inputStream,
                                StandardCharsets.UTF_8
                        )
                )) {

            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }
        }

        return result.toString();
    }

    /**
     * Lấy cấu hình bắt buộc từ AppConfig.
     */
    private String getRequiredConfig(String key) {
        String value = trim(AppConfig.get(key));

        if (value.isEmpty()) {
            throw new IllegalStateException(
                    "Missing application configuration: "
                    + key
            );
        }

        return value;
    }

    /**
     * So sánh OAuth state theo cách hạn chế timing attack.
     */
    private boolean secureEquals(
            String first,
            String second) {

        return MessageDigest.isEqual(
                first.getBytes(StandardCharsets.UTF_8),
                second.getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * URL encode theo UTF-8.
     */
    private String encode(String value)
            throws IOException {

        return URLEncoder.encode(
                value,
                StandardCharsets.UTF_8.name()
        );
    }

    /**
     * Trim chuỗi và tránh NullPointerException.
     */
    private String trim(String value) {
        return value == null
                ? ""
                : value.trim();
    }
}