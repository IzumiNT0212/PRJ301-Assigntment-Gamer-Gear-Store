package controller.admin;

import entity.Role;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import service.RoleService;

@WebServlet(
        name = "RoleController",
        urlPatterns = {"/admin/roles"}
)
public class RoleController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String ROLE_PAGE
            = "/admin/roles.jsp";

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
            String action = request.getParameter("action");

            if ("roleEdit".equals(action)) {
                Integer roleID = parseInteger(
                        request.getParameter("id")
                );

                if (roleID == null) {
                    throw new IllegalArgumentException(
                            "Role ID is required."
                    );
                }

                Role editRole = roleService.get(roleID);

                if (editRole == null
                        || Boolean.FALSE.equals(
                                editRole.getIsActive()
                        )) {
                    throw new IllegalArgumentException(
                            "Role does not exist or has been deleted."
                    );
                }

                request.setAttribute(
                        "editRole",
                        editRole
                );
            }

            showPage(request, response);

        } catch (NumberFormatException exception) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Role ID is invalid."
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
            if ("roleDelete".equals(action)) {
                deleteRole(request);
            } else {
                saveRole(request);
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=roleList"
            );

        } catch (NumberFormatException exception) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Role ID is invalid."
            );

        } catch (IllegalArgumentException exception) {
            request.setAttribute(
                    "error",
                    exception.getMessage()
            );

            restoreEditRole(request);
            showPage(request, response);

        } catch (Exception exception) {
            throw new ServletException(
                    "Cannot process role request.",
                    exception
            );
        }
    }

    private void saveRole(HttpServletRequest request) {
        Integer roleID = parseInteger(
                request.getParameter("id")
        );

        String roleName = trim(
                request.getParameter("roleName")
        );

        String description = trim(
                request.getParameter("description")
        );

        Role role;

        if (roleID == null) {
            role = new Role();
        } else {
            role = roleService.get(roleID);

            if (role == null) {
                throw new IllegalArgumentException(
                        "Role does not exist."
                );
            }
        }

        role.setRoleName(roleName);
        role.setDescription(description);
        role.setIsActive(true);

        roleService.save(role);
    }

    private void deleteRole(HttpServletRequest request) {
        Integer roleID = parseInteger(
                request.getParameter("id")
        );

        if (roleID == null) {
            throw new IllegalArgumentException(
                    "Role ID is required."
            );
        }

        roleService.deactivate(roleID);
    }

    private void restoreEditRole(
            HttpServletRequest request) {

        Integer roleID = parseInteger(
                request.getParameter("id")
        );

        if (roleID == null) {
            return;
        }

        Role role = roleService.get(roleID);

        if (role != null) {
            role.setRoleName(
                    trim(request.getParameter("roleName"))
            );

            role.setDescription(
                    trim(request.getParameter("description"))
            );

            request.setAttribute(
                    "editRole",
                    role
            );
        }
    }

    private void showPage(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute(
                "roles",
                roleService.all()
        );

        request.getRequestDispatcher(ROLE_PAGE)
                .forward(request, response);
    }

    private Integer parseInteger(String value) {
        if (value == null
                || value.trim().isEmpty()) {
            return null;
        }

        return Integer.valueOf(value.trim());
    }

    private String trim(String value) {
        return value == null
                ? ""
                : value.trim();
    }
}
