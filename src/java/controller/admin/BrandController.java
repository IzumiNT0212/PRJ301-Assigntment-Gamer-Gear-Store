package controller.admin;

import entity.Brand;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import service.BrandService;

@WebServlet(
        name = "BrandController",
        urlPatterns = {"/admin/brands"}
)
public class BrandController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String BRAND_PAGE
            = "/admin/brands.jsp";

    private final BrandService brandService
            = new BrandService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            if ("brandEdit".equals(
                    request.getParameter("action")
            )) {
                loadBrandForEditing(request);
            }

            showPage(request, response);

        } catch (NumberFormatException exception) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Brand ID is invalid."
            );

        } catch (IllegalArgumentException exception) {
            request.setAttribute(
                    "error",
                    exception.getMessage()
            );

            showPage(request, response);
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
            if ("brandDelete".equals(
                    request.getParameter("action")
            )) {
                deleteBrand(request);
            } else {
                saveBrand(request);
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=brandList"
            );

        } catch (NumberFormatException exception) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Brand ID is invalid."
            );

        } catch (IllegalArgumentException exception) {
            request.setAttribute(
                    "error",
                    exception.getMessage()
            );

            restoreEditBrand(request);
            showPage(request, response);

        } catch (Exception exception) {
            throw new ServletException(
                    "Cannot process brand request.",
                    exception
            );
        }
    }

    private void loadBrandForEditing(
            HttpServletRequest request) {

        Integer brandID = parseInteger(
                request.getParameter("id")
        );

        if (brandID == null) {
            throw new IllegalArgumentException(
                    "Brand ID is required."
            );
        }

        Brand brand = brandService.get(brandID);

        if (brand == null
                || Boolean.FALSE.equals(
                        brand.getIsActive()
                )) {
            throw new IllegalArgumentException(
                    "Brand does not exist or has been deleted."
            );
        }

        request.setAttribute(
                "editBrand",
                brand
        );
    }

    private void saveBrand(
            HttpServletRequest request) {

        Integer brandID = parseInteger(
                request.getParameter("id")
        );

        Brand brand;

        if (brandID == null) {
            brand = new Brand();
        } else {
            brand = brandService.get(brandID);

            if (brand == null) {
                throw new IllegalArgumentException(
                        "Brand does not exist."
                );
            }
        }

        brand.setBrandName(
                request.getParameter("brandName")
        );
        brand.setDescription(
                request.getParameter("description")
        );
        brand.setLogoUrl(
                request.getParameter("logoUrl")
        );
        brand.setIsActive(true);

        brandService.save(brand);
    }

    private void deleteBrand(
            HttpServletRequest request) {

        Integer brandID = parseInteger(
                request.getParameter("id")
        );

        if (brandID == null) {
            throw new IllegalArgumentException(
                    "Brand ID is required."
            );
        }

        brandService.deactivate(brandID);
    }

    private void restoreEditBrand(
            HttpServletRequest request) {

        Integer brandID = parseInteger(
                request.getParameter("id")
        );

        if (brandID == null) {
            return;
        }

        Brand brand = brandService.get(brandID);

        if (brand == null) {
            return;
        }

        brand.setBrandName(
                request.getParameter("brandName")
        );
        brand.setDescription(
                request.getParameter("description")
        );
        brand.setLogoUrl(
                request.getParameter("logoUrl")
        );

        request.setAttribute(
                "editBrand",
                brand
        );
    }

    private void showPage(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute(
                "brands",
                brandService.all()
        );

        request.getRequestDispatcher(BRAND_PAGE)
                .forward(request, response);
    }

    private Integer parseInteger(String value) {
        if (value == null
                || value.trim().isEmpty()) {
            return null;
        }

        return Integer.valueOf(value.trim());
    }
}
