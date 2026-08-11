package controller.order;

import entity.Order;
import entity.OrderDetail;
import entity.Product;
import entity.Review;
import entity.User;
import java.io.IOException;
import java.time.LocalDateTime;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import service.OrderService;
import service.ProductService;
import service.ReviewService;

@WebServlet(
        name = "ReviewController",
        urlPatterns = {"/reviews"}
)
public class ReviewController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String REVIEW_PAGE
            = "/admin/reviews.jsp";

    private final ReviewService reviewService
            = new ReviewService();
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
            if ("reviewEdit".equals(
                    request.getParameter("action"))) {

                int reviewID = parseRequiredInteger(
                        request.getParameter("id"),
                        "Review ID"
                );

                Review editReview = reviewService.get(reviewID);
                if (editReview == null) {
                    response.sendError(
                            HttpServletResponse.SC_NOT_FOUND,
                            "Review does not exist."
                    );
                    return;
                }

                request.setAttribute("editReview", editReview);
            }

            loadAdminPageData(request);
            request.getRequestDispatcher(REVIEW_PAGE)
                    .forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Review ID is invalid."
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
            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=loginPage"
            );
            return;
        }

        String action = request.getParameter("action");

        try {
            if ("reviewDelete".equals(action)) {
                deleteReview(request, currentUser);
            } else if ("reviewSave".equals(action)) {
                saveReview(request, currentUser);
            } else {
                throw new IllegalArgumentException(
                        "Unsupported review action."
                );
            }

            redirectAfterPost(request, response, currentUser);

        } catch (NumberFormatException e) {
            handlePostError(
                    request,
                    response,
                    currentUser,
                    "Review, order, product or rating contains an invalid number."
            );
        } catch (IllegalArgumentException e) {
            handlePostError(
                    request,
                    response,
                    currentUser,
                    e.getMessage()
            );
        } catch (SecurityException e) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    e.getMessage()
            );
        }
    }

    private void saveReview(
            HttpServletRequest request,
            User currentUser) {

        Integer reviewID = parseOptionalInteger(
                request.getParameter("id")
        );

        Review review;
        if (reviewID == null) {
            review = createCustomerReview(
                    request,
                    currentUser
            );
        } else {
            review = reviewService.get(reviewID);
            if (review == null) {
                throw new IllegalArgumentException(
                        "Review does not exist."
                );
            }

            validateReviewOwnership(review, currentUser);
        }

        int rating = parseRequiredInteger(
                request.getParameter("rating"),
                "Rating"
        );

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5."
            );
        }

        review.setRating(rating);
        review.setComment(
                trim(request.getParameter("comment"))
        );

        if (isAdmin(currentUser)) {
            review.setIsApproved(
                    request.getParameter("isApproved") != null
            );
        }

        review.setUpdatedAt(LocalDateTime.now());
        reviewService.save(review);
    }

    private Review createCustomerReview(
            HttpServletRequest request,
            User currentUser) {

        int orderID = parseRequiredInteger(
                request.getParameter("orderID"),
                "Order ID"
        );

        int productID = parseRequiredInteger(
                request.getParameter("productID"),
                "Product ID"
        );

        Order order = orderService.get(orderID);
        if (order == null
                || order.getUser() == null
                || !order.getUser().getUserID()
                        .equals(currentUser.getUserID())) {

            throw new SecurityException(
                    "Order does not belong to the current user."
            );
        }

        boolean purchased = false;

        for (OrderDetail detail
                : orderService.detailsByOrder(orderID)) {

            if (detail.getProduct() != null
                    && detail.getProduct().getProductID()
                            .equals(productID)) {

                purchased = true;
                break;
            }
        }

        if (!purchased) {
            throw new IllegalArgumentException(
                    "The product was not purchased in this order."
            );
        }

        Product product = productService.get(productID);
        if (product == null) {
            throw new IllegalArgumentException(
                    "Product does not exist."
            );
        }

        Review existingReview
                = reviewService.findByUserProductOrder(
                        currentUser.getUserID(),
                        productID,
                        orderID
                );

        if (existingReview != null) {
            /*
             * The database allows only one review for the same
             * user, product and order. Submitting again updates
             * the existing review instead of inserting a duplicate.
             */
            existingReview.setIsApproved(false);
            return existingReview;
        }

        Review review = new Review();
        review.setUser(currentUser);
        review.setProduct(product);
        review.setOrder(order);
        review.setCreatedAt(LocalDateTime.now());
        review.setIsApproved(false);

        return review;
    }

    private void deleteReview(
            HttpServletRequest request,
            User currentUser) {

        int reviewID = parseRequiredInteger(
                request.getParameter("id"),
                "Review ID"
        );

        Review review = reviewService.get(reviewID);
        if (review == null) {
            throw new IllegalArgumentException(
                    "Review does not exist."
            );
        }

        validateReviewOwnership(review, currentUser);
        reviewService.delete(reviewID);
    }

    private void validateReviewOwnership(
            Review review,
            User currentUser) {

        if (isAdmin(currentUser)) {
            return;
        }

        if (review.getUser() == null
                || !review.getUser().getUserID()
                        .equals(currentUser.getUserID())) {

            throw new SecurityException(
                    "You are not allowed to modify this review."
            );
        }
    }

    private void loadAdminPageData(
            HttpServletRequest request) {

        request.setAttribute(
                "reviews",
                reviewService.all()
        );
    }

    private void handlePostError(
            HttpServletRequest request,
            HttpServletResponse response,
            User currentUser,
            String message)
            throws ServletException, IOException {

        if (isAdmin(currentUser)) {
            request.setAttribute("error", message);

            Integer reviewID = null;
            try {
                reviewID = parseOptionalInteger(
                        request.getParameter("id")
                );
            } catch (NumberFormatException ignored) {
                // Keep the page usable even when an invalid ID was posted.
            }

            if (reviewID != null) {
                request.setAttribute(
                        "editReview",
                        reviewService.get(reviewID)
                );
            }

            loadAdminPageData(request);
            request.getRequestDispatcher(REVIEW_PAGE)
                    .forward(request, response);
            return;
        }

        request.getSession().setAttribute(
                "flashError",
                message
        );
        Integer orderID = null;

        try {
            orderID = parseOptionalInteger(
                    request.getParameter("orderID")
            );
        } catch (NumberFormatException ignored) {
            // Fall back to order history.
        }

        if (orderID != null) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=orderDetail&id="
                    + orderID
            );
            return;
        }

        response.sendRedirect(
                request.getContextPath()
                + "/MainController?action=orderHistory"
        );
    }

    private void redirectAfterPost(
            HttpServletRequest request,
            HttpServletResponse response,
            User currentUser)
            throws IOException {

        if (isAdmin(currentUser)) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=reviewList"
            );
            return;
        }

        Integer orderID = parseOptionalInteger(
                request.getParameter("orderID")
        );

        if (orderID != null) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=orderDetail&id="
                    + orderID
            );
            return;
        }

        response.sendRedirect(
                request.getContextPath()
                + "/MainController?action=orderHistory"
        );
    }

    private User getCurrentUser(
            HttpServletRequest request) {

        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }

        Object userObject = session.getAttribute("user");
        return userObject instanceof User
                ? (User) userObject
                : null;
    }

    private boolean isAdmin(User user) {
        return user != null
                && user.getRole() != null
                && ("Admin".equalsIgnoreCase(
                        user.getRole().getRoleName())
                || "Staff".equalsIgnoreCase(
                        user.getRole().getRoleName()));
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

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
