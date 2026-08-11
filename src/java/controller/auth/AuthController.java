package controller.auth;

import entity.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import service.AuthService;

@WebServlet(
        name = "AuthController",
        urlPatterns = {"/auth"}
)
public class AuthController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /* =========================
       Actions
       ========================= */

    private static final String ACTION_LOGIN_PAGE = "loginPage";
    private static final String ACTION_LOGIN = "login";
    private static final String ACTION_LOGOUT = "logout";

    private static final String ACTION_REGISTER_PAGE = "registerPage";
    private static final String ACTION_REGISTER = "register";

    private static final String ACTION_FORGOT_PAGE = "forgotPage";
    private static final String ACTION_FORGOT = "forgot";

    private static final String ACTION_RESET_PAGE = "resetPage";
    private static final String ACTION_RESET = "reset";

    private static final String ACTION_VERIFY_EMAIL = "verifyEmail";

    /* =========================
       Views
       ========================= */

    private static final String LOGIN_PAGE
            = "/auth/login.jsp";

    private static final String REGISTER_PAGE
            = "/auth/register.jsp";

    private static final String FORGOT_PASSWORD_PAGE
            = "/auth/forgot-password.jsp";

    private static final String RESET_PASSWORD_PAGE
            = "/auth/reset-password.jsp";

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        prepareEncoding(request, response);

        String action = getAction(request);

        try {
            switch (action) {
                case ACTION_LOGOUT:
                    logout(request, response);
                    break;

                case ACTION_VERIFY_EMAIL:
                    verifyEmail(request, response);
                    break;

                case ACTION_REGISTER_PAGE:
                    forward(request, response, REGISTER_PAGE);
                    break;

                case ACTION_FORGOT_PAGE:
                    forward(request, response, FORGOT_PASSWORD_PAGE);
                    break;

                case ACTION_RESET_PAGE:
                    showResetPasswordPage(request, response);
                    break;

                case ACTION_LOGIN_PAGE:
                default:
                    forward(request, response, LOGIN_PAGE);
                    break;
            }

        } catch (Exception e) {
            throw new ServletException(
                    "Cannot process authentication request.",
                    e
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        prepareEncoding(request, response);

        String action = getAction(request);

        try {
            switch (action) {
                case ACTION_LOGIN:
                    login(request, response);
                    break;

                case ACTION_REGISTER:
                    register(request, response);
                    break;

                case ACTION_FORGOT:
                    forgotPassword(request, response);
                    break;

                case ACTION_RESET:
                    resetPassword(request, response);
                    break;

                default:
                    response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Unsupported authentication action."
                    );
                    break;
            }

        } catch (IllegalArgumentException e) {
            handleValidationError(
                    request,
                    response,
                    action,
                    e.getMessage()
            );

        } catch (Exception e) {
            throw new ServletException(
                    "Cannot process authentication request.",
                    e
            );
        }
    }

    /**
     * Đăng nhập tài khoản.
     */
    private void login(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        String username = trim(
                request.getParameter("username")
        );

        String password = request.getParameter("password");

        if (username.isEmpty()
                || password == null
                || password.isEmpty()) {

            throw new IllegalArgumentException(
                    "Username and password are required."
            );
        }

        User user = authService.login(
                username,
                password
        );

        if (user == null) {
            throw new IllegalArgumentException(
                    "Invalid username or password."
            );
        }

        /*
         * Hủy session cũ để hạn chế session fixation,
         * sau đó tạo session mới cho người dùng.
         */
        HttpSession oldSession
                = request.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession newSession
                = request.getSession(true);

        newSession.setAttribute("user", user);

        response.sendRedirect(
                request.getContextPath()
                + "/MainController?action=home"
        );
    }

    /**
     * Đăng xuất tài khoản.
     */
    private void logout(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        HttpSession session
                = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        response.sendRedirect(
                request.getContextPath()
                + "/MainController?action=home"
        );
    }

    /**
     * Đăng ký tài khoản mới.
     */
    private void register(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String username = trim(
                request.getParameter("username")
        );

        String email = trim(
                request.getParameter("email")
        );

        String password = request.getParameter("password");

        String fullName = trim(
                request.getParameter("fullName")
        );

        validateRegistration(
                username,
                email,
                password,
                fullName
        );

        authService.register(
                username,
                email,
                password,
                fullName
        );

        request.setAttribute(
                "message",
                "Registration successful. "
                + "Please check your email to verify the account."
        );

        forward(request, response, LOGIN_PAGE);
    }

    /**
     * Gửi yêu cầu quên mật khẩu.
     */
    private void forgotPassword(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String email = trim(
                request.getParameter("email")
        );

        if (email.isEmpty()) {
            throw new IllegalArgumentException(
                    "Email is required."
            );
        }

        if (!isValidEmail(email)) {
            throw new IllegalArgumentException(
                    "Email format is invalid."
            );
        }

        authService.forgot(email);

        /*
         * Không xác nhận email có tồn tại hay không,
         * tránh để lộ tài khoản trong hệ thống.
         */
        request.setAttribute(
                "message",
                "If the account exists, "
                + "a password reset email has been sent."
        );

        forward(request, response, LOGIN_PAGE);
    }

    /**
     * Hiển thị trang đặt lại mật khẩu.
     */
    private void showResetPasswordPage(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String token = trim(
                request.getParameter("token")
        );

        if (token.isEmpty()) {
            request.setAttribute(
                    "error",
                    "Password reset token is missing."
            );
        }

        request.setAttribute("token", token);

        forward(
                request,
                response,
                RESET_PASSWORD_PAGE
        );
    }

    /**
     * Đặt lại mật khẩu.
     */
    private void resetPassword(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String token = trim(
                request.getParameter("token")
        );

        String password
                = request.getParameter("password");

        if (token.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password reset token is required."
            );
        }

        if (password == null
                || password.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "New password is required."
            );
        }

        if (password.length() < 6) {
            throw new IllegalArgumentException(
                    "Password must contain at least 6 characters."
            );
        }

        boolean resetSuccessful
                = authService.reset(token, password);

        if (!resetSuccessful) {
            request.setAttribute(
                    "token",
                    token
            );

            throw new IllegalArgumentException(
                    "The reset token is invalid or has expired."
            );
        }

        request.setAttribute(
                "message",
                "Password reset successful. "
                + "You can now log in."
        );

        forward(request, response, LOGIN_PAGE);
    }

    /**
     * Xác minh email bằng token.
     */
    private void verifyEmail(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String token = trim(
                request.getParameter("token")
        );

        boolean verified = false;

        if (!token.isEmpty()) {
            verified = authService.verifyEmail(token);
        }

        if (verified) {
            request.setAttribute(
                    "message",
                    "Email verified successfully. "
                    + "You can now log in."
            );
        } else {
            request.setAttribute(
                    "error",
                    "The verification token is invalid or has expired."
            );
        }

        forward(request, response, LOGIN_PAGE);
    }

    /**
     * Hiển thị lại đúng form khi dữ liệu không hợp lệ.
     */
    private void handleValidationError(
            HttpServletRequest request,
            HttpServletResponse response,
            String action,
            String errorMessage)
            throws ServletException, IOException {

        request.setAttribute(
                "error",
                errorMessage == null
                        ? "Invalid request data."
                        : errorMessage
        );

        switch (action) {
            case ACTION_REGISTER:
                preserveRegistrationInput(request);

                forward(
                        request,
                        response,
                        REGISTER_PAGE
                );
                break;

            case ACTION_FORGOT:
                request.setAttribute(
                        "emailInput",
                        trim(request.getParameter("email"))
                );

                forward(
                        request,
                        response,
                        FORGOT_PASSWORD_PAGE
                );
                break;

            case ACTION_RESET:
                request.setAttribute(
                        "token",
                        trim(request.getParameter("token"))
                );

                forward(
                        request,
                        response,
                        RESET_PASSWORD_PAGE
                );
                break;

            case ACTION_LOGIN:
            default:
                request.setAttribute(
                        "usernameInput",
                        trim(request.getParameter("username"))
                );

                forward(
                        request,
                        response,
                        LOGIN_PAGE
                );
                break;
        }
    }

    /**
     * Giữ lại thông tin form đăng ký khi xảy ra lỗi.
     * Không lưu lại mật khẩu.
     */
    private void preserveRegistrationInput(
            HttpServletRequest request) {

        request.setAttribute(
                "usernameInput",
                trim(request.getParameter("username"))
        );

        request.setAttribute(
                "emailInput",
                trim(request.getParameter("email"))
        );

        request.setAttribute(
                "fullNameInput",
                trim(request.getParameter("fullName"))
        );
    }

    /**
     * Kiểm tra dữ liệu đăng ký.
     */
    private void validateRegistration(
            String username,
            String email,
            String password,
            String fullName) {

        if (username.isEmpty()) {
            throw new IllegalArgumentException(
                    "Username is required."
            );
        }

        if (email.isEmpty()) {
            throw new IllegalArgumentException(
                    "Email is required."
            );
        }

        if (!isValidEmail(email)) {
            throw new IllegalArgumentException(
                    "Email format is invalid."
            );
        }

        if (fullName.isEmpty()) {
            throw new IllegalArgumentException(
                    "Full name is required."
            );
        }

        if (password == null
                || password.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Password is required."
            );
        }

        if (password.length() < 6) {
            throw new IllegalArgumentException(
                    "Password must contain at least 6 characters."
            );
        }
    }

    /**
     * Chuẩn bị UTF-8 trước khi đọc parameter.
     */
    private void prepareEncoding(
            HttpServletRequest request,
            HttpServletResponse response)
            throws java.io.UnsupportedEncodingException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
    }

    /**
     * Lấy action và tránh giá trị null.
     */
    private String getAction(
            HttpServletRequest request) {

        String action = request.getParameter("action");

        return action == null
                ? ACTION_LOGIN_PAGE
                : action.trim();
    }

    /**
     * Chuyển tiếp request đến JSP.
     */
    private void forward(
            HttpServletRequest request,
            HttpServletResponse response,
            String page)
            throws ServletException, IOException {

        request.getRequestDispatcher(page)
                .forward(request, response);
    }

    /**
     * Kiểm tra định dạng email cơ bản.
     */
    private boolean isValidEmail(String email) {
        return email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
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