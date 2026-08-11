<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<c:set var="pageTitle" value="Reviews"/>
<%@include file="/common/header.jsp"%>

<h1 class="mb-3">Review CRUD</h1>

<div class="alert alert-info">
    Customers create reviews from completed purchases. Administrators can read,
    update approval/content and delete reviews on this page.
</div>

<c:if test="${not empty error}">
    <div class="alert alert-danger">
        <c:out value="${error}"/>
    </div>
</c:if>

<c:if test="${not empty editReview}">
    <div class="card mb-4">
        <div class="card-header">Update review #${editReview.reviewID}</div>
        <div class="card-body">
            <form method="post"
                  action="${pageContext.request.contextPath}/MainController"
                  class="row g-3">

                <input type="hidden"
                       name="_csrf"
                       value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="reviewSave">
                <input type="hidden" name="id" value="${editReview.reviewID}">

                <div class="col-md-2">
                    <label class="form-label required">Rating</label>
                    <input class="form-control"
                           type="number"
                           min="1"
                           max="5"
                           name="rating"
                           value="${editReview.rating}"
                           required>
                </div>

                <div class="col-md-7">
                    <label class="form-label">Comment</label>
                    <input class="form-control"
                           name="comment"
                           value="${editReview.comment}">
                </div>

                <div class="col-md-3 d-flex align-items-end">
                    <div class="form-check mb-2">
                        <input class="form-check-input"
                               type="checkbox"
                               id="isApproved"
                               name="isApproved"
                               ${editReview.isApproved ? 'checked' : ''}>
                        <label class="form-check-label" for="isApproved">
                            Approved
                        </label>
                    </div>
                </div>

                <div class="col-12 d-flex gap-2">
                    <button class="btn btn-primary" type="submit">
                        Update review
                    </button>
                    <a class="btn btn-outline-secondary"
                       href="${pageContext.request.contextPath}/MainController?action=reviewList">
                        Cancel
                    </a>
                </div>
            </form>
        </div>
    </div>
</c:if>

<div class="table-responsive">
    <table class="table align-middle">
        <thead>
            <tr>
                <th>ID</th>
                <th>User</th>
                <th>Product</th>
                <th>Order</th>
                <th>Rating</th>
                <th>Comment</th>
                <th>Approved</th>
                <th>Actions</th>
            </tr>
        </thead>

        <tbody>
            <c:forEach var="review" items="${reviews}">
                <tr>
                    <td>${review.reviewID}</td>
                    <td><c:out value="${review.user.username}"/></td>
                    <td><c:out value="${review.product.productName}"/></td>
                    <td>${review.order.orderNumber}</td>
                    <td>${review.rating}/5</td>
                    <td><c:out value="${review.comment}"/></td>
                    <td>
                        <span class="badge ${review.isApproved ? 'bg-success' : 'bg-warning'}">
                            ${review.isApproved ? 'Yes' : 'No'}
                        </span>
                    </td>
                    <td>
                        <div class="d-flex gap-2">
                            <a class="btn btn-sm btn-outline-primary"
                               href="${pageContext.request.contextPath}/MainController?action=reviewEdit&id=${review.reviewID}">
                                Edit
                            </a>

                            <form method="post"
                                  action="${pageContext.request.contextPath}/MainController">

                                <input type="hidden"
                                       name="_csrf"
                                       value="${sessionScope.csrfToken}">
                                <input type="hidden" name="action" value="reviewDelete">
                                <input type="hidden" name="id" value="${review.reviewID}">

                                <button class="btn btn-sm btn-outline-danger"
                                        type="submit"
                                        onclick="return confirm('Delete this review?')">
                                    Delete
                                </button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<%@include file="/common/footer.jsp"%>
