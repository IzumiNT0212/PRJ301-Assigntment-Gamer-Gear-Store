<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>

<c:set var="pageTitle" value="Product detail"/>

<%@include file="/common/header.jsp"%>

<div class="row">
    <div class="col-md-6">

        <c:choose>
            <c:when test="${empty product.thumbnailUrl}">
                <img class="img-fluid rounded shadow"
                     src="https://placehold.co/800x600?text=GamerGear"
                     alt="${product.productName}">
            </c:when>

            <c:when test="${fn:startsWith(product.thumbnailUrl, 'http://')
                            or fn:startsWith(product.thumbnailUrl, 'https://')}">
                <img class="img-fluid rounded shadow"
                     src="${product.thumbnailUrl}"
                     alt="${product.productName}"
                     onerror="this.onerror=null;this.src='https://placehold.co/800x600?text=No+Image';">
            </c:when>

            <c:otherwise>
                <img class="img-fluid rounded shadow"
                     src="${pageContext.request.contextPath}/${product.thumbnailUrl}"
                     alt="${product.productName}"
                     onerror="this.onerror=null;this.src='https://placehold.co/800x600?text=No+Image';">
            </c:otherwise>
        </c:choose>

        <div class="d-flex flex-wrap gap-2 mt-3">
            <c:forEach var="i" items="${images}">
                <c:choose>
                    <c:when test="${fn:startsWith(i.imageUrl, 'http://')
                                    or fn:startsWith(i.imageUrl, 'https://')}">
                        <img src="${i.imageUrl}"
                             width="100"
                             height="80"
                             alt="${i.altText}"
                             class="rounded object-fit-cover"
                             onerror="this.style.display='none';">
                    </c:when>

                    <c:otherwise>
                        <img src="${pageContext.request.contextPath}/${i.imageUrl}"
                             width="100"
                             height="80"
                             alt="${i.altText}"
                             class="rounded object-fit-cover"
                             onerror="this.style.display='none';">
                    </c:otherwise>
                </c:choose>
            </c:forEach>
        </div>
    </div>

    <div class="col-md-6">
        <h1>${product.productName}</h1>

        <p class="text-muted">
            ${product.sku} - ${product.brand.brandName}
        </p>

        <p>${product.description}</p>

        <h3 class="price">
            <fmt:formatNumber value="${product.finalPrice}"
                              pattern="#,##0"/>
            VND
        </h3>

        <p>
            Stock: ${product.stockQuantity}
            -
            Warranty: ${product.warrantyMonths} months
        </p>

        <c:if test="${not empty sessionScope.user}">
            <form method="post"
                  action="MainController"
                  class="row g-2">

                <input type="hidden"
                       name="_csrf"
                       value="${sessionScope.csrfToken}">

                <input type="hidden"
                       name="action"
                       value="cartAdd">

                <input type="hidden"
                       name="productID"
                       value="${product.productID}">

                <div class="col-3">
                    <input class="form-control"
                           type="number"
                           name="quantity"
                           value="1"
                           min="1"
                           max="${product.stockQuantity}">
                </div>

                <div class="col-9">
                    <button class="btn btn-primary"
                            type="submit">
                        Add to cart
                    </button>
                </div>
            </form>

            <form method="post"
                  action="MainController"
                  class="mt-2">

                <input type="hidden"
                       name="_csrf"
                       value="${sessionScope.csrfToken}">

                <input type="hidden"
                       name="action"
                       value="wishlistAdd">

                <input type="hidden"
                       name="productID"
                       value="${product.productID}">

                <button class="btn btn-outline-danger"
                        type="submit">
                    Add wishlist
                </button>
            </form>
        </c:if>

        <c:if test="${sessionScope.user.role.roleName eq 'Admin'
                      or sessionScope.user.role.roleName eq 'Staff'}">
            <hr>

            <a class="btn btn-warning"
               href="MainController?action=productUpdate&id=${product.productID}">
                Edit
            </a>

            <a class="btn btn-secondary"
               href="MainController?action=imageList&productID=${product.productID}">
                Images
            </a>
        </c:if>
    </div>
</div>

<%@include file="/common/footer.jsp"%>