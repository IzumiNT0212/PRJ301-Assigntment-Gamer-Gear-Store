<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>

<c:set var="pageTitle" value="Products"/>

<%@include file="/common/header.jsp"%>

<section class="hero p-5 mb-4">
    <h1>Gaming gear for every setup</h1>
    <p class="lead">Search, filter and add products to your cart.</p>
</section>

<form class="row g-2 mb-4" action="MainController" method="get">
    <input type="hidden" name="action" value="productList">

    <div class="col-md-4">
        <input class="form-control"
               name="keyword"
               value="${keyword}"
               placeholder="Keyword">
    </div>

    <div class="col-md-2">
        <select class="form-select" name="categoryID">
            <option value="">All categories</option>

            <c:forEach var="x" items="${categories}">
                <option value="${x.categoryID}"
                        ${x.categoryID eq categoryID ? 'selected' : ''}>
                    ${x.categoryName}
                </option>
            </c:forEach>
        </select>
    </div>

    <div class="col-md-2">
        <select class="form-select" name="brandID">
            <option value="">All brands</option>

            <c:forEach var="x" items="${brands}">
                <option value="${x.brandID}"
                        ${x.brandID eq brandID ? 'selected' : ''}>
                    ${x.brandName}
                </option>
            </c:forEach>
        </select>
    </div>

    <div class="col-md-1">
        <input class="form-control"
               name="minPrice"
               value="${minPrice}"
               placeholder="Min"
               type="number"
               min="0">
    </div>

    <div class="col-md-1">
        <input class="form-control"
               name="maxPrice"
               value="${maxPrice}"
               placeholder="Max"
               type="number"
               min="0">
    </div>

    <div class="col-md-2">
        <button class="btn btn-primary w-100" type="submit">
            Filter
        </button>
    </div>
</form>

<c:if test="${sessionScope.user.role.roleName eq 'Admin'
              or sessionScope.user.role.roleName eq 'Staff'}">
    <a class="btn btn-success mb-3"
       href="MainController?action=productCreate">
        Add product
    </a>
</c:if>

<div class="row g-4">
    <c:forEach var="p" items="${products}">
        <div class="col-md-4 col-lg-3">
            <div class="card product-card h-100 shadow-sm">

                <c:choose>
                    <c:when test="${empty p.thumbnailUrl}">
                        <img class="card-img-top"
                             src="https://placehold.co/600x400?text=GamerGear"
                             alt="${p.productName}">
                    </c:when>

                    <c:when test="${fn:startsWith(p.thumbnailUrl, 'http://')
                                    or fn:startsWith(p.thumbnailUrl, 'https://')}">
                        <img class="card-img-top"
                             src="${p.thumbnailUrl}"
                             alt="${p.productName}"
                             onerror="this.onerror=null;this.src='https://placehold.co/600x400?text=No+Image';">
                    </c:when>

                    <c:otherwise>
                        <img class="card-img-top"
                             src="${pageContext.request.contextPath}/${p.thumbnailUrl}"
                             alt="${p.productName}"
                             onerror="this.onerror=null;this.src='https://placehold.co/600x400?text=No+Image';">
                    </c:otherwise>
                </c:choose>

                <div class="card-body d-flex flex-column">
                    <h5>${p.productName}</h5>

                    <div class="small text-muted">
                        ${p.brand.brandName} - ${p.category.categoryName}
                    </div>

                    <div class="price my-2">
                        <fmt:formatNumber value="${p.finalPrice}"
                                          pattern="#,##0"/>
                        VND
                    </div>

                    <a class="btn btn-outline-primary mt-auto"
                       href="MainController?action=productDetail&id=${p.productID}">
                        Details
                    </a>

                    <c:choose>
                        <c:when test="${sessionScope.user.role.roleName eq 'Admin'
                                      or sessionScope.user.role.roleName eq 'Staff'}">

                            <div class="d-grid gap-2 mt-2">
                                <a class="btn btn-outline-warning"
                                   href="MainController?action=productUpdate&id=${p.productID}">
                                    Edit
                                </a>

                                <a class="btn btn-outline-info"
                                   href="MainController?action=imageList&productID=${p.productID}">
                                    Images
                                </a>

                                <form method="post"
                                      action="MainController"
                                      onsubmit="return confirm('Soft delete this product?');">

                                    <input type="hidden"
                                           name="_csrf"
                                           value="${sessionScope.csrfToken}">

                                    <input type="hidden"
                                           name="action"
                                           value="productDelete">

                                    <input type="hidden"
                                           name="id"
                                           value="${p.productID}">

                                    <button class="btn btn-outline-danger w-100"
                                            type="submit">
                                        Delete
                                    </button>
                                </form>
                            </div>
                        </c:when>

                        <c:when test="${not empty sessionScope.user}">
                            <form method="post"
                                  action="MainController"
                                  class="mt-2">

                                <input type="hidden"
                                       name="_csrf"
                                       value="${sessionScope.csrfToken}">

                                <input type="hidden"
                                       name="action"
                                       value="cartAdd">

                                <input type="hidden"
                                       name="productID"
                                       value="${p.productID}">

                                <input type="hidden"
                                       name="quantity"
                                       value="1">

                                <button class="btn btn-primary w-100"
                                        type="submit">
                                    Add to cart
                                </button>
                            </form>
                        </c:when>
                    </c:choose>
                </div>
            </div>
        </div>
    </c:forEach>
</div>

<c:if test="${pages gt 1}">
    <nav class="mt-4">
        <ul class="pagination">
            <c:forEach begin="1" end="${pages}" var="i">
                <li class="page-item ${i eq page ? 'active' : ''}">
                    <a class="page-link"
                       href="MainController?action=productList&page=${i}&keyword=${keyword}&categoryID=${categoryID}&brandID=${brandID}&minPrice=${minPrice}&maxPrice=${maxPrice}">
                        ${i}
                    </a>
                </li>
            </c:forEach>
        </ul>
    </nav>
</c:if>

<%@include file="/common/footer.jsp"%>