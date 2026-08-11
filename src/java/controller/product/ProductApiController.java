package controller.product;

import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import service.ProductService;
import utils.JsonUtil;

@WebServlet(
        name = "ProductApiController",
        urlPatterns = {"/api/products"}
)
public class ProductApiController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;

    private final ProductService productService
            = new ProductService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");

        response.setCharacterEncoding("UTF-8");
        response.setContentType(
                "application/json; charset=UTF-8"
        );

        String keyword = trimToNull(
                request.getParameter("q")
        );

        try {
            Object products = productService.search(
                    keyword,
                    null,
                    null,
                    null,
                    null,
                    DEFAULT_PAGE,
                    DEFAULT_PAGE_SIZE
            );

            response.setStatus(
                    HttpServletResponse.SC_OK
            );

            response.getWriter().print(
                    JsonUtil.toJson(products)
            );

        } catch (IllegalArgumentException exception) {
            sendJsonError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    exception.getMessage()
            );

        } catch (Exception exception) {
            sendJsonError(
                    response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Cannot load product data."
            );
        }
    }

    private void sendJsonError(
            HttpServletResponse response,
            int status,
            String message)
            throws IOException {

        response.setStatus(status);

        ErrorResponse errorResponse
                = new ErrorResponse(message);

        response.getWriter().print(
                JsonUtil.toJson(errorResponse)
        );
    }

    private String trimToNull(String value) {
        if (value == null
                || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }

    private static class ErrorResponse {

        private final boolean success;
        private final String message;

        private ErrorResponse(String message) {
            this.success = false;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }
}