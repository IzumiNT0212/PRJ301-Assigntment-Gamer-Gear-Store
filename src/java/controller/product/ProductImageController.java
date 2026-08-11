package controller.product;

import entity.Product;
import entity.ProductImage;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import service.ProductService;
import utils.FileUploadUtil;

@WebServlet(
        name = "ProductImageController",
        urlPatterns = {"/product-images"}
)
@MultipartConfig
public class ProductImageController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String IMAGE_PAGE = "/admin/product-images.jsp";

    private final ProductService productService = new ProductService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            int productID = parseRequiredInteger(
                    request.getParameter("productID"),
                    "Product ID"
            );

            Product product = productService.get(productID);
            if (product == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Product does not exist."
                );
                return;
            }

            if ("imageEdit".equals(request.getParameter("action"))) {
                int imageID = parseRequiredInteger(
                        request.getParameter("id"),
                        "Image ID"
                );

                ProductImage editImage = productService.getImage(imageID);
                if (editImage == null
                        || editImage.getProduct() == null
                        || !editImage.getProduct().getProductID()
                                .equals(productID)) {

                    response.sendError(
                            HttpServletResponse.SC_NOT_FOUND,
                            "Product image does not exist."
                    );
                    return;
                }

                request.setAttribute("editImage", editImage);
            }

            loadPageData(request, productID, product);
            request.getRequestDispatcher(IMAGE_PAGE)
                    .forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Product ID or Image ID is invalid."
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

        int productID = 0;

        try {
            productID = parseRequiredInteger(
                    request.getParameter("productID"),
                    "Product ID"
            );

            String action = request.getParameter("action");

            if ("imageDelete".equals(action)) {
                int imageID = parseRequiredInteger(
                        request.getParameter("id"),
                        "Image ID"
                );

                ProductImage image = productService.getImage(imageID);
                validateImageOwnership(image, productID);
                productService.deleteImage(imageID);
            } else {
                saveImage(request, productID);
            }

            redirectToImageList(request, response, productID);

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Product ID, Image ID or sort order is invalid."
            );
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());

            Product product = productService.get(productID);
            if (product == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Product does not exist."
                );
                return;
            }

            loadPageData(request, productID, product);
            request.getRequestDispatcher(IMAGE_PAGE)
                    .forward(request, response);
        }
    }

    private void saveImage(
            HttpServletRequest request,
            int productID)
            throws IOException, ServletException {

        Integer imageID = parseOptionalInteger(
                request.getParameter("id")
        );

        ProductImage image;
        if (imageID == null) {
            image = new ProductImage();
        } else {
            image = productService.getImage(imageID);
            validateImageOwnership(image, productID);
        }

        String imageUrl = trim(request.getParameter("imageUrl"));
        Part filePart = request.getPart("file");

        if (filePart != null && filePart.getSize() > 0) {
            imageUrl = FileUploadUtil.save(
                    filePart,
                    getServletContext().getRealPath("/"),
                    "uploads/products"
            );
        }

        if (imageUrl.isEmpty() && image.getImageID() == null) {
            throw new IllegalArgumentException(
                    "Please enter an image URL or choose an image file."
            );
        }

        if (!imageUrl.isEmpty()) {
            image.setImageUrl(imageUrl);
        }

        image.setAltText(trim(request.getParameter("altText")));
        image.setIsMain(request.getParameter("isMain") != null);

        Integer sortOrder = parseOptionalInteger(
                request.getParameter("sortOrder")
        );
        image.setSortOrder(sortOrder == null ? 1 : sortOrder);

        productService.saveImage(image, productID);
    }

    private void validateImageOwnership(
            ProductImage image,
            int productID) {

        if (image == null
                || image.getProduct() == null
                || !image.getProduct().getProductID().equals(productID)) {

            throw new IllegalArgumentException(
                    "Product image does not exist."
            );
        }
    }

    private void loadPageData(
            HttpServletRequest request,
            int productID,
            Product product) {

        request.setAttribute("product", product);
        request.setAttribute(
                "images",
                productService.images(productID)
        );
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

    private void redirectToImageList(
            HttpServletRequest request,
            HttpServletResponse response,
            int productID)
            throws IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/MainController?action=imageList&productID="
                + productID
        );
    }
}
