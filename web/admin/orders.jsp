<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<c:set var="pageTitle" value="Orders admin"/>
<%@include file="/common/header.jsp"%>

<h1 class="mb-3">Order CRUD</h1>

<div class="alert alert-info">
    Order creation happens during checkout. Delete is implemented as
    <strong>soft delete</strong> by changing the order status to CANCELLED.
</div>

<div class="table-responsive">
    <table class="table align-middle">
        <thead>
            <tr>
                <th>ID</th>
                <th>Number</th>
                <th>User</th>
                <th>Total</th>
                <th>Status / Update</th>
                <th>Actions</th>
            </tr>
        </thead>

        <tbody>
            <c:forEach var="order" items="${orders}">
                <tr>
                    <td>${order.orderID}</td>
                    <td><c:out value="${order.orderNumber}"/></td>
                    <td><c:out value="${order.user.username}"/></td>
                    <td>
                        <fmt:formatNumber value="${order.totalAmount}"
                                          pattern="#,##0"/>
                        VND
                    </td>
                    <td>
                        <form method="post"
                              action="${pageContext.request.contextPath}/MainController"
                              class="d-flex gap-2">

                            <input type="hidden"
                                   name="_csrf"
                                   value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="orderStatus">
                            <input type="hidden" name="id" value="${order.orderID}">

                            <select class="form-select form-select-sm"
                                    name="status">
                                <option value="PENDING"
                                        ${order.orderStatus eq 'PENDING' ? 'selected' : ''}>
                                    PENDING
                                </option>
                                <option value="CONFIRMED"
                                        ${order.orderStatus eq 'CONFIRMED' ? 'selected' : ''}>
                                    CONFIRMED
                                </option>
                                <option value="SHIPPING"
                                        ${order.orderStatus eq 'SHIPPING' ? 'selected' : ''}>
                                    SHIPPING
                                </option>
                                <option value="COMPLETED"
                                        ${order.orderStatus eq 'COMPLETED' ? 'selected' : ''}>
                                    COMPLETED
                                </option>
                                <option value="CANCELLED"
                                        ${order.orderStatus eq 'CANCELLED' ? 'selected' : ''}>
                                    CANCELLED
                                </option>
                            </select>

                            <button class="btn btn-primary btn-sm" type="submit">
                                Update
                            </button>
                        </form>
                    </td>
                    <td>
                        <div class="d-flex flex-wrap gap-2">
                            <a class="btn btn-sm btn-outline-primary"
                               href="${pageContext.request.contextPath}/MainController?action=orderDetail&id=${order.orderID}">
                                View
                            </a>

                            <c:if test="${order.orderStatus ne 'CANCELLED'}">
                                <form method="post"
                                      action="${pageContext.request.contextPath}/MainController">

                                    <input type="hidden"
                                           name="_csrf"
                                           value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="action" value="orderDelete">
                                    <input type="hidden" name="id" value="${order.orderID}">

                                    <button class="btn btn-sm btn-outline-danger"
                                            type="submit"
                                            onclick="return confirm('Soft delete this order by setting it to CANCELLED?')">
                                        Soft delete
                                    </button>
                                </form>
                            </c:if>
                        </div>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<%@include file="/common/footer.jsp"%>
