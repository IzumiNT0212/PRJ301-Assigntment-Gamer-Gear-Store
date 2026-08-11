package service;

import entity.Role;
import entity.User;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import repository.RoleRepository;
import repository.UserRepository;
import utils.AppConfig;
import utils.MailUtil;
import utils.PasswordUtil;
import utils.TokenUtil;

public class AuthService {

    private static final int CUSTOMER_ROLE_ID = 3;

    /*
     * Database hiện chỉ cho phép ACTIVE, BLOCKED và DELETED.
     * Tài khoản chưa verify được đặt BLOCKED + isEmailVerified=false.
     * Sau khi verify thành công, status chuyển thành ACTIVE.
     */
    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_BLOCKED = "BLOCKED";

    private final UserRepository users
            = new UserRepository();

    private final RoleRepository roles
            = new RoleRepository();

    public User login(
            String username,
            String password) {

        User user = users.findByUsername(username);

        if (user == null
                || !PasswordUtil.verify(
                        password,
                        user.getPasswordHash()
                )) {
            return null;
        }

        if (!Boolean.TRUE.equals(
                user.getIsEmailVerified()
        )) {
            throw new IllegalArgumentException(
                    "Please verify your email before logging in."
            );
        }

        if (STATUS_BLOCKED.equalsIgnoreCase(
                user.getStatus()
        )) {
            throw new IllegalArgumentException(
                    "This account has been blocked."
            );
        }

        if (!STATUS_ACTIVE.equalsIgnoreCase(
                user.getStatus()
        )) {
            return null;
        }

        return user;
    }

    public User register(
            String username,
            String email,
            String password,
            String fullName) {

        User usernameOwner = users.findByUsername(username);
        User emailOwner = users.findByEmail(email);

        rejectActiveConflict(usernameOwner);
        rejectActiveConflict(emailOwner);

        removeReusableDeletedAccount(usernameOwner);

        if (emailOwner != null
                && (usernameOwner == null
                || !emailOwner.getUserID().equals(
                        usernameOwner.getUserID()
                ))) {
            removeReusableDeletedAccount(emailOwner);
        }

        if (users.findByUsername(username) != null
                || users.findByEmail(email) != null) {
            throw new IllegalArgumentException(
                    "Username or email already exists."
            );
        }

        Role customerRole = roles.find(
                CUSTOMER_ROLE_ID
        );

        if (customerRole == null) {
            throw new IllegalStateException(
                    "Customer role does not exist."
            );
        }

        User user = new User();
        user.setRole(customerRole);
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(
                PasswordUtil.hash(password)
        );
        user.setFullName(fullName);

        user.setIsEmailVerified(false);
        user.setStatus(STATUS_BLOCKED);

        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        user.setVerificationToken(
                TokenUtil.random()
        );
        user.setVerificationTokenExpiry(
                LocalDateTime.now().plusHours(24)
        );

        users.create(user);

        String verificationLink = buildVerificationLink(
                user.getVerificationToken()
        );

        String html
                = "<div style='font-family:Arial,sans-serif'>"
                + "<h2>Verify your GamerGear account</h2>"
                + "<p>Hello "
                + escapeHtml(user.getFullName())
                + ",</p>"
                + "<p>Please verify your email before logging in.</p>"
                + "<p><a href='"
                + verificationLink
                + "'>Verify email</a></p>"
                + "<p>This link expires after 24 hours.</p>"
                + "</div>";

        boolean sent = MailUtil.send(
                email,
                "Verify GamerGear account",
                html
        );

        if (!sent) {
            /*
             * Registration is not considered successful when the
             * verification email cannot be delivered.
             * Delete the new account so the user can try again
             * after the mail configuration is fixed.
             */
            if (user.getUserID() != null) {
                users.delete(user.getUserID());
            }

            throw new IllegalArgumentException(
                    "The account was not created because the verification "
                    + "email could not be sent. Please check the mail "
                    + "configuration and try again."
            );
        }

        return user;
    }

    public boolean verifyEmail(String token) {
        User user = users.findByVerificationToken(
                token
        );

        if (user == null
                || user.getVerificationTokenExpiry() == null
                || user.getVerificationTokenExpiry()
                        .isBefore(LocalDateTime.now())) {
            return false;
        }

        user.setIsEmailVerified(true);
        user.setStatus(STATUS_ACTIVE);

        user.setVerificationToken(null);
        user.setVerificationTokenExpiry(null);
        user.setUpdatedAt(LocalDateTime.now());

        users.save(user);

        return true;
    }

    public void forgot(String email) {
        User user = users.findByEmail(email);

        if (user == null) {
            return;
        }

        user.setResetToken(TokenUtil.random());
        user.setResetTokenExpiry(
                LocalDateTime.now().plusMinutes(30)
        );
        user.setUpdatedAt(LocalDateTime.now());

        users.save(user);

        String link = AppConfig.get("app.baseUrl")
                + "/MainController?action=resetPage&token="
                + encode(user.getResetToken());

        MailUtil.send(
                email,
                "Reset GamerGear password",
                "<div style='font-family:Arial,sans-serif'>"
                + "<h2>Reset password</h2>"
                + "<p><a href='" + link + "'>"
                + "Reset password"
                + "</a></p>"
                + "<p>This link expires after 30 minutes.</p>"
                + "</div>"
        );
    }

    public boolean reset(
            String token,
            String password) {

        User user = users.findByResetToken(token);

        if (user == null
                || user.getResetTokenExpiry() == null
                || user.getResetTokenExpiry()
                        .isBefore(LocalDateTime.now())) {
            return false;
        }

        user.setPasswordHash(
                PasswordUtil.hash(password)
        );
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        user.setUpdatedAt(LocalDateTime.now());

        users.save(user);

        return true;
    }


    private void rejectActiveConflict(User user) {
        if (user == null) {
            return;
        }

        if (!"DELETED".equalsIgnoreCase(
                user.getStatus()
        )) {
            throw new IllegalArgumentException(
                    "Username or email already exists."
            );
        }
    }

    /**
     * Removes an old soft-deleted account so its username and email can be
     * registered again. Accounts with order history are intentionally kept
     * to preserve transaction data.
     */
    private void removeReusableDeletedAccount(User user) {
        if (user == null
                || !"DELETED".equalsIgnoreCase(
                        user.getStatus()
                )) {
            return;
        }

        long orderCount = users.countOrdersByUser(
                user.getUserID()
        );

        if (orderCount > 0L) {
            throw new IllegalArgumentException(
                    "This username or email belongs to a deleted account "
                    + "with order history and cannot be reused."
            );
        }

        users.deletePermanently(user.getUserID());
    }

    private String buildVerificationLink(
            String token) {

        String baseUrl = AppConfig.get(
                "app.baseUrl"
        );

        if (baseUrl == null
                || baseUrl.trim().isEmpty()) {
            throw new IllegalStateException(
                    "app.baseUrl is not configured."
            );
        }

        return baseUrl
                + "/MainController?action=verifyEmail&token="
                + encode(token);
    }

    private String encode(String value) {
        try {
            return URLEncoder.encode(
                    value,
                    "UTF-8"
            );
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Cannot encode email token.",
                    exception
            );
        }
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
