<%@page contentType="text/html; charset=UTF-8"
        pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core"
          prefix="c"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt"
          prefix="fmt"%>

<c:set var="pageTitle" value="Order detail"/>
<%@include file="/common/header.jsp"%>

<h1 class="mb-3">
    Order
    <c:out value="${order.orderNumber}"/>
</h1>

<div class="mb-3">
    <span>
        Status:
        <strong>
            <c:out value="${order.orderStatus}"/>
        </strong>
    </span>

    <span class="mx-2">•</span>

    <span>
        Payment:
        <strong>
            <c:out value="${payment.paymentStatus}"/>
        </strong>
    </span>
</div>

<p class="mb-4">
    Total:
    <strong>
        <fmt:formatNumber value="${order.totalAmount}"
                          pattern="#,##0"/>
        VND
    </strong>
</p>

<div class="table-responsive mb-4">
    <table class="table align-middle">
        <thead>
            <tr>
                <th>Product</th>
                <th>Quantity</th>
                <th>Unit price</th>
                <th>Line total</th>
            </tr>
        </thead>

        <tbody>
            <c:forEach var="detail"
                       items="${orderDetails}">
                <tr>
                    <td>
                        <c:out value="${detail.productName}"/>
                    </td>

                    <td>
                        <c:out value="${detail.quantity}"/>
                    </td>

                    <td>
                        <fmt:formatNumber value="${detail.unitPrice}"
                                          pattern="#,##0"/>
                        VND
                    </td>

                    <td>
                        <fmt:formatNumber value="${detail.lineTotal}"
                                          pattern="#,##0"/>
                        VND
                    </td>
                </tr>
            </c:forEach>

            <c:if test="${empty orderDetails}">
                <tr>
                    <td colspan="4"
                        class="text-center text-muted py-4">
                        No order details were found for this order.
                    </td>
                </tr>
            </c:if>
        </tbody>
    </table>
</div>

<c:if test="${order.orderStatus eq 'PENDING'
              and (empty payment
                   or payment.paymentMethod eq 'COD')}">

    <form method="post"
          action="${pageContext.request.contextPath}/MainController"
          class="mb-4"
          onsubmit="return confirm('Cancel this order?');">

        <input type="hidden"
               name="_csrf"
               value="${sessionScope.csrfToken}">

        <input type="hidden"
               name="action"
               value="orderCancel">

        <input type="hidden"
               name="id"
               value="${order.orderID}">

        <button class="btn btn-outline-danger"
                type="submit">
            Cancel order
        </button>
    </form>
</c:if>

<c:if test="${not empty orderReviews}">
    <hr class="my-4">

    <h4 class="mb-3">
        Your reviews
    </h4>

    <div class="table-responsive mb-4">
        <table class="table align-middle">
            <thead>
                <tr>
                    <th>Product</th>
                    <th>Rating</th>
                    <th>Comment</th>
                    <th>Status</th>
                </tr>
            </thead>

            <tbody>
                <c:forEach var="review"
                           items="${orderReviews}">
                    <tr>
                        <td>
                            <c:out value="${review.product.productName}"/>
                        </td>

                        <td>
                            <c:out value="${review.rating}"/>/5
                        </td>

                        <td>
                            <c:out value="${review.comment}"/>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${review.isApproved}">
                                    Approved
                                </c:when>

                                <c:otherwise>
                                    Pending approval
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</c:if>

<c:if test="${canReview
              and not empty orderDetails}">

    <hr class="my-4">

    <h4 class="mb-3">
        Write or update a review
    </h4>

    <form method="post"
          action="${pageContext.request.contextPath}/MainController"
          class="row g-3 align-items-end">

        <input type="hidden"
               name="_csrf"
               value="${sessionScope.csrfToken}">

        <input type="hidden"
               name="action"
               value="reviewSave">

        <input type="hidden"
               name="orderID"
               value="${order.orderID}">

        <div class="col-md-4">
            <label class="form-label"
                   for="reviewProductID">
                Product
            </label>

            <select class="form-select"
                    id="reviewProductID"
                    name="productID"
                    required>

                <option value="">
                    Select a purchased product
                </option>

                <c:forEach var="detail"
                           items="${orderDetails}">
                    <option value="${detail.product.productID}">
                        <c:out value="${detail.productName}"/>
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="col-md-2">
            <label class="form-label"
                   for="reviewRating">
                Rating
            </label>

            <select class="form-select"
                    id="reviewRating"
                    name="rating"
                    required>

                <option value="">Select</option>
                <option value="5">5 - Excellent</option>
                <option value="4">4 - Good</option>
                <option value="3">3 - Average</option>
                <option value="2">2 - Poor</option>
                <option value="1">1 - Very poor</option>
            </select>
        </div>

        <div class="col-md-4">
            <label class="form-label"
                   for="reviewComment">
                Comment
            </label>

            <input class="form-control"
                   id="reviewComment"
                   name="comment"
                   maxlength="1000"
                   placeholder="Write your review">
        </div>

        <div class="col-md-2">
            <button class="btn btn-primary w-100"
                    type="submit">
                Save review
            </button>
        </div>
    </form>
</c:if>

<%@include file="/common/footer.jsp"%>
