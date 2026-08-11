<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<c:set var="pageTitle" value="Cart management"/>
<%@include file="/common/header.jsp"%>

<h1 class="mb-3">Cart CRUD</h1>

<p class="text-muted">
    This administration page is used to demonstrate CRUD operations on the
    Cart model. The normal customer cart is still created automatically.
</p>

<c:if test="${not empty error}">
    <div class="alert alert-danger">
        <c:out value="${error}"/>
    </div>
</c:if>

<div class="card mb-4">
    <div class="card-header">
        ${empty editCart ? 'Create cart' : 'Update cart owner'}
    </div>

    <div class="card-body">
        <form method="post"
              action="${pageContext.request.contextPath}/MainController"
              class="row g-3 align-items-end">

            <input type="hidden"
                   name="_csrf"
                   value="${sessionScope.csrfToken}">

            <input type="hidden" name="action" value="cartAdminSave">

            <c:if test="${not empty editCart}">
                <input type="hidden" name="id" value="${editCart.cartID}">
            </c:if>

            <div class="col-md-8">
                <label class="form-label required">User</label>
                <select class="form-select" name="userID" required>
                    <option value="">Select user</option>
                    <c:forEach var="user" items="${users}">
                        <option value="${user.userID}"
                                ${not empty editCart
                                  and editCart.user.userID eq user.userID
                                  ? 'selected' : ''}>
                            ${user.username} - ${user.fullName}
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="col-md-4 d-flex gap-2">
                <button class="btn btn-primary" type="submit">
                    ${empty editCart ? 'Create' : 'Update'}
                </button>

                <c:if test="${not empty editCart}">
                    <a class="btn btn-outline-secondary"
                       href="${pageContext.request.contextPath}/MainController?action=cartAdmin">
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
                <th>User</th>
                <th>Items</th>
                <th>Created</th>
                <th>Updated</th>
                <th>Actions</th>
            </tr>
        </thead>

        <tbody>
            <c:forEach var="cart" items="${carts}">
                <tr>
                    <td>${cart.cartID}</td>
                    <td>
                        <strong><c:out value="${cart.user.username}"/></strong>
                        <div class="small text-muted">
                            <c:out value="${cart.user.fullName}"/>
                        </div>
                    </td>
                    <td>${cart.items.size()}</td>
                    <td>${cart.createdAt}</td>
                    <td>${cart.updatedAt}</td>
                    <td>
                        <div class="d-flex gap-2">
                            <a class="btn btn-sm btn-outline-primary"
                               href="${pageContext.request.contextPath}/MainController?action=cartAdminEdit&id=${cart.cartID}">
                                Edit
                            </a>

                            <form method="post"
                                  action="${pageContext.request.contextPath}/MainController">

                                <input type="hidden"
                                       name="_csrf"
                                       value="${sessionScope.csrfToken}">
                                <input type="hidden" name="action" value="cartAdminDelete">
                                <input type="hidden" name="id" value="${cart.cartID}">

                                <button class="btn btn-sm btn-outline-danger"
                                        type="submit"
                                        onclick="return confirm('Delete this cart and all of its cart items?')">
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

<c:if test="${empty carts}">
    <div class="alert alert-info">No carts found.</div>
</c:if>

<%@include file="/common/footer.jsp"%>
