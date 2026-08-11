package controller;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(
        name = "MainController",
        urlPatterns = {"/MainController"}
)
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5L * 1024 * 1024,
        maxRequestSize = 6L * 1024 * 1024
)
public class MainController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String DEFAULT_ACTION = "home";

    private static final Map<String, String> ROUTES = createRoutes();

    /**
     * Khởi tạo danh sách action và servlet xử lý tương ứng.
     *
     * @return danh sách route không thể chỉnh sửa
     */
    private static Map<String, String> createRoutes() {
        Map<String, String> routes = new HashMap<>();

        // Product và ProductImage
        addRoutes(
                routes,
                "/products",
                "home",
                "productList",
                "productDetail",
                "productCreate",
                "productUpdate",
                "productDelete"
        );

        addRoutes(
                routes,
                "/product-images",
                "imageList",
                "imageEdit",
                "imageSave",
                "imageDelete"
        );

        // Authentication
        addRoutes(
                routes,
                "/auth",
                "loginPage",
                "login",
                "logout",
                "registerPage",
                "register",
                "forgotPage",
                "forgot",
                "resetPage",
                "reset",
                "verifyEmail"
        );

        // Cart và Checkout
        addRoutes(
                routes,
                "/cart",
                "cart",
                "cartClear"
        );

        addRoutes(
                routes,
                "/cart-item",
                "cartAdd",
                "cartUpdate",
                "cartRemove"
        );

        addRoutes(
                routes,
                "/admin/carts",
                "cartAdmin",
                "cartAdminEdit",
                "cartAdminSave",
                "cartAdminDelete"
        );

        addRoutes(
                routes,
                "/checkout",
                "checkoutPage",
                "checkout"
        );

        // Order và OrderDetail
        addRoutes(
                routes,
                "/orders",
                "orderHistory",
                "orderDetail",
                "orderCancel",
                "orderAdmin",
                "orderStatus",
                "orderDelete"
        );

        addRoutes(
                routes,
                "/order-details",
                "orderDetailAdmin",
                "orderDetailEdit",
                "orderDetailSave",
                "orderDetailDelete"
        );

        // Payment
        addRoutes(
                routes,
                "/payments",
                "paymentAdmin",
                "paymentUpdate",
                "paymentRefund",
                "paymentDelete"
        );

        // Review
        addRoutes(
                routes,
                "/reviews",
                "reviewList",
                "reviewEdit",
                "reviewSave",
                "reviewDelete"
        );

        // Address
        addRoutes(
                routes,
                "/addresses",
                "addressList",
                "addressSave",
                "addressDelete"
        );

        // Wishlist
        addRoutes(
                routes,
                "/wishlist",
                "wishlist",
                "wishlistAdd",
                "wishlistDelete"
        );

        // User management
        addRoutes(
                routes,
                "/admin/users",
                "userList",
                "userForm",
                "userSave",
                "userDelete"
        );

        // Role management
        addRoutes(
                routes,
                "/admin/roles",
                "roleList",
                "roleEdit",
                "roleSave",
                "roleDelete"
        );

        // Category management
        addRoutes(
                routes,
                "/admin/categories",
                "categoryList",
                "categoryEdit",
                "categorySave",
                "categoryDelete"
        );

        // Brand management
        addRoutes(
                routes,
                "/admin/brands",
                "brandList",
                "brandEdit",
                "brandSave",
                "brandDelete"
        );

        // Voucher management
        addRoutes(
                routes,
                "/admin/vouchers",
                "voucherList",
                "voucherSave",
                "voucherDelete"
        );

        // Shipment management
        addRoutes(
                routes,
                "/admin/shipments",
                "shipmentList",
                "shipmentSave",
                "shipmentDelete"
        );

        // Dashboard
        addRoutes(
                routes,
                "/admin/dashboard",
                "dashboard"
        );

        return Collections.unmodifiableMap(routes);
    }

    /**
     * Thêm nhiều action cùng chuyển đến một servlet.
     *
     * @param routes danh sách route
     * @param target servlet tiếp nhận request
     * @param actions các action được hỗ trợ
     */
    private static void addRoutes(
            Map<String, String> routes,
            String target,
            String... actions) {

        for (String action : actions) {
            routes.put(action, target);
        }
    }

    /**
     * Xử lý chung cho cả GET và POST.
     *
     * @param request request từ client
     * @param response response trả về client
     * @throws ServletException lỗi servlet
     * @throws IOException lỗi nhập xuất
     */
    protected void processRequest(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // Phải đặt encoding trước khi gọi getParameter().
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String action = request.getParameter("action");

        if (action == null || action.trim().isEmpty()) {
            action = DEFAULT_ACTION;
        } else {
            action = action.trim();
        }

        String target = ROUTES.get(action);

        if (target == null) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Action not found: " + action
            );
            return;
        }

        RequestDispatcher dispatcher
                = request.getRequestDispatcher(target);

        dispatcher.forward(request, response);
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        processRequest(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        processRequest(request, response);
    }
}