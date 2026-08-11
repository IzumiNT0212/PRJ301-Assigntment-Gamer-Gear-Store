package controller.order;

import entity.Address;
import entity.Order;
import entity.User;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import service.AddressService;
import service.CartService;
import service.OrderService;
import utils.VNPayUtil;

@WebServlet(
        name = "CheckoutController",
        urlPatterns = {"/checkout"}
)
public class CheckoutController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String CHECKOUT_PAGE
            = "/order/checkout.jsp";

    private final OrderService orderService
            = new OrderService();
    private final AddressService addressService
            = new AddressService();
    private final CartService cartService
            = new CartService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        User user = (User) request.getSession()
                .getAttribute("user");

        List<Address> userAddresses = new ArrayList<>();

        for (Address address : addressService.all()) {
            if (address.getUser() != null
                    && address.getUser().getUserID()
                            .equals(user.getUserID())) {

                userAddresses.add(address);
            }
        }

        request.setAttribute("addresses", userAddresses);
        request.setAttribute(
                "cartItems",
                cartService.items(user.getUserID())
        );
        request.setAttribute(
                "total",
                cartService.total(user.getUserID())
        );

        request.getRequestDispatcher(CHECKOUT_PAGE)
                .forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        User user = (User) request.getSession()
                .getAttribute("user");

        String paymentMethod = request.getParameter(
                "paymentMethod"
        );

        try {
            Order order = orderService.checkout(
                    user.getUserID(),
                    Integer.parseInt(
                            request.getParameter("addressID")
                    ),
                    request.getParameter("voucherCode"),
                    paymentMethod,
                    request.getParameter("note")
            );

            if ("VNPAY".equalsIgnoreCase(paymentMethod)) {
                String paymentURL = VNPayUtil.createUrl(
                        order.getTotalAmount().longValueExact(),
                        order.getOrderNumber(),
                        request.getRemoteAddr()
                );

                response.sendRedirect(paymentURL);
                return;
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=orderDetail&id="
                    + order.getOrderID()
            );

        } catch (Exception exception) {
            request.setAttribute(
                    "error",
                    exception.getMessage()
            );

            doGet(request, response);
        }
    }
}
