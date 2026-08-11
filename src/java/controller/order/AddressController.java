package controller.order;

import entity.Address;
import entity.User;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import service.AddressService;

@WebServlet(
        name = "AddressController",
        urlPatterns = {"/addresses"}
)
public class AddressController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String ADDRESS_PAGE
            = "/account/addresses.jsp";

    private static final String ACTION_DELETE
            = "addressDelete";

    private final AddressService addressService
            = new AddressService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        prepareEncoding(request, response);

        User currentUser = getCurrentUser(request);

        if (currentUser == null) {
            redirectToLogin(request, response);
            return;
        }

        try {
            request.setAttribute(
                    "addresses",
                    getAddressesByUser(currentUser)
            );

            request.getRequestDispatcher(ADDRESS_PAGE)
                    .forward(request, response);

        } catch (Exception e) {
            throw new ServletException(
                    "Cannot load address list.",
                    e
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        /*
         * Phải đặt UTF-8 trước khi gọi getParameter().
         */
        prepareEncoding(request, response);

        User currentUser = getCurrentUser(request);

        if (currentUser == null) {
            redirectToLogin(request, response);
            return;
        }

        String action = request.getParameter("action");

        try {
            if (ACTION_DELETE.equals(action)) {
                deleteAddress(request, currentUser);
            } else {
                saveAddress(request, currentUser);
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=addressList"
            );

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Address ID is invalid."
            );

        } catch (IllegalArgumentException e) {
            request.setAttribute(
                    "error",
                    e.getMessage()
            );

            request.setAttribute(
                    "addresses",
                    getAddressesByUser(currentUser)
            );

            request.getRequestDispatcher(ADDRESS_PAGE)
                    .forward(request, response);

        } catch (SecurityException e) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    e.getMessage()
            );

        } catch (Exception e) {
            throw new ServletException(
                    "Cannot process address request.",
                    e
            );
        }
    }

    /**
     * Thêm địa chỉ mới hoặc cập nhật địa chỉ hiện có.
     */
    private void saveAddress(
            HttpServletRequest request,
            User currentUser) {

        Integer addressID = parseInteger(
                request.getParameter("id")
        );

        String receiverName = trim(
                request.getParameter("receiverName")
        );

        String receiverPhone = trim(
                request.getParameter("receiverPhone")
        );

        String province = trim(
                request.getParameter("province")
        );

        String district = trim(
                request.getParameter("district")
        );

        String ward = trim(
                request.getParameter("ward")
        );

        String detailAddress = trim(
                request.getParameter("detailAddress")
        );

        boolean isDefault
                = request.getParameter("isDefault") != null;

        validateAddressData(
                receiverName,
                receiverPhone,
                province,
                district,
                ward,
                detailAddress
        );

        Address address;

        if (addressID == null) {
            address = new Address();
            address.setUser(currentUser);
            address.setCreatedAt(LocalDateTime.now());

        } else {
            address = addressService.get(addressID);

            if (address == null) {
                throw new IllegalArgumentException(
                        "Address does not exist."
                );
            }

            validateOwnership(address, currentUser);

            /*
             * Không đặt lại createdAt mỗi khi cập nhật.
             */
            if (address.getCreatedAt() == null) {
                address.setCreatedAt(LocalDateTime.now());
            }
        }

        address.setReceiverName(receiverName);
        address.setReceiverPhone(receiverPhone);
        address.setProvince(province);
        address.setDistrict(district);
        address.setWard(ward);
        address.setDetailAddress(detailAddress);
        address.setIsDefault(isDefault);

        addressService.save(address);
    }

    /**
     * Xóa địa chỉ của người dùng hiện tại.
     */
    private void deleteAddress(
            HttpServletRequest request,
            User currentUser) {

        Integer addressID = parseInteger(
                request.getParameter("id")
        );

        if (addressID == null) {
            throw new IllegalArgumentException(
                    "Address ID is required."
            );
        }

        Address address = addressService.get(addressID);

        if (address == null) {
            throw new IllegalArgumentException(
                    "Address does not exist."
            );
        }

        /*
         * Không cho phép người dùng xóa địa chỉ
         * của tài khoản khác bằng cách sửa ID trên URL/form.
         */
        validateOwnership(address, currentUser);

        addressService.delete(addressID);
    }

    /**
     * Lọc các địa chỉ thuộc người dùng hiện tại.
     */
    private List<Address> getAddressesByUser(
            User currentUser) {

        List<Address> userAddresses
                = new ArrayList<>();

        List<Address> allAddresses
                = addressService.all();

        if (allAddresses == null) {
            return userAddresses;
        }

        for (Address address : allAddresses) {
            if (address == null
                    || address.getUser() == null) {
                continue;
            }

            if (Objects.equals(
                    address.getUser().getUserID(),
                    currentUser.getUserID()
            )) {
                userAddresses.add(address);
            }
        }

        return userAddresses;
    }

    /**
     * Kiểm tra địa chỉ có thuộc người dùng hiện tại hay không.
     */
    private void validateOwnership(
            Address address,
            User currentUser) {

        if (address.getUser() == null
                || !Objects.equals(
                        address.getUser().getUserID(),
                        currentUser.getUserID()
                )) {

            throw new SecurityException(
                    "You are not allowed to modify this address."
            );
        }
    }

    /**
     * Kiểm tra dữ liệu địa chỉ.
     */
    private void validateAddressData(
            String receiverName,
            String receiverPhone,
            String province,
            String district,
            String ward,
            String detailAddress) {

        if (receiverName.isEmpty()) {
            throw new IllegalArgumentException(
                    "Receiver name is required."
            );
        }

        if (receiverPhone.isEmpty()) {
            throw new IllegalArgumentException(
                    "Receiver phone is required."
            );
        }

        if (!receiverPhone.matches("[0-9+\\s-]{8,20}")) {
            throw new IllegalArgumentException(
                    "Receiver phone format is invalid."
            );
        }

        if (province.isEmpty()) {
            throw new IllegalArgumentException(
                    "Province is required."
            );
        }

        if (district.isEmpty()) {
            throw new IllegalArgumentException(
                    "District is required."
            );
        }

        if (ward.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ward is required."
            );
        }

        if (detailAddress.isEmpty()) {
            throw new IllegalArgumentException(
                    "Detail address is required."
            );
        }
    }

    /**
     * Lấy user đang đăng nhập.
     */
    private User getCurrentUser(
            HttpServletRequest request) {

        HttpSession session
                = request.getSession(false);

        if (session == null) {
            return null;
        }

        Object userObject
                = session.getAttribute("user");

        if (!(userObject instanceof User)) {
            return null;
        }

        return (User) userObject;
    }

    /**
     * Chuyển về trang đăng nhập.
     */
    private void redirectToLogin(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/MainController?action=loginPage"
        );
    }

    /**
     * Cấu hình UTF-8 trước khi đọc dữ liệu form.
     */
    private void prepareEncoding(
            HttpServletRequest request,
            HttpServletResponse response)
            throws java.io.UnsupportedEncodingException {

        request.setCharacterEncoding("UTF-8");

        response.setCharacterEncoding("UTF-8");
        response.setContentType(
                "text/html;charset=UTF-8"
        );
    }

    /**
     * Chuyển chuỗi thành Integer.
     */
    private Integer parseInteger(String value) {
        if (value == null
                || value.trim().isEmpty()) {

            return null;
        }

        return Integer.valueOf(value.trim());
    }

    /**
     * Trim chuỗi và tránh NullPointerException.
     */
    private String trim(String value) {
        return value == null
                ? ""
                : value.trim();
    }
}