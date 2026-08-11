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
import utils.CsrfUtil;

/**
 * Performs basic CSRF validation for state-changing requests.
 */
public class CsrfFilter implements Filter {

    private static final Set<String> EXCLUDED_ACTIONS
            = Collections.unmodifiableSet(
                    new HashSet<>(Arrays.asList(
                            "login",
                            "register",
                            "forgot",
                            "reset"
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

        boolean postRequest
                = "POST".equalsIgnoreCase(request.getMethod());
        boolean excludedAction
                = EXCLUDED_ACTIONS.contains(action);
        boolean paymentCallback
                = servletPath != null
                && servletPath.contains("vnpay");

        if (postRequest
                && !excludedAction
                && !paymentCallback
                && !CsrfUtil.valid(request)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid CSRF token"
            );
            return;
        }

        chain.doFilter(servletRequest, servletResponse);
    }

    @Override
    public void destroy() {
        // No resources to release.
    }
}
