package filter;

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
 * Requires a signed-in user for customer-only features.
 */
public class AuthenticationFilter implements Filter {

    private static final Set<String> PROTECTED_ACTIONS
            = Collections.unmodifiableSet(
                    new HashSet<>(Arrays.asList(
                            "cart",
                            "cartAdd",
                            "cartUpdate",
                            "cartRemove",
                            "cartClear",
                            "checkoutPage",
                            "checkout",
                            "orderHistory",
                            "orderDetail",
                            "orderCancel",
                            "reviewSave",
                            "reviewDelete",
                            "addressList",
                            "addressSave",
                            "addressDelete",
                            "wishlist",
                            "wishlistAdd",
                            "wishlistDelete"
                    ))
            );

    private static final Set<String> PROTECTED_PATHS
            = Collections.unmodifiableSet(
                    new HashSet<>(Arrays.asList(
                            "/cart",
                            "/cart-item",
                            "/api/cart",
                            "/checkout",
                            "/orders",
                            "/addresses",
                            "/wishlist"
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

        boolean protectedAction
                = PROTECTED_ACTIONS.contains(action);
        boolean protectedPath
                = PROTECTED_PATHS.contains(servletPath);

        if (protectedAction || protectedPath) {
            HttpSession session = request.getSession(false);
            Object user = session == null
                    ? null
                    : session.getAttribute("user");

            if (user == null) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/MainController?action=loginPage"
                );
                return;
            }
        }

        chain.doFilter(servletRequest, servletResponse);
    }

    @Override
    public void destroy() {
        // No resources to release.
    }
}
