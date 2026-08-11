package controller.order;

import entity.Product;
import entity.User;
import entity.Wishlist;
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
import service.ProductService;
import service.WishlistService;

@WebServlet(
        name = "WishlistController",
        urlPatterns = {"/wishlist"}
)
public class WishlistController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String WISHLIST_PAGE
            = "/account/wishlist.jsp";

    private final WishlistService wishlistService
            = new WishlistService();
    private final ProductService productService
            = new ProductService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            redirectToLogin(request, response);
            return;
        }

        request.setAttribute(
                "wishlist",
                getWishlistByUser(currentUser)
        );

        request.getRequestDispatcher(WISHLIST_PAGE)
                .forward(request, response);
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
            redirectToLogin(request, response);
            return;
        }

        String action = request.getParameter("action");

        try {
            if ("wishlistDelete".equals(action)) {
                deleteWishlistItem(request, currentUser);
            } else {
                addWishlistItem(request, currentUser);
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=wishlist"
            );

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Wishlist or Product ID is invalid."
            );
        } catch (SecurityException e) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    e.getMessage()
            );
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute(
                    "flashError",
                    e.getMessage()
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=wishlist"
            );
        } catch (Exception e) {
            throw new ServletException(
                    "Cannot process wishlist request.",
                    e
            );
        }
    }

    private void addWishlistItem(
            HttpServletRequest request,
            User currentUser) {

        Integer productID = parseRequiredInteger(
                request.getParameter("productID"),
                "Product ID"
        );

        Product product = productService.get(productID);
        if (product == null
                || !Boolean.TRUE.equals(product.getIsActive())) {
            throw new IllegalArgumentException(
                    "Product does not exist or is inactive."
            );
        }

        for (Wishlist item : getWishlistByUser(currentUser)) {
            if (item.getProduct() != null
                    && Objects.equals(
                            item.getProduct().getProductID(),
                            productID
                    )) {
                throw new IllegalArgumentException(
                        "This product is already in your wishlist."
                );
            }
        }

        Wishlist wishlist = new Wishlist();
        wishlist.setUser(currentUser);
        wishlist.setProduct(product);
        wishlist.setCreatedAt(LocalDateTime.now());

        wishlistService.save(wishlist);
    }

    private void deleteWishlistItem(
            HttpServletRequest request,
            User currentUser) {

        Integer wishlistID = parseRequiredInteger(
                request.getParameter("id"),
                "Wishlist ID"
        );

        Wishlist wishlist
                = wishlistService.get(wishlistID);

        if (wishlist == null) {
            throw new IllegalArgumentException(
                    "Wishlist item does not exist."
            );
        }

        if (wishlist.getUser() == null
                || !Objects.equals(
                        wishlist.getUser().getUserID(),
                        currentUser.getUserID()
                )) {
            throw new SecurityException(
                    "You are not allowed to delete this wishlist item."
            );
        }

        wishlistService.delete(wishlistID);
    }

    private List<Wishlist> getWishlistByUser(
            User currentUser) {

        List<Wishlist> result = new ArrayList<>();
        List<Wishlist> allItems = wishlistService.all();

        if (allItems == null) {
            return result;
        }

        for (Wishlist item : allItems) {
            if (item != null
                    && item.getUser() != null
                    && Objects.equals(
                            item.getUser().getUserID(),
                            currentUser.getUserID()
                    )) {
                result.add(item);
            }
        }

        return result;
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

    private Integer parseRequiredInteger(
            String value,
            String fieldName) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        return Integer.valueOf(value.trim());
    }

    private void redirectToLogin(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/MainController?action=loginPage"
        );
    }
}
