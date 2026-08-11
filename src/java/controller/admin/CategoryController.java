package controller.admin;

import entity.Category;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import service.CategoryService;

@WebServlet(
        name = "CategoryController",
        urlPatterns = {"/admin/categories"}
)
public class CategoryController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String CATEGORY_PAGE
            = "/admin/categories.jsp";

    private final CategoryService categoryService
            = new CategoryService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            if ("categoryEdit".equals(
                    request.getParameter("action")
            )) {
                loadCategoryForEditing(request);
            }

            showPage(request, response);

        } catch (NumberFormatException exception) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Category ID is invalid."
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
            if ("categoryDelete".equals(
                    request.getParameter("action")
            )) {
                deleteCategory(request);
            } else {
                saveCategory(request);
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/MainController?action=categoryList"
            );

        } catch (NumberFormatException exception) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Category ID is invalid."
            );

        } catch (IllegalArgumentException exception) {
            request.setAttribute(
                    "error",
                    exception.getMessage()
            );

            restoreEditCategory(request);
            showPage(request, response);

        } catch (Exception exception) {
            throw new ServletException(
                    "Cannot process category request.",
                    exception
            );
        }
    }

    private void loadCategoryForEditing(
            HttpServletRequest request) {

        Integer categoryID = parseInteger(
                request.getParameter("id")
        );

        if (categoryID == null) {
            throw new IllegalArgumentException(
                    "Category ID is required."
            );
        }

        Category category
                = categoryService.get(categoryID);

        if (category == null
                || Boolean.FALSE.equals(
                        category.getIsActive()
                )) {
            throw new IllegalArgumentException(
                    "Category does not exist or has been deleted."
            );
        }

        request.setAttribute(
                "editCategory",
                category
        );
    }

    private void saveCategory(
            HttpServletRequest request) {

        Integer categoryID = parseInteger(
                request.getParameter("id")
        );

        Category category;

        if (categoryID == null) {
            category = new Category();
        } else {
            category = categoryService.get(categoryID);

            if (category == null) {
                throw new IllegalArgumentException(
                        "Category does not exist."
                );
            }
        }

        category.setCategoryName(
                request.getParameter("categoryName")
        );
        category.setDescription(
                request.getParameter("description")
        );
        category.setImageUrl(
                request.getParameter("imageUrl")
        );
        category.setIsActive(true);

        categoryService.save(category);
    }

    private void deleteCategory(
            HttpServletRequest request) {

        Integer categoryID = parseInteger(
                request.getParameter("id")
        );

        if (categoryID == null) {
            throw new IllegalArgumentException(
                    "Category ID is required."
            );
        }

        categoryService.deactivate(categoryID);
    }

    private void restoreEditCategory(
            HttpServletRequest request) {

        Integer categoryID = parseInteger(
                request.getParameter("id")
        );

        if (categoryID == null) {
            return;
        }

        Category category
                = categoryService.get(categoryID);

        if (category == null) {
            return;
        }

        category.setCategoryName(
                request.getParameter("categoryName")
        );
        category.setDescription(
                request.getParameter("description")
        );
        category.setImageUrl(
                request.getParameter("imageUrl")
        );

        request.setAttribute(
                "editCategory",
                category
        );
    }

    private void showPage(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute(
                "categories",
                categoryService.all()
        );

        request.getRequestDispatcher(CATEGORY_PAGE)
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
