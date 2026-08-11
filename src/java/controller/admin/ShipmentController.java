package controller.admin;

import entity.Order;
import entity.Shipment;
import java.io.IOException;
import java.time.LocalDateTime;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import service.OrderService;
import service.ShipmentService;

@WebServlet(
        name = "ShipmentController",
        urlPatterns = {"/admin/shipments"}
)
public class ShipmentController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String SHIPMENT_PAGE
            = "/admin/shipments.jsp";

    private final ShipmentService shipmentService
            = new ShipmentService();

    private final OrderService orderService
            = new OrderService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            request.setAttribute(
                    "shipments",
                    shipmentService.all()
            );

            request.getRequestDispatcher(SHIPMENT_PAGE)
                    .forward(request, response);

        } catch (Exception e) {
            throw new ServletException(
                    "Cannot load shipment list.",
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

        String action = request.getParameter("action");

        try {
            if ("shipmentDelete".equals(action)) {
                deleteShipment(request);
            } else {
                saveShipment(request);
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=shipmentList"
            );

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Shipment ID or Order ID is invalid."
            );

        } catch (IllegalArgumentException e) {
            request.setAttribute(
                    "error",
                    e.getMessage()
            );

            request.setAttribute(
                    "shipments",
                    shipmentService.all()
            );

            request.getRequestDispatcher(SHIPMENT_PAGE)
                    .forward(request, response);

        } catch (Exception e) {
            throw new ServletException(
                    "Cannot process shipment request.",
                    e
            );
        }
    }

    /**
     * Thêm shipment mới hoặc cập nhật shipment hiện có.
     *
     * @param request request chứa dữ liệu shipment
     */
    private void saveShipment(
            HttpServletRequest request) {

        Integer shipmentID = parseInteger(
                request.getParameter("id")
        );

        Integer orderID = parseInteger(
                request.getParameter("orderID")
        );

        String carrier = trim(
                request.getParameter("carrier")
        );

        String trackingNumber = trim(
                request.getParameter("trackingNumber")
        );

        String shipmentStatus = trim(
                request.getParameter("shipmentStatus")
        ).toUpperCase();

        String shippingNote = trim(
                request.getParameter("shippingNote")
        );

        validateShipmentData(
                orderID,
                carrier,
                shipmentStatus
        );

        Order order = orderService.get(orderID);

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order does not exist."
            );
        }

        Shipment shipment;

        if (shipmentID == null) {
            shipment = new Shipment();
        } else {
            shipment = shipmentService.get(shipmentID);

            if (shipment == null) {
                throw new IllegalArgumentException(
                        "Shipment does not exist."
                );
            }
        }

        shipment.setOrder(order);
        shipment.setCarrier(carrier);
        shipment.setTrackingNumber(trackingNumber);
        shipment.setShipmentStatus(shipmentStatus);
        shipment.setShippingNote(shippingNote);

        updateShipmentDates(
                shipment,
                shipmentStatus
        );

        shipmentService.save(shipment);
    }

    /**
     * Xóa shipment theo ID.
     *
     * @param request request chứa shipment ID
     */
    private void deleteShipment(
            HttpServletRequest request) {

        Integer shipmentID = parseInteger(
                request.getParameter("id")
        );

        if (shipmentID == null) {
            throw new IllegalArgumentException(
                    "Shipment ID is required."
            );
        }

        Shipment shipment
                = shipmentService.get(shipmentID);

        if (shipment == null) {
            throw new IllegalArgumentException(
                    "Shipment does not exist."
            );
        }

        shipmentService.delete(shipmentID);
    }

    /**
     * Cập nhật ngày giao hàng dựa trên trạng thái shipment.
     *
     * @param shipment shipment cần cập nhật
     * @param shipmentStatus trạng thái mới
     */
    private void updateShipmentDates(
            Shipment shipment,
            String shipmentStatus) {

        LocalDateTime currentTime
                = LocalDateTime.now();

        if ("SHIPPED".equals(shipmentStatus)
                && shipment.getShippedDate() == null) {

            shipment.setShippedDate(currentTime);
        }

        if ("DELIVERED".equals(shipmentStatus)) {

            if (shipment.getShippedDate() == null) {
                shipment.setShippedDate(currentTime);
            }

            if (shipment.getDeliveredDate() == null) {
                shipment.setDeliveredDate(currentTime);
            }
        }
    }

    /**
     * Kiểm tra dữ liệu shipment trước khi lưu.
     *
     * @param orderID mã đơn hàng
     * @param carrier đơn vị vận chuyển
     * @param shipmentStatus trạng thái giao hàng
     */
    private void validateShipmentData(
            Integer orderID,
            String carrier,
            String shipmentStatus) {

        if (orderID == null) {
            throw new IllegalArgumentException(
                    "Order ID is required."
            );
        }

        if (carrier.isEmpty()) {
            throw new IllegalArgumentException(
                    "Carrier is required."
            );
        }

        if (!isValidShipmentStatus(shipmentStatus)) {
            throw new IllegalArgumentException(
                    "Shipment status is invalid."
            );
        }
    }

    /**
     * Kiểm tra trạng thái shipment hợp lệ.
     *
     * @param shipmentStatus trạng thái cần kiểm tra
     * @return true nếu trạng thái hợp lệ
     */
    private boolean isValidShipmentStatus(
            String shipmentStatus) {

        return "PREPARING".equals(shipmentStatus)
                || "SHIPPED".equals(shipmentStatus)
                || "DELIVERED".equals(shipmentStatus)
                || "CANCELLED".equals(shipmentStatus);
    }

    /**
     * Chuyển chuỗi thành Integer.
     *
     * @param value giá trị cần chuyển
     * @return Integer hoặc null nếu chuỗi trống
     */
    private Integer parseInteger(String value) {
        if (value == null
                || value.trim().isEmpty()) {

            return null;
        }

        return Integer.valueOf(value.trim());
    }

    /**
     * Loại bỏ khoảng trắng và tránh NullPointerException.
     *
     * @param value chuỗi đầu vào
     * @return chuỗi đã trim hoặc chuỗi rỗng
     */
    private String trim(String value) {
        return value == null
                ? ""
                : value.trim();
    }
}