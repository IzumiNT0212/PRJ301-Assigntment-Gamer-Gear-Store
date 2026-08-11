package filter;

import entity.User;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Restricts administration features to Admin and Staff roles.
 */
public class AuthorizationFilter implements Filter {

    private static final Set<String> ADMIN_ACTIONS
            = Collections.unmodifiableSet(
                    new HashSet<>(Arrays.asList(
                            "userList",
                            "userForm",
                            "userSave",
                            "userDelete",
                            "roleList",
                            "roleEdit",
                            "roleSave",
                            "roleDelete",
                            "categoryList",
                            "categoryEdit",
                            "categorySave",
                            "categoryDelete",
                            "brandList",
                            "brandEdit",
                            "brandSave",
                            "brandDelete",
                            "productCreate",
                            "productUpdate",
                            "productDelete",
                            "imageList",
                            "imageEdit",
                            "imageSave",
                            "imageDelete",
                            "cartAdmin",
                            "cartAdminEdit",
                            "cartAdminSave",
                            "cartAdminDelete",
                            "orderAdmin",
                            "orderStatus",
                            "orderDelete",
                            "orderDetailAdmin",
                            "orderDetailEdit",
                            "orderDetailSave",
                            "orderDetailDelete",
                            "paymentAdmin",
                            "paymentUpdate",
                            "paymentRefund",
                            "paymentDelete",
                            "reviewList",
                            "reviewEdit",
                            "voucherList",
                            "voucherSave",
                            "voucherDelete",
                            "shipmentList",
                            "shipmentSave",
                            "shipmentDelete",
                            "dashboard"
                    ))
            );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No initialization required.
    }

    @Override
    public void doFilter(
            ServletRequest servletRequest,
            ServletResponse servletResponse,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request
                = (HttpServletRequest) servletRequest;
        HttpServletResponse response
                = (HttpServletResponse) servletResponse;

        String action = request.getParameter("action");
        String servletPath = request.getServletPath();

        boolean adminAction = ADMIN_ACTIONS.contains(action);
        boolean adminPath = isAdminOnlyPath(
                servletPath,
                request.getMethod(),
                action
        );

        if (adminAction || adminPath) {
            HttpSession session = request.getSession(false);
            Object userObject = session == null
                    ? null
                    : session.getAttribute("user");

            if (!(userObject instanceof User)
                    || !hasAdminRole((User) userObject)) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN
                );
                return;
            }
        }

        chain.doFilter(servletRequest, servletResponse);
    }

    private boolean isAdminOnlyPath(
            String servletPath,
            String method,
            String action) {

        if (servletPath == null) {
            return false;
        }

        if (servletPath.startsWith("/admin/")) {
            return true;
        }

        if ("/product-images".equals(servletPath)
                || "/payments".equals(servletPath)
                || "/order-details".equals(servletPath)) {
            return true;
        }

        /*
         * GET /reviews is the administration review list.
         * Customer review creation/deletion is handled through POST actions.
         */
        return "/reviews".equals(servletPath)
                && "GET".equalsIgnoreCase(method)
                && (action == null
                || action.trim().isEmpty()
                || "reviewList".equals(action));
    }

    private boolean hasAdminRole(User user) {
        if (user == null || user.getRole() == null) {
            return false;
        }

        String roleName = user.getRole().getRoleName();

        return "Admin".equalsIgnoreCase(roleName)
                || "Staff".equalsIgnoreCase(roleName);
    }

    @Override
    public void destroy() {
        // No resources to release.
    }
}
