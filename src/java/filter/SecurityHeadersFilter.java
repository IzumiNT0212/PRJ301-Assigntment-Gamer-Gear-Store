package filter;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;

/**
 * Adds a small set of browser security headers.
 */
public class SecurityHeadersFilter implements Filter {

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

        HttpServletResponse response
                = (HttpServletResponse) servletResponse;

        response.setHeader(
                "X-Content-Type-Options",
                "nosniff"
        );
        response.setHeader(
                "X-Frame-Options",
                "SAMEORIGIN"
        );
        response.setHeader(
                "Referrer-Policy",
                "strict-origin-when-cross-origin"
        );

        chain.doFilter(servletRequest, servletResponse);
    }

    @Override
    public void destroy() {
        // No resources to release.
    }
}
