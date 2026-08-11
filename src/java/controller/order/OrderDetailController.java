package controller.order;

import entity.Order;
import entity.OrderDetail;
import entity.Product;
import java.io.IOException;
import java.math.BigDecimal;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import service.OrderDetailService;
import service.OrderService;
import service.ProductService;

@WebServlet(
        name = "OrderDetailController",
        urlPatterns = {"/order-details"}
)
public class OrderDetailController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String DETAIL_PAGE
            = "/admin/order-details.jsp";

    private final OrderDetailService detailService
            = new OrderDetailService();
    private final OrderService orderService
            = new OrderService();
    private final ProductService productService
            = new ProductService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            if ("orderDetailEdit".equals(
                    request.getParameter("action"))) {

                int detailID = parseRequiredInteger(
                        request.getParameter("id"),
                        "Order detail ID"
                );

                OrderDetail editDetail
                        = detailService.get(detailID);

                if (editDetail == null) {
                    response.sendError(
                            HttpServletResponse.SC_NOT_FOUND,
                            "Order detail does not exist."
                    );
                    return;
                }

                request.setAttribute(
                        "editDetail",
                        editDetail
                );
            }

            loadPageData(request);
            request.getRequestDispatcher(DETAIL_PAGE)
                    .forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Order detail ID is invalid."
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

            if ("orderDetailDelete".equals(action)) {
                int detailID = parseRequiredInteger(
                        request.getParameter("id"),
                        "Order detail ID"
                );
                detailService.delete(detailID);
            } else {
                saveDetail(request);
            }

            redirectToList(request, response);

        } catch (NumberFormatException e) {
            handleError(
                    request,
                    response,
                    "Order, product, quantity or price contains an invalid number."
            );
        } catch (IllegalArgumentException e) {
            handleError(request, response, e.getMessage());
        }
    }

    private void saveDetail(HttpServletRequest request) {
        Integer detailID = parseOptionalInteger(
                request.getParameter("id")
        );

        int orderID = parseRequiredInteger(
                request.getParameter("orderID"),
                "Order ID"
        );

        int productID = parseRequiredInteger(
                request.getParameter("productID"),
                "Product ID"
        );

        int quantity = parseRequiredInteger(
                request.getParameter("quantity"),
                "Quantity"
        );

        BigDecimal unitPrice = parseRequiredDecimal(
                request.getParameter("unitPrice"),
                "Unit price"
        );

        BigDecimal discountPercent = parseOptionalDecimal(
                request.getParameter("discountPercent")
        );

        if (discountPercent == null) {
            discountPercent = BigDecimal.ZERO;
        }

        validateNumbers(
                quantity,
                unitPrice,
                discountPercent
        );

        Order order = orderService.get(orderID);
        if (order == null) {
            throw new IllegalArgumentException(
                    "Order does not exist."
            );
        }

        Product product = productService.get(productID);
        if (product == null) {
            throw new IllegalArgumentException(
                    "Product does not exist."
            );
        }

        OrderDetail detail;
        if (detailID == null) {
            detail = new OrderDetail();
        } else {
            detail = detailService.get(detailID);
            if (detail == null) {
                throw new IllegalArgumentException(
                        "Order detail does not exist."
                );
            }
        }

        String productName = trim(
                request.getParameter("productName")
        );

        BigDecimal lineTotal = unitPrice
                .multiply(BigDecimal.valueOf(quantity))
                .multiply(
                        BigDecimal.ONE.subtract(
                                discountPercent.movePointLeft(2)
                        )
                );

        detail.setOrder(order);
        detail.setProduct(product);
        detail.setProductName(
                productName.isEmpty()
                        ? product.getProductName()
                        : productName
        );
        detail.setQuantity(quantity);
        detail.setUnitPrice(unitPrice);
        detail.setDiscountPercent(discountPercent);
        detail.setLineTotal(lineTotal);

        detailService.save(detail);
    }

    private void validateNumbers(
            int quantity,
            BigDecimal unitPrice,
            BigDecimal discountPercent) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than 0."
            );
        }

        if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Unit price cannot be negative."
            );
        }

        if (discountPercent.compareTo(BigDecimal.ZERO) < 0
                || discountPercent.compareTo(
                        new BigDecimal("100")) > 0) {

            throw new IllegalArgumentException(
                    "Discount percent must be between 0 and 100."
            );
        }
    }

    private void loadPageData(HttpServletRequest request) {
        request.setAttribute("details", detailService.all());
        request.setAttribute("orders", orderService.all());
        request.setAttribute("products", productService.all());
    }

    private void handleError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {

        request.setAttribute("error", message);
        loadPageData(request);
        request.getRequestDispatcher(DETAIL_PAGE)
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

    private BigDecimal parseRequiredDecimal(
            String value,
            String fieldName) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        return new BigDecimal(value.trim());
    }

    private BigDecimal parseOptionalDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return new BigDecimal(value.trim());
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private void redirectToList(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/MainController?action=orderDetailAdmin"
        );
    }
}
