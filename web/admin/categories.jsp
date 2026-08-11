<%@page contentType="text/html; charset=UTF-8"
        pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core"
          prefix="c"%>

<c:set var="pageTitle" value="Categories"/>
<%@include file="/common/header.jsp"%>

<h1 class="mb-3">Categories CRUD</h1>

<c:if test="${not empty error}">
    <div class="alert alert-danger">
        <c:out value="${error}"/>
    </div>
</c:if>

<div id="categoryForm" class="card mb-4">
    <div class="card-header">
        <strong>
            ${empty editCategory
              ? 'Create category'
              : 'Update category'}
        </strong>
    </div>

    <div class="card-body">
        <form method="post"
              action="${pageContext.request.contextPath}/MainController"
              class="row g-3 align-items-end">

            <input type="hidden"
                   name="_csrf"
                   value="${sessionScope.csrfToken}">

            <input type="hidden"
                   name="action"
                   value="categorySave">

            <c:if test="${not empty editCategory}">
                <input type="hidden"
                       name="id"
                       value="${editCategory.categoryID}">
            </c:if>

            <div class="col-md-3">
                <label class="form-label">
                    Name
                </label>

                <input class="form-control"
                       name="categoryName"
                       value="<c:out value='${editCategory.categoryName}'/>"
                       maxlength="100"
                       required>
            </div>

            <div class="col-md-4">
                <label class="form-label">
                    Description
                </label>

                <input class="form-control"
                       name="description"
                       value="<c:out value='${editCategory.description}'/>">
            </div>

            <div class="col-md-3">
                <label class="form-label">
                    Image URL
                </label>

                <input class="form-control"
                       name="imageUrl"
                       value="<c:out value='${editCategory.imageUrl}'/>">
            </div>

            <div class="col-md-2 d-flex gap-2">
                <button class="btn btn-primary"
                        type="submit">
                    ${empty editCategory
                      ? 'Create'
                      : 'Update'}
                </button>

                <c:if test="${not empty editCategory}">
                    <a class="btn btn-outline-secondary"
                       href="${pageContext.request.contextPath}/MainController?action=categoryList">
                        Cancel
                    </a>
                </c:if>
            </div>
        </form>
    </div>
</div>

<div class="table-responsive">
    <table class="table align-middle">
        <thead>
            <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Description</th>
                <th class="text-end">Actions</th>
            </tr>
        </thead>

        <tbody>
            <c:forEach var="category"
                       items="${categories}">

                <tr>
                    <td>
                        <c:out value="${category.categoryID}"/>
                    </td>

                    <td>
                        <strong>
                            <c:out value="${category.categoryName}"/>
                        </strong>
                    </td>

                    <td>
                        <c:out value="${category.description}"/>
                    </td>

                    <td class="text-end">
                        <div class="d-inline-flex gap-2">
                            <a class="btn btn-sm btn-outline-success"
                               href="${pageContext.request.contextPath}/MainController?action=categoryEdit&id=${category.categoryID}#categoryForm">
                                Edit
                            </a>

                            <form method="post"
                                  action="${pageContext.request.contextPath}/MainController"
                                  onsubmit="return confirm('Soft delete this category?');">

                                <input type="hidden"
                                       name="_csrf"
                                       value="${sessionScope.csrfToken}">

                                <input type="hidden"
                                       name="action"
                                       value="categoryDelete">

                                <input type="hidden"
                                       name="id"
                                       value="${category.categoryID}">

                                <button class="btn btn-sm btn-outline-danger"
                                        type="submit">
                                    Delete
                                </button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>

            <c:if test="${empty categories}">
                <tr>
                    <td colspan="4"
                        class="text-center text-muted py-4">
                        No categories found.
                    </td>
                </tr>
            </c:if>
        </tbody>
    </table>
</div>

<%@include file="/common/footer.jsp"%>
