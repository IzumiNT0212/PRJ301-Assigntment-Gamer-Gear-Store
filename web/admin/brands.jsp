<%@page contentType="text/html; charset=UTF-8"
        pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core"
          prefix="c"%>

<c:set var="pageTitle" value="Brands"/>
<%@include file="/common/header.jsp"%>

<h1 class="mb-3">Brands CRUD</h1>

<c:if test="${not empty error}">
    <div class="alert alert-danger">
        <c:out value="${error}"/>
    </div>
</c:if>

<div id="brandForm" class="card mb-4">
    <div class="card-header">
        <strong>
            ${empty editBrand
              ? 'Create brand'
              : 'Update brand'}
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
                   value="brandSave">

            <c:if test="${not empty editBrand}">
                <input type="hidden"
                       name="id"
                       value="${editBrand.brandID}">
            </c:if>

            <div class="col-md-3">
                <label class="form-label">
                    Name
                </label>

                <input class="form-control"
                       name="brandName"
                       value="<c:out value='${editBrand.brandName}'/>"
                       maxlength="100"
                       required>
            </div>

            <div class="col-md-4">
                <label class="form-label">
                    Description
                </label>

                <input class="form-control"
                       name="description"
                       value="<c:out value='${editBrand.description}'/>">
            </div>

            <div class="col-md-3">
                <label class="form-label">
                    Image URL
                </label>

                <input class="form-control"
                       name="logoUrl"
                       value="<c:out value='${editBrand.logoUrl}'/>">
            </div>

            <div class="col-md-2 d-flex gap-2">
                <button class="btn btn-primary"
                        type="submit">
                    ${empty editBrand
                      ? 'Create'
                      : 'Update'}
                </button>

                <c:if test="${not empty editBrand}">
                    <a class="btn btn-outline-secondary"
                       href="${pageContext.request.contextPath}/MainController?action=brandList">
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
            <c:forEach var="brand"
                       items="${brands}">

                <tr>
                    <td>
                        <c:out value="${brand.brandID}"/>
                    </td>

                    <td>
                        <strong>
                            <c:out value="${brand.brandName}"/>
                        </strong>
                    </td>

                    <td>
                        <c:out value="${brand.description}"/>
                    </td>

                    <td class="text-end">
                        <div class="d-inline-flex gap-2">
                            <a class="btn btn-sm btn-outline-success"
                               href="${pageContext.request.contextPath}/MainController?action=brandEdit&id=${brand.brandID}#brandForm">
                                Edit
                            </a>

                            <form method="post"
                                  action="${pageContext.request.contextPath}/MainController"
                                  onsubmit="return confirm('Soft delete this brand?');">

                                <input type="hidden"
                                       name="_csrf"
                                       value="${sessionScope.csrfToken}">

                                <input type="hidden"
                                       name="action"
                                       value="brandDelete">

                                <input type="hidden"
                                       name="id"
                                       value="${brand.brandID}">

                                <button class="btn btn-sm btn-outline-danger"
                                        type="submit">
                                    Delete
                                </button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>

            <c:if test="${empty brands}">
                <tr>
                    <td colspan="4"
                        class="text-center text-muted py-4">
                        No brands found.
                    </td>
                </tr>
            </c:if>
        </tbody>
    </table>
</div>

<%@include file="/common/footer.jsp"%>
