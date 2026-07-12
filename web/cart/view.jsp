<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<c:set var="pageTitle" value="Cart"/>

<%@include file="/common/header.jsp"%>

<script src="${pageContext.request.contextPath}/assets/js/cart.js"></script>

<h1>Your cart</h1>

<c:choose>
    <c:when test="${empty items}">
        <div class="alert alert-info">
            Cart is empty.
        </div>
    </c:when>

    <c:otherwise>
        <div class="table-responsive">
            <table class="table align-middle">
                <thead>
                    <tr>
                        <th>Product</th>
                        <th>Price</th>
                        <th>Quantity</th>
                        <th>Total</th>
                        <th></th>
                    </tr>
                </thead>

                <tbody>
                    <c:forEach var="i" items="${items}">
                        <tr>
                            <td>${i.product.productName}</td>

                            <td>
                                <fmt:formatNumber value="${i.unitPrice}"
                                                  pattern="#,##0"/>
                                VND
                            </td>

                            <td>
                                <input class="form-control"
                                       style="width: 90px"
                                       type="number"
                                       value="${i.quantity}"
                                       min="1"
                                       max="${i.product.stockQuantity}"
                                       onchange="updateCart(
                                           ${i.cartItemID},
                                           this.value,
                                           '${sessionScope.csrfToken}'
                                       )">
                            </td>

                            <td>
                                <fmt:formatNumber value="${i.lineTotal}"
                                                  pattern="#,##0"/>
                                VND
                            </td>

                            <td>
                                <button class="btn btn-sm btn-outline-danger"
                                        type="button"
                                        onclick="removeCart(
                                            ${i.cartItemID},
                                            '${sessionScope.csrfToken}'
                                        )">
                                    Remove
                                </button>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>

        <div class="d-flex justify-content-between align-items-center">
            <h3>
                Total:
                <fmt:formatNumber value="${total}"
                                  pattern="#,##0"/>
                VND
            </h3>

            <a class="btn btn-success"
               href="MainController?action=checkoutPage">
                Checkout
            </a>
        </div>

        <form method="post"
              action="MainController">

            <input type="hidden"
                   name="_csrf"
                   value="${sessionScope.csrfToken}">

            <input type="hidden"
                   name="action"
                   value="cartClear">

            <button class="btn btn-link text-danger"
                    type="submit">
                Clear cart
            </button>
        </form>
    </c:otherwise>
</c:choose>

<%@include file="/common/footer.jsp"%>