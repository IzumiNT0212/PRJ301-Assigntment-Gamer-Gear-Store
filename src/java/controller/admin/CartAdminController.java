package controller.admin;

import entity.Cart;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import service.CartAdminService;
import service.UserService;

@WebServlet(
        name = "CartAdminController",
        urlPatterns = {"/admin/carts"}
)
public class CartAdminController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String CART_PAGE = "/admin/carts.jsp";

    private final CartAdminService cartService
            = new CartAdminService();
    private final UserService userService
            = new UserService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            if ("cartAdminEdit".equals(
                    request.getParameter("action"))) {

                int cartID = parseRequiredInteger(
                        request.getParameter("id"),
                        "Cart ID"
                );

                Cart cart = cartService.get(cartID);
                if (cart == null) {
                    response.sendError(
                            HttpServletResponse.SC_NOT_FOUND,
                            "Cart does not exist."
                    );
                    return;
                }

                request.setAttribute("editCart", cart);
            }

            loadPageData(request);
            request.getRequestDispatcher(CART_PAGE)
                    .forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Cart ID is invalid."
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            String action = request.getParameter("action");

            if ("cartAdminDelete".equals(action)) {
                int cartID = parseRequiredInteger(
                        request.getParameter("id"),
                        "Cart ID"
                );
                cartService.delete(cartID);
            } else {
                Integer cartID = parseOptionalInteger(
                        request.getParameter("id")
                );
                int userID = parseRequiredInteger(
                        request.getParameter("userID"),
                        "User ID"
                );

                cartService.save(cartID, userID);
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=cartAdmin"
            );

        } catch (NumberFormatException e) {
            handleError(
                    request,
                    response,
                    "Cart ID or User ID is invalid."
            );
        } catch (IllegalArgumentException e) {
            handleError(request, response, e.getMessage());
        }
    }

    private void loadPageData(HttpServletRequest request) {
        request.setAttribute("carts", cartService.all());
        request.setAttribute("users", userService.all());
    }

    private void handleError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {

        request.setAttribute("error", message);
        loadPageData(request);
        request.getRequestDispatcher(CART_PAGE)
                .forward(request, response);
    }

    private int parseRequiredInteger(
            String value,
            String fieldName) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        return Integer.parseInt(value.trim());
    }

    private Integer parseOptionalInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return Integer.valueOf(value.trim());
    }
}
