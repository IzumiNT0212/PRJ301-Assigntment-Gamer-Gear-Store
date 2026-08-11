package controller.order;

import entity.Order;
import entity.User;
import java.io.IOException;
import java.util.Objects;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import service.OrderService;
import service.ReviewService;

@WebServlet(
        name = "OrderController",
        urlPatterns = {"/orders"}
)
public class OrderController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String ORDER_HISTORY_PAGE
            = "/order/history.jsp";
    private static final String ORDER_DETAIL_PAGE
            = "/order/detail.jsp";
    private static final String ADMIN_ORDER_PAGE
            = "/admin/orders.jsp";

    private final OrderService orderService
            = new OrderService();

    private final ReviewService reviewService
            = new ReviewService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            redirectToLogin(request, response);
            return;
        }

        String action = request.getParameter("action");

        try {
            if ("orderAdmin".equals(action)) {
                requireAdmin(currentUser);
                request.setAttribute("orders", orderService.all());
                forward(request, response, ADMIN_ORDER_PAGE);
                return;
            }

            if ("orderDetail".equals(action)) {
                showOrderDetail(request, response, currentUser);
                return;
            }

            request.setAttribute(
                    "orders",
                    orderService.byUser(currentUser.getUserID())
            );

            forward(request, response, ORDER_HISTORY_PAGE);

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Order ID is invalid."
            );
        } catch (SecurityException e) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    e.getMessage()
            );
        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    e.getMessage()
            );
        } catch (Exception e) {
            throw new ServletException(
                    "Cannot load order information.",
                    e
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

        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            redirectToLogin(request, response);
            return;
        }

        String action = request.getParameter("action");

        try {
            int orderID = parseRequiredInteger(
                    request.getParameter("id"),
                    "Order ID"
            );

            if ("orderStatus".equals(action)) {
                requireAdmin(currentUser);
                orderService.status(
                        orderID,
                        request.getParameter("status")
                );
                redirect(request, response, "orderAdmin");
                return;
            }

            if ("orderDelete".equals(action)) {
                requireAdmin(currentUser);

                /*
                 * Order is historical business data, so Delete is
                 * implemented as a soft delete by changing its status
                 * to CANCELLED instead of removing the database row.
                 */
                orderService.status(orderID, "CANCELLED");
                redirect(request, response, "orderAdmin");
                return;
            }

            if (!"orderCancel".equals(action)) {
                throw new IllegalArgumentException(
                        "Unsupported order action."
                );
            }

            orderService.cancel(
                    currentUser.getUserID(),
                    orderID
            );

            redirect(request, response, "orderHistory");

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Order ID is invalid."
            );
        } catch (SecurityException e) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    e.getMessage()
            );
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute(
                    "flashError",
                    e.getMessage()
            );

            redirect(
                    request,
                    response,
                    isAdmin(currentUser)
                            ? "orderAdmin"
                            : "orderHistory"
            );
        } catch (Exception e) {
            throw new ServletException(
                    "Cannot process order request.",
                    e
            );
        }
    }

    private void showOrderDetail(
            HttpServletRequest request,
            HttpServletResponse response,
            User currentUser)
            throws ServletException, IOException {

        int orderID = parseRequiredInteger(
                request.getParameter("id"),
                "Order ID"
        );

        Order order = orderService.get(orderID);

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order does not exist."
            );
        }

        boolean owner = order.getUser() != null
                && Objects.equals(
                        order.getUser().getUserID(),
                        currentUser.getUserID()
                );

        if (!owner && !isAdmin(currentUser)) {
            throw new SecurityException(
                    "You are not allowed to view this order."
            );
        }

        entity.Payment payment
                = orderService.paymentByOrder(orderID);

        request.setAttribute("order", order);
        request.setAttribute(
                "orderDetails",
                orderService.detailsByOrder(orderID)
        );
        request.setAttribute(
                "payment",
                payment
        );

        boolean canReview = owner
                && payment != null
                && "PAID".equalsIgnoreCase(
                        payment.getPaymentStatus()
                )
                && !"CANCELLED".equalsIgnoreCase(
                        order.getOrderStatus()
                );

        request.setAttribute(
                "canReview",
                canReview
        );

        if (owner) {
            request.setAttribute(
                    "orderReviews",
                    reviewService.byOrderAndUser(
                            orderID,
                            currentUser.getUserID()
                    )
            );
        }

        forward(request, response, ORDER_DETAIL_PAGE);
    }

    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }

        Object userObject = session.getAttribute("user");
        return userObject instanceof User
                ? (User) userObject
                : null;
    }

    private void requireAdmin(User user) {
        if (!isAdmin(user)) {
            throw new SecurityException(
                    "Administrator permission is required."
            );
        }
    }

    private boolean isAdmin(User user) {
        if (user == null || user.getRole() == null) {
            return false;
        }

        String roleName = user.getRole().getRoleName();
        return "Admin".equalsIgnoreCase(roleName)
                || "Staff".equalsIgnoreCase(roleName);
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

    private void redirectToLogin(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/MainController?action=loginPage"
        );
    }

    private void redirect(
            HttpServletRequest request,
            HttpServletResponse response,
            String action)
            throws IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/MainController?action="
                + action
        );
    }

    private void forward(
            HttpServletRequest request,
            HttpServletResponse response,
            String page)
            throws ServletException, IOException {

        request.getRequestDispatcher(page)
                .forward(request, response);
    }
}
