package controller.admin;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import javax.persistence.EntityManager;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import utils.JpaUtil;
import utils.JsonUtil;

@WebServlet(
        name = "DashboardController",
        urlPatterns = {"/admin/dashboard"}
)
public class DashboardController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String DASHBOARD_PAGE
            = "/admin/dashboard.jsp";

    private static final String COUNT_USERS_QUERY
            = "SELECT COUNT(u) "
            + "FROM User u";

    private static final String COUNT_ACTIVE_PRODUCTS_QUERY
            = "SELECT COUNT(p) "
            + "FROM Product p "
            + "WHERE p.isActive = TRUE";

    private static final String COUNT_ORDERS_QUERY
            = "SELECT COUNT(o) "
            + "FROM Order o";

    private static final String TOTAL_REVENUE_QUERY
            = "SELECT SUM(o.totalAmount) "
            + "FROM Order o "
            + "WHERE o.orderStatus = 'COMPLETED'";

    private static final String ORDER_STATUS_QUERY
            = "SELECT o.orderStatus, COUNT(o) "
            + "FROM Order o "
            + "GROUP BY o.orderStatus";

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        EntityManager entityManager = null;

        try {
            entityManager = JpaUtil.getEntityManager();

            Long userCount = getUserCount(entityManager);
            Long productCount = getActiveProductCount(entityManager);
            Long orderCount = getOrderCount(entityManager);
            BigDecimal revenue = getTotalRevenue(entityManager);
            List<Object[]> orderStatusData
                    = getOrderStatusData(entityManager);

            request.setAttribute("userCount", userCount);
            request.setAttribute("productCount", productCount);
            request.setAttribute("orderCount", orderCount);
            request.setAttribute("revenue", revenue);

            request.setAttribute(
                    "statusData",
                    JsonUtil.toJson(orderStatusData)
            );

            request.getRequestDispatcher(DASHBOARD_PAGE)
                    .forward(request, response);

        } catch (Exception e) {
            throw new ServletException(
                    "Cannot load dashboard data.",
                    e
            );

        } finally {
            closeEntityManager(entityManager);
        }
    }

    /**
     * Đếm tổng số người dùng.
     *
     * @param entityManager EntityManager đang hoạt động
     * @return tổng số người dùng
     */
    private Long getUserCount(EntityManager entityManager) {
        return entityManager.createQuery(
                COUNT_USERS_QUERY,
                Long.class
        ).getSingleResult();
    }

    /**
     * Đếm số sản phẩm đang hoạt động.
     *
     * @param entityManager EntityManager đang hoạt động
     * @return tổng số sản phẩm đang hoạt động
     */
    private Long getActiveProductCount(
            EntityManager entityManager) {

        return entityManager.createQuery(
                COUNT_ACTIVE_PRODUCTS_QUERY,
                Long.class
        ).getSingleResult();
    }

    /**
     * Đếm tổng số đơn hàng.
     *
     * @param entityManager EntityManager đang hoạt động
     * @return tổng số đơn hàng
     */
    private Long getOrderCount(EntityManager entityManager) {
        return entityManager.createQuery(
                COUNT_ORDERS_QUERY,
                Long.class
        ).getSingleResult();
    }

    /**
     * Tính tổng doanh thu của các đơn hàng đã hoàn thành.
     *
     * @param entityManager EntityManager đang hoạt động
     * @return tổng doanh thu
     */
    private BigDecimal getTotalRevenue(
            EntityManager entityManager) {

        BigDecimal revenue = entityManager.createQuery(
                TOTAL_REVENUE_QUERY,
                BigDecimal.class
        ).getSingleResult();

        return revenue == null
                ? BigDecimal.ZERO
                : revenue;
    }

    /**
     * Lấy số lượng đơn hàng theo từng trạng thái.
     *
     * Mỗi phần tử Object[] gồm:
     * - index 0: orderStatus
     * - index 1: số lượng đơn hàng
     *
     * @param entityManager EntityManager đang hoạt động
     * @return dữ liệu trạng thái đơn hàng
     */
    private List<Object[]> getOrderStatusData(
            EntityManager entityManager) {

        return entityManager.createQuery(
                ORDER_STATUS_QUERY,
                Object[].class
        ).getResultList();
    }

    /**
     * Đóng EntityManager an toàn.
     *
     * @param entityManager EntityManager cần đóng
     */
    private void closeEntityManager(
            EntityManager entityManager) {

        if (entityManager != null
                && entityManager.isOpen()) {

            entityManager.close();
        }
    }
}