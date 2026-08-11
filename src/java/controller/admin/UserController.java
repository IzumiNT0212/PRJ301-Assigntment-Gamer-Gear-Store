package controller.admin;

import entity.Role;
import entity.User;
import java.io.IOException;
import java.time.LocalDateTime;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import service.RoleService;
import service.UserService;
import utils.PasswordUtil;

@WebServlet(
        name = "UserController",
        urlPatterns = {"/admin/users"}
)
public class UserController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String USER_PAGE
            = "/admin/users.jsp";

    private static final String ACTION_USER_FORM
            = "userForm";

    private static final String ACTION_USER_DELETE
            = "userDelete";

    private final UserService userService
            = new UserService();

    private final RoleService roleService
            = new RoleService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            loadUserForEditing(request);
            showPage(request, response);

        } catch (NumberFormatException exception) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "User ID is invalid."
            );

        } catch (IllegalArgumentException exception) {
            request.setAttribute(
                    "error",
                    exception.getMessage()
            );

            showPage(request, response);
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {
            if (ACTION_USER_DELETE.equals(action)) {
                deactivateUser(request);
            } else {
                saveUser(request);
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=userList"
            );

        } catch (NumberFormatException exception) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "User ID or Role ID is invalid."
            );

        } catch (IllegalArgumentException exception) {
            request.setAttribute(
                    "error",
                    exception.getMessage()
            );

            restoreEditUser(request);
            showPage(request, response);

        } catch (Exception exception) {
            throw new ServletException(
                    "Cannot process user request.",
                    exception
            );
        }
    }

    private void loadUserForEditing(
            HttpServletRequest request) {

        if (!ACTION_USER_FORM.equals(
                request.getParameter("action")
        )) {
            return;
        }

        Integer userID = parseInteger(
                request.getParameter("id")
        );

        if (userID == null) {
            throw new IllegalArgumentException(
                    "User ID is required."
            );
        }

        User user = userService.get(userID);

        if (user == null
                || "DELETED".equalsIgnoreCase(
                        user.getStatus()
                )) {
            throw new IllegalArgumentException(
                    "User does not exist or has been deleted."
            );
        }

        request.setAttribute(
                "editUser",
                user
        );
    }

    private void saveUser(
            HttpServletRequest request) {

        Integer userID = parseInteger(
                request.getParameter("id")
        );

        Integer roleID = parseInteger(
                request.getParameter("roleID")
        );

        if (roleID == null) {
            throw new IllegalArgumentException(
                    "Role is required."
            );
        }

        Role role = roleService.get(roleID);

        if (role == null
                || Boolean.FALSE.equals(
                        role.getIsActive()
                )) {
            throw new IllegalArgumentException(
                    "Selected role does not exist."
            );
        }

        String password = request.getParameter("password");

        User user;

        if (userID == null) {
            user = new User();
            user.setCreatedAt(LocalDateTime.now());
            user.setIsEmailVerified(true);

            if (password == null
                    || password.trim().length() < 6) {
                throw new IllegalArgumentException(
                        "Password must contain at least 6 characters."
                );
            }
        } else {
            user = userService.get(userID);

            if (user == null
                    || "DELETED".equalsIgnoreCase(
                            user.getStatus()
                    )) {
                throw new IllegalArgumentException(
                        "User does not exist or has been deleted."
                );
            }
        }

        user.setRole(role);
        user.setUsername(
                request.getParameter("username")
        );
        user.setEmail(
                request.getParameter("email")
        );
        user.setFullName(
                request.getParameter("fullName")
        );
        user.setPhone(
                request.getParameter("phone")
        );
        user.setStatus(
                request.getParameter("status")
        );
        user.setUpdatedAt(LocalDateTime.now());

        if (password != null
                && !password.trim().isEmpty()) {

            if (password.trim().length() < 6) {
                throw new IllegalArgumentException(
                        "Password must contain at least 6 characters."
                );
            }

            user.setPasswordHash(
                    PasswordUtil.hash(password.trim())
            );
        }

        userService.save(user);
    }

    private void deactivateUser(
            HttpServletRequest request) {

        Integer userID = parseInteger(
                request.getParameter("id")
        );

        if (userID == null) {
            throw new IllegalArgumentException(
                    "User ID is required."
            );
        }

        HttpSession session = request.getSession(false);

        User currentUser = session == null
                ? null
                : (User) session.getAttribute("user");

        Integer currentUserID = currentUser == null
                ? null
                : currentUser.getUserID();

        userService.deletePermanently(
                userID,
                currentUserID
        );
    }

    private void restoreEditUser(
            HttpServletRequest request) {

        Integer userID = parseInteger(
                request.getParameter("id")
        );

        if (userID == null) {
            return;
        }

        User user = userService.get(userID);

        if (user == null) {
            return;
        }

        user.setUsername(
                request.getParameter("username")
        );
        user.setEmail(
                request.getParameter("email")
        );
        user.setFullName(
                request.getParameter("fullName")
        );
        user.setPhone(
                request.getParameter("phone")
        );
        user.setStatus(
                request.getParameter("status")
        );

        Integer roleID = parseInteger(
                request.getParameter("roleID")
        );

        if (roleID != null) {
            Role role = roleService.get(roleID);

            if (role != null) {
                user.setRole(role);
            }
        }

        request.setAttribute(
                "editUser",
                user
        );
    }

    private void showPage(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute(
                "users",
                userService.all()
        );

        request.setAttribute(
                "roles",
                roleService.all()
        );

        request.getRequestDispatcher(USER_PAGE)
                .forward(request, response);
    }

    private Integer parseInteger(String value) {
        if (value == null
                || value.trim().isEmpty()) {
            return null;
        }

        return Integer.valueOf(value.trim());
    }
}
