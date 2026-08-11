package controller.order;

import dto.VNPayCallbackResult;
import java.io.IOException;
import java.math.BigDecimal;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import service.OrderService;
import utils.VNPayUtil;

@WebServlet(
        name = "VNPayController",
        urlPatterns = {
            "/vnpay-return",
            "/vnpay-ipn"
        }
)
public class VNPayController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String PAYMENT_RESULT_PAGE
            = "/payment-result.jsp";

    private final OrderService orderService
            = new OrderService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        processCallback(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        processCallback(request, response);
    }

    private void processCallback(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        boolean ipnRequest = "/vnpay-ipn".equals(
                request.getServletPath()
        );

        if (!VNPayUtil.verify(request.getParameterMap())) {
            VNPayCallbackResult invalidChecksum
                    = new VNPayCallbackResult(
                            "97",
                            "Invalid VNPay checksum.",
                            false,
                            false,
                            null,
                            request.getParameter("vnp_TxnRef")
                    );

            respond(
                    request,
                    response,
                    ipnRequest,
                    invalidChecksum
            );
            return;
        }

        try {
            BigDecimal returnedAmount
                    = VNPayUtil.parseReturnedAmount(
                            request.getParameter("vnp_Amount")
                    );

            VNPayCallbackResult result
                    = orderService.processVNPayCallback(
                            request.getParameter("vnp_TxnRef"),
                            returnedAmount,
                            request.getParameter("vnp_ResponseCode"),
                            request.getParameter("vnp_TransactionStatus"),
                            request.getParameter("vnp_TransactionNo"),
                            request.getParameter("vnp_BankCode")
                    );

            respond(
                    request,
                    response,
                    ipnRequest,
                    result
            );

        } catch (IllegalArgumentException exception) {
            VNPayCallbackResult invalidData
                    = new VNPayCallbackResult(
                            "99",
                            exception.getMessage(),
                            false,
                            false,
                            null,
                            request.getParameter("vnp_TxnRef")
                    );

            respond(
                    request,
                    response,
                    ipnRequest,
                    invalidData
            );

        } catch (Exception exception) {
            if (ipnRequest) {
                writeJson(
                        response,
                        "99",
                        "Unknown processing error."
                );
            } else {
                throw new ServletException(
                        "Cannot process VNPay callback.",
                        exception
                );
            }
        }
    }

    private void respond(
            HttpServletRequest request,
            HttpServletResponse response,
            boolean ipnRequest,
            VNPayCallbackResult result)
            throws ServletException, IOException {

        if (ipnRequest) {
            writeJson(
                    response,
                    result.getResponseCode(),
                    result.getMessage()
            );
            return;
        }

        request.setAttribute(
                "paymentSuccess",
                result.isPaymentSuccessful()
        );
        request.setAttribute(
                "paymentMessage",
                result.getMessage()
        );
        request.setAttribute(
                "paymentStateChanged",
                result.isStateChanged()
        );
        request.setAttribute(
                "orderID",
                result.getOrderID()
        );
        request.setAttribute(
                "orderNumber",
                result.getOrderNumber()
        );

        request.getRequestDispatcher(PAYMENT_RESULT_PAGE)
                .forward(request, response);
    }

    private void writeJson(
            HttpServletResponse response,
            String responseCode,
            String message)
            throws IOException {

        response.setContentType(
                "application/json;charset=UTF-8"
        );

        response.getWriter().print(
                "{\"RspCode\":\""
                + jsonEscape(responseCode)
                + "\",\"Message\":\""
                + jsonEscape(message)
                + "\"}"
        );
    }

    private String jsonEscape(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }
}
