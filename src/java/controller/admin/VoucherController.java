package controller.admin;

import entity.Voucher;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import service.VoucherService;

@WebServlet(
        name = "VoucherController",
        urlPatterns = {"/admin/vouchers"}
)
public class VoucherController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VOUCHER_PAGE
            = "/admin/vouchers.jsp";

    private static final String ACTION_DELETE
            = "voucherDelete";

    private final VoucherService voucherService
            = new VoucherService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            loadPageData(request);

            request.getRequestDispatcher(VOUCHER_PAGE)
                    .forward(request, response);

        } catch (Exception e) {
            throw new ServletException(
                    "Cannot load voucher management page.",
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
            if (ACTION_DELETE.equals(action)) {
                deleteVoucher(request);
            } else {
                saveVoucher(request);
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=voucherList"
            );

        } catch (NumberFormatException e) {
            handleValidationError(
                    request,
                    response,
                    "Voucher data contains an invalid number."
            );

        } catch (DateTimeParseException e) {
            handleValidationError(
                    request,
                    response,
                    "Voucher date and time format is invalid."
            );

        } catch (IllegalArgumentException e) {
            handleValidationError(
                    request,
                    response,
                    e.getMessage()
            );

        } catch (Exception e) {
            throw new ServletException(
                    "Cannot process voucher request.",
                    e
            );
        }
    }

    /**
     * Nạp dữ liệu cần thiết cho trang quản lý voucher.
     *
     * @param request request hiện tại
     */
    private void loadPageData(
            HttpServletRequest request) {

        request.setAttribute(
                "vouchers",
                voucherService.all()
        );
    }

    /**
     * Thêm voucher mới hoặc cập nhật voucher hiện có.
     *
     * @param request request chứa dữ liệu voucher
     */
    private void saveVoucher(
            HttpServletRequest request) {

        Integer voucherID = parseInteger(
                request.getParameter("id")
        );

        String code = trim(
                request.getParameter("code")
        ).toUpperCase();

        String description = trim(
                request.getParameter("description")
        );

        String discountType = trim(
                request.getParameter("discountType")
        ).toUpperCase();

        BigDecimal discountValue = parseBigDecimal(
                request.getParameter("discountValue"),
                "Discount value"
        );

        BigDecimal minOrderAmount = parseBigDecimal(
                request.getParameter("minOrderAmount"),
                "Minimum order amount"
        );

        BigDecimal maxDiscountAmount = parseBigDecimal(
                request.getParameter("maxDiscountAmount"),
                "Maximum discount amount"
        );

        Integer quantity = parseRequiredInteger(
                request.getParameter("quantity"),
                "Quantity"
        );

        LocalDateTime startDate = parseDateTime(
                request.getParameter("startDate"),
                "Start date"
        );

        LocalDateTime endDate = parseDateTime(
                request.getParameter("endDate"),
                "End date"
        );

        validateVoucherData(
                code,
                discountType,
                discountValue,
                minOrderAmount,
                maxDiscountAmount,
                quantity,
                startDate,
                endDate
        );

        Voucher voucher;

        if (voucherID == null) {
            voucher = new Voucher();
        } else {
            voucher = voucherService.get(voucherID);

            if (voucher == null) {
                throw new IllegalArgumentException(
                        "Voucher does not exist."
                );
            }
        }

        voucher.setCode(code);
        voucher.setDescription(description);
        voucher.setDiscountType(discountType);
        voucher.setDiscountValue(discountValue);
        voucher.setMinOrderAmount(minOrderAmount);
        voucher.setMaxDiscountAmount(maxDiscountAmount);
        voucher.setQuantity(quantity);
        voucher.setStartDate(startDate);
        voucher.setEndDate(endDate);
        voucher.setIsActive(true);

        voucherService.save(voucher);
    }

    /**
     * Xóa voucher theo ID.
     *
     * @param request request chứa voucher ID
     */
    private void deleteVoucher(
            HttpServletRequest request) {

        Integer voucherID = parseInteger(
                request.getParameter("id")
        );

        if (voucherID == null) {
            throw new IllegalArgumentException(
                    "Voucher ID is required."
            );
        }

        Voucher voucher = voucherService.get(voucherID);

        if (voucher == null) {
            throw new IllegalArgumentException(
                    "Voucher does not exist."
            );
        }

        voucherService.delete(voucherID);
    }

    /**
     * Kiểm tra dữ liệu voucher trước khi lưu.
     */
    private void validateVoucherData(
            String code,
            String discountType,
            BigDecimal discountValue,
            BigDecimal minOrderAmount,
            BigDecimal maxDiscountAmount,
            Integer quantity,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        if (code.isEmpty()) {
            throw new IllegalArgumentException(
                    "Voucher code is required."
            );
        }

        if (!isValidDiscountType(discountType)) {
            throw new IllegalArgumentException(
                    "Discount type must be PERCENT or FIXED."
            );
        }

        if (discountValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Discount value must be greater than 0."
            );
        }

        if ("PERCENT".equals(discountType)
                && discountValue.compareTo(
                        new BigDecimal("100")) > 0) {

            throw new IllegalArgumentException(
                    "Percentage discount cannot exceed 100."
            );
        }

        if (minOrderAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Minimum order amount cannot be negative."
            );
        }

        if (maxDiscountAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Maximum discount amount cannot be negative."
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than 0."
            );
        }

        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                    "End date must be after start date."
            );
        }
    }

    /**
     * Kiểm tra loại giảm giá hợp lệ.
     */
    private boolean isValidDiscountType(
            String discountType) {

        return "PERCENT".equals(discountType)
                || "FIXED".equals(discountType);
    }

    /**
     * Chuyển chuỗi thành Integer.
     * Trả về null nếu giá trị bị bỏ trống.
     */
    private Integer parseInteger(String value) {
        if (value == null
                || value.trim().isEmpty()) {

            return null;
        }

        return Integer.valueOf(value.trim());
    }

    /**
     * Chuyển chuỗi thành Integer bắt buộc.
     */
    private Integer parseRequiredInteger(
            String value,
            String fieldName) {

        Integer number = parseInteger(value);

        if (number == null) {
            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        return number;
    }

    /**
     * Chuyển chuỗi thành BigDecimal bắt buộc.
     */
    private BigDecimal parseBigDecimal(
            String value,
            String fieldName) {

        if (value == null
                || value.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        return new BigDecimal(value.trim());
    }

    /**
     * Chuyển chuỗi từ input datetime-local thành LocalDateTime.
     */
    private LocalDateTime parseDateTime(
            String value,
            String fieldName) {

        if (value == null
                || value.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        return LocalDateTime.parse(value.trim());
    }

    /**
     * Hiển thị lỗi nhập liệu tại trang quản lý voucher.
     */
    private void handleValidationError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {

        request.setAttribute("error", message);

        loadPageData(request);

        request.getRequestDispatcher(VOUCHER_PAGE)
                .forward(request, response);
    }

    /**
     * Loại bỏ khoảng trắng và tránh NullPointerException.
     */
    private String trim(String value) {
        return value == null
                ? ""
                : value.trim();
    }
}