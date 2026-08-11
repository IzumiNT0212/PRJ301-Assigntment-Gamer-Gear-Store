<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>

<c:set var="pageTitle" value="Product images"/>
<%@include file="/common/header.jsp"%>

<div class="d-flex justify-content-between align-items-center mb-3">
    <div>
        <h1 class="mb-1">Product Image CRUD</h1>
        <p class="text-muted mb-0">
            Product: <c:out value="${product.productName}"/>
        </p>
    </div>

    <a class="btn btn-outline-secondary"
       href="${pageContext.request.contextPath}/MainController?action=productList">
        Back to products
    </a>
</div>

<c:if test="${not empty error}">
    <div class="alert alert-danger">
        <c:out value="${error}"/>
    </div>
</c:if>

<div class="card mb-4">
    <div class="card-header">
        ${empty editImage ? 'Add product image' : 'Update product image'}
    </div>

    <div class="card-body">
        <form method="post"
              action="${pageContext.request.contextPath}/MainController"
              enctype="multipart/form-data"
              class="row g-3">

            <input type="hidden"
                   name="_csrf"
                   value="${sessionScope.csrfToken}">

            <input type="hidden" name="action" value="imageSave">
            <input type="hidden" name="productID" value="${product.productID}">

            <c:if test="${not empty editImage}">
                <input type="hidden" name="id" value="${editImage.imageID}">
            </c:if>

            <div class="col-md-5">
                <label class="form-label">Image URL</label>
                <input class="form-control"
                       name="imageUrl"
                       value="${editImage.imageUrl}"
                       placeholder="Paste image URL or choose a file">
            </div>

            <div class="col-md-3">
                <label class="form-label">Upload file</label>
                <input class="form-control"
                       type="file"
                       name="file"
                       accept="image/png,image/jpeg,image/webp">
            </div>

            <div class="col-md-2">
                <label class="form-label">Sort order</label>
                <input class="form-control"
                       type="number"
                       min="1"
                       name="sortOrder"
                       value="${empty editImage.sortOrder ? 1 : editImage.sortOrder}">
            </div>

            <div class="col-md-2 d-flex align-items-end">
                <div class="form-check mb-2">
                    <input class="form-check-input"
                           type="checkbox"
                           id="isMain"
                           name="isMain"
                           ${editImage.isMain ? 'checked' : ''}>
                    <label class="form-check-label" for="isMain">
                        Main image
                    </label>
                </div>
            </div>

            <div class="col-md-9">
                <label class="form-label">Alternative text</label>
                <input class="form-control"
                       name="altText"
                       value="${editImage.altText}"
                       placeholder="Describe the image">
            </div>

            <div class="col-md-3 d-flex align-items-end gap-2">
                <button class="btn btn-primary" type="submit">
                    ${empty editImage ? 'Add image' : 'Update image'}
                </button>

                <c:if test="${not empty editImage}">
                    <a class="btn btn-outline-secondary"
                       href="${pageContext.request.contextPath}/MainController?action=imageList&productID=${product.productID}">
                        Cancel
                    </a>
                </c:if>
            </div>
        </form>
    </div>
</div>

<div class="row g-3">
    <c:forEach var="image" items="${images}">
        <div class="col-sm-6 col-lg-3">
            <div class="card h-100">
                <c:choose>
                    <c:when test="${fn:startsWith(image.imageUrl, 'http://')
                                    or fn:startsWith(image.imageUrl, 'https://')}">
                        <img src="${image.imageUrl}"
                             class="card-img-top"
                             alt="${image.altText}"
                             onerror="this.onerror=null;this.src='https://placehold.co/600x400?text=No+Image';">
                    </c:when>

                    <c:otherwise>
                        <img src="${pageContext.request.contextPath}/${image.imageUrl}"
                             class="card-img-top"
                             alt="${image.altText}"
                             onerror="this.onerror=null;this.src='https://placehold.co/600x400?text=No+Image';">
                    </c:otherwise>
                </c:choose>

                <div class="card-body d-flex flex-column">
                    <div class="mb-2">
                        <span class="badge ${image.isMain ? 'bg-success' : 'bg-secondary'}">
                            ${image.isMain ? 'Main image' : 'Additional image'}
                        </span>
                        <span class="badge bg-secondary">
                            Order ${image.sortOrder}
                        </span>
                    </div>

                    <p class="small text-muted flex-grow-1">
                        <c:out value="${image.altText}" default="No alternative text"/>
                    </p>

                    <div class="d-flex gap-2">
                        <a class="btn btn-sm btn-outline-primary"
                           href="${pageContext.request.contextPath}/MainController?action=imageEdit&productID=${product.productID}&id=${image.imageID}">
                            Edit
                        </a>

                        <form method="post"
                              action="${pageContext.request.contextPath}/MainController">

                            <input type="hidden"
                                   name="_csrf"
                                   value="${sessionScope.csrfToken}">

                            <input type="hidden" name="action" value="imageDelete">
                            <input type="hidden" name="productID" value="${product.productID}">
                            <input type="hidden" name="id" value="${image.imageID}">

                            <button class="btn btn-sm btn-outline-danger"
                                    type="submit"
                                    onclick="return confirm('Delete this image?')">
                                Delete
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </c:forEach>
</div>

<c:if test="${empty images}">
    <div class="alert alert-info">
        This product has no images.
    </div>
</c:if>

<%@include file="/common/footer.jsp"%>
