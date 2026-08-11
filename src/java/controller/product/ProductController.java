package controller.product;

import entity.Product;
import java.io.IOException;
import java.math.BigDecimal;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import service.ProductService;

@WebServlet(
        name = "ProductController",
        urlPatterns = {"/products"}
)
public class ProductController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String PRODUCT_LIST_PAGE
            = "/product/list.jsp";

    private static final String PRODUCT_DETAIL_PAGE
            = "/product/detail.jsp";

    private static final String PRODUCT_FORM_PAGE
            = "/admin/product-form.jsp";

    private static final int DEFAULT_PAGE = 1;
    private static final int PAGE_SIZE = 12;
    private static final int DEFAULT_WARRANTY_MONTHS = 12;

    private final ProductService productService
            = new ProductService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {
            if ("productDetail".equals(action)) {
                showProductDetail(request, response);
                return;
            }

            if ("productCreate".equals(action)
                    || "productUpdate".equals(action)) {

                showProductForm(request, response, action);
                return;
            }

            showProductList(request, response);

        } catch (NumberFormatException exception) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Product ID or filter value is invalid."
            );

        } catch (IllegalArgumentException exception) {
            request.setAttribute(
                    "error",
                    exception.getMessage()
            );

            showProductList(request, response);

        } catch (Exception exception) {
            throw new ServletException(
                    "Cannot load product data.",
                    exception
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
            if ("productDelete".equals(action)) {
                deleteProduct(request);
            } else {
                saveProduct(request, action);
            }

            redirectToProductList(request, response);

        } catch (NumberFormatException exception) {
            request.setAttribute(
                    "error",
                    "Product data contains an invalid number."
            );

            showProductFormAfterError(
                    request,
                    response,
                    action
            );

        } catch (IllegalArgumentException exception) {
            request.setAttribute(
                    "error",
                    exception.getMessage()
            );

            if ("productDelete".equals(action)) {
                showProductList(request, response);
            } else {
                showProductFormAfterError(
                        request,
                        response,
                        action
                );
            }

        } catch (Exception exception) {
            throw new ServletException(
                    "Cannot process product request.",
                    exception
            );
        }
    }

    private void showProductDetail(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        int productID = parseRequiredInteger(
                request.getParameter("id"),
                "Product ID"
        );

        Product product = requireProduct(productID);

        request.setAttribute(
                "product",
                product
        );

        request.setAttribute(
                "images",
                productService.images(productID)
        );

        forward(
                request,
                response,
                PRODUCT_DETAIL_PAGE
        );
    }

    private void showProductForm(
            HttpServletRequest request,
            HttpServletResponse response,
            String action)
            throws ServletException, IOException {

        if ("productUpdate".equals(action)) {
            int productID = parseRequiredInteger(
                    request.getParameter("id"),
                    "Product ID"
            );

            request.setAttribute(
                    "product",
                    requireProduct(productID)
            );
        }

        loadProductFormOptions(request);

        forward(
                request,
                response,
                PRODUCT_FORM_PAGE
        );
    }

    private void showProductFormAfterError(
            HttpServletRequest request,
            HttpServletResponse response,
            String action)
            throws ServletException, IOException {

        Product product = createProductFromSubmittedData(
                request,
                action
        );

        request.setAttribute(
                "product",
                product
        );

        loadProductFormOptions(request);

        forward(
                request,
                response,
                PRODUCT_FORM_PAGE
        );
    }

    private void showProductList(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        int page = Math.max(
                DEFAULT_PAGE,
                parseIntegerOrDefault(
                        request.getParameter("page"),
                        DEFAULT_PAGE
                )
        );

        String keyword = trimToNull(
                request.getParameter("keyword")
        );

        Integer categoryID = parseIntegerOrNull(
                request.getParameter("categoryID")
        );

        Integer brandID = parseIntegerOrNull(
                request.getParameter("brandID")
        );

        BigDecimal minPrice = parseDecimalOrNull(
                request.getParameter("minPrice")
        );

        BigDecimal maxPrice = parseDecimalOrNull(
                request.getParameter("maxPrice")
        );

        long totalProducts = productService.count(
                keyword,
                categoryID,
                brandID,
                minPrice,
                maxPrice
        );

        int totalPages = Math.max(
                1,
                (int) Math.ceil(
                        totalProducts / (double) PAGE_SIZE
                )
        );

        if (page > totalPages) {
            page = totalPages;
        }

        request.setAttribute(
                "products",
                productService.search(
                        keyword,
                        categoryID,
                        brandID,
                        minPrice,
                        maxPrice,
                        page,
                        PAGE_SIZE
                )
        );

        request.setAttribute(
                "categories",
                productService.categories()
        );

        request.setAttribute(
                "brands",
                productService.brands()
        );

        request.setAttribute("page", page);
        request.setAttribute("pages", totalPages);
        request.setAttribute("keyword", keyword);
        request.setAttribute("categoryID", categoryID);
        request.setAttribute("brandID", brandID);
        request.setAttribute("minPrice", minPrice);
        request.setAttribute("maxPrice", maxPrice);

        forward(
                request,
                response,
                PRODUCT_LIST_PAGE
        );
    }

    private void saveProduct(
            HttpServletRequest request,
            String action) {

        Product product = createProductFromSubmittedData(
                request,
                action
        );

        int categoryID = parseRequiredInteger(
                request.getParameter("categoryID"),
                "Category"
        );

        int brandID = parseRequiredInteger(
                request.getParameter("brandID"),
                "Brand"
        );

        productService.save(
                product,
                categoryID,
                brandID
        );
    }

    private Product createProductFromSubmittedData(
            HttpServletRequest request,
            String action) {

        Product product;

        if ("productUpdate".equals(action)) {
            int productID = parseRequiredInteger(
                    request.getParameter("id"),
                    "Product ID"
            );

            product = requireProduct(productID);
        } else {
            product = new Product();
        }

        product.setProductName(
                requiredText(
                        request.getParameter("productName"),
                        "Product name"
                )
        );

        product.setDescription(
                trimToEmpty(
                        request.getParameter("description")
                )
        );

        product.setPrice(
                parseRequiredDecimal(
                        request.getParameter("price"),
                        "Price"
                )
        );

        product.setDiscountPercent(
                parseDecimalOrDefault(
                        request.getParameter(
                                "discountPercent"
                        ),
                        BigDecimal.ZERO
                )
        );

        product.setStockQuantity(
                parseRequiredInteger(
                        request.getParameter(
                                "stockQuantity"
                        ),
                        "Stock quantity"
                )
        );

        product.setSku(
                requiredText(
                        request.getParameter("sku"),
                        "SKU"
                )
        );

        product.setWarrantyMonths(
                parseIntegerOrDefault(
                        request.getParameter(
                                "warrantyMonths"
                        ),
                        DEFAULT_WARRANTY_MONTHS
                )
        );

        product.setThumbnailUrl(
                trimToEmpty(
                        request.getParameter("thumbnailUrl")
                )
        );

        product.setIsFeatured(
                request.getParameter("isFeatured") != null
        );

        product.setIsActive(true);

        return product;
    }

    private void deleteProduct(
            HttpServletRequest request) {

        int productID = parseRequiredInteger(
                request.getParameter("id"),
                "Product ID"
        );

        productService.delete(productID);
    }

    private Product requireProduct(int productID) {
        Product product = productService.get(productID);

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product does not exist."
            );
        }

        return product;
    }

    private void loadProductFormOptions(
            HttpServletRequest request) {

        request.setAttribute(
                "categories",
                productService.categories()
        );

        request.setAttribute(
                "brands",
                productService.brands()
        );
    }

    private void redirectToProductList(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/MainController?action=productList"
        );
    }

    private void forward(
            HttpServletRequest request,
            HttpServletResponse response,
            String page)
            throws ServletException, IOException {

        request.getRequestDispatcher(page)
                .forward(request, response);
    }

    private static int parseRequiredInteger(
            String value,
            String fieldName) {

        if (isBlank(value)) {
            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        try {
            return Integer.parseInt(value.trim());

        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    fieldName + " must be a valid number.",
                    exception
            );
        }
    }

    private static int parseIntegerOrDefault(
            String value,
            int defaultValue) {

        if (isBlank(value)) {
            return defaultValue;
        }

        try {
            return Integer.parseInt(value.trim());

        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    private static Integer parseIntegerOrNull(
            String value) {

        if (isBlank(value)) {
            return null;
        }

        try {
            return Integer.valueOf(value.trim());

        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static BigDecimal parseRequiredDecimal(
            String value,
            String fieldName) {

        if (isBlank(value)) {
            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        try {
            return new BigDecimal(value.trim());

        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    fieldName + " must be a valid number.",
                    exception
            );
        }
    }

    private static BigDecimal parseDecimalOrDefault(
            String value,
            BigDecimal defaultValue) {

        if (isBlank(value)) {
            return defaultValue;
        }

        try {
            return new BigDecimal(value.trim());

        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    private static BigDecimal parseDecimalOrNull(
            String value) {

        if (isBlank(value)) {
            return null;
        }

        try {
            return new BigDecimal(value.trim());

        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static String requiredText(
            String value,
            String fieldName) {

        String result = trimToEmpty(value);

        if (result.isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        return result;
    }

    private static String trimToNull(String value) {
        if (isBlank(value)) {
            return null;
        }

        return value.trim();
    }

    private static String trimToEmpty(String value) {
        return value == null
                ? ""
                : value.trim();
    }

    private static boolean isBlank(String value) {
        return value == null
                || value.trim().isEmpty();
    }
}