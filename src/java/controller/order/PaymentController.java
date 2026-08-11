package controller.order;

import entity.Payment;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import service.OrderService;
import service.PaymentService;

@WebServlet(
        name = "PaymentController",
        urlPatterns = {"/payments"}
)
public class PaymentController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String PAYMENT_PAGE
            = "/admin/payments.jsp";

    private final PaymentService paymentService
            = new PaymentService();
    private final OrderService orderService
            = new OrderService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        loadPageData(request);
        request.getRequestDispatcher(PAYMENT_PAGE)
                .forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            int paymentID = parseRequiredInteger(
                    request.getParameter("id"),
                    "Payment ID"
            );

            Payment payment = paymentService.get(paymentID);

            if (payment == null) {
                throw new IllegalArgumentException(
                        "Payment does not exist."
                );
            }

            String action = request.getParameter("action");

            if ("paymentDelete".equals(action)) {
                deletePayment(payment);

            } else if ("paymentRefund".equals(action)) {
                orderService.markInternalRefund(paymentID);

            } else if ("paymentUpdate".equals(action)) {
                orderService.updatePaymentByAdmin(
                        paymentID,
                        request.getParameter("status"),
                        request.getParameter("transactionCode")
                );

            } else {
                throw new IllegalArgumentException(
                        "Unsupported payment action."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=paymentAdmin"
            );

        } catch (NumberFormatException exception) {
            handleError(
                    request,
                    response,
                    "Payment ID is invalid."
            );

        } catch (IllegalArgumentException exception) {
            handleError(
                    request,
                    response,
                    exception.getMessage()
            );
        }
    }

    private void deletePayment(Payment payment) {
        String status = payment.getPaymentStatus();

        if (!("PENDING".equals(status)
                || "FAILED".equals(status))) {

            throw new IllegalArgumentException(
                    "Only PENDING or FAILED payments can be deleted."
            );
        }

        if (payment.getOrder() != null
                && !"CANCELLED".equals(
                        payment.getOrder().getOrderStatus()
                )) {

            throw new IllegalArgumentException(
                    "Cancel the order before deleting its payment record."
            );
        }

        paymentService.delete(payment.getPaymentID());
    }

    private void loadPageData(HttpServletRequest request) {
        request.setAttribute(
                "payments",
                paymentService.all()
        );
    }

    private void handleError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {

        request.setAttribute("error", message);
        loadPageData(request);

        request.getRequestDispatcher(PAYMENT_PAGE)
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
}
