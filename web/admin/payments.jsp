<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<c:set var="pageTitle" value="Payments"/>
<%@include file="/common/header.jsp"%>

<h1 class="mb-3">Payment CRUD</h1>

<div class="alert alert-info">
    <strong>Internal refund:</strong> the button below only records
    <code>REFUNDED</code> in the GamerGear database. It does not send a refund
    request to VNPay. A real VNPay refund must be performed through a separate
    VNPay refund API or merchant process.
</div>

<div class="alert alert-secondary">
    Payment and order statuses are synchronized:
    <ul class="mb-0 mt-2">
        <li>PAID confirms a pending order.</li>
        <li>FAILED cancels an unpaid order and restores stock/voucher.</li>
        <li>REFUNDED is read-only after it is recorded.</li>
    </ul>
</div>

<c:if test="${not empty error}">
    <div class="alert alert-danger">
        <c:out value="${error}"/>
    </div>
</c:if>

<div class="table-responsive">
    <table class="table align-middle">
        <thead>
            <tr>
                <th>ID</th>
                <th>Order</th>
                <th>Method</th>
                <th>Amount</th>
                <th>Payment / Order</th>
                <th>Actions</th>
            </tr>
        </thead>

        <tbody>
            <c:forEach var="payment" items="${payments}">
                <tr>
                    <td>${payment.paymentID}</td>
                    <td>
                        <a href="${pageContext.request.contextPath}/MainController?action=orderDetail&id=${payment.order.orderID}">
                            <c:out value="${payment.order.orderNumber}"/>
                        </a>
                    </td>
                    <td><c:out value="${payment.paymentMethod}"/></td>
                    <td>
                        <fmt:formatNumber value="${payment.amount}"
                                          pattern="#,##0"/>
                        VND
                    </td>
                    <td>
                        <div class="mb-2">
                            Payment:
                            <strong>${payment.paymentStatus}</strong>
                            <br>
                            Order:
                            <strong>${payment.order.orderStatus}</strong>
                        </div>

                        <c:choose>
                            <c:when test="${payment.paymentStatus eq 'REFUNDED'}">
                                <span class="badge bg-warning">REFUNDED</span>
                                <div class="small text-muted mt-1">
                                    Internal record only; payment is read-only.
                                </div>
                            </c:when>

                            <c:otherwise>
                                <form method="post"
                                      action="${pageContext.request.contextPath}/MainController"
                                      class="row g-2">

                                    <input type="hidden"
                                           name="_csrf"
                                           value="${sessionScope.csrfToken}">
                                    <input type="hidden"
                                           name="action"
                                           value="paymentUpdate">
                                    <input type="hidden"
                                           name="id"
                                           value="${payment.paymentID}">

                                    <div class="col-lg-4">
                                        <select name="status"
                                                class="form-select form-select-sm">
                                            <option value="PENDING"
                                                    ${payment.paymentStatus eq 'PENDING' ? 'selected' : ''}>
                                                PENDING
                                            </option>
                                            <option value="PAID"
                                                    ${payment.paymentStatus eq 'PAID' ? 'selected' : ''}>
                                                PAID
                                            </option>
                                            <option value="FAILED"
                                                    ${payment.paymentStatus eq 'FAILED' ? 'selected' : ''}>
                                                FAILED
                                            </option>
                                        </select>
                                    </div>

                                    <div class="col-lg-5">
                                        <input class="form-control form-control-sm"
                                               name="transactionCode"
                                               value="${payment.transactionCode}"
                                               placeholder="Transaction code">
                                    </div>

                                    <div class="col-lg-3">
                                        <button class="btn btn-primary btn-sm w-100"
                                                type="submit">
                                            Save
                                        </button>
                                    </div>
                                </form>
                            </c:otherwise>
                        </c:choose>
                    </td>

                    <td>
                        <div class="d-flex flex-wrap gap-2">
                            <c:if test="${payment.paymentStatus eq 'PAID'}">
                                <form method="post"
                                      action="${pageContext.request.contextPath}/MainController">

                                    <input type="hidden"
                                           name="_csrf"
                                           value="${sessionScope.csrfToken}">
                                    <input type="hidden"
                                           name="action"
                                           value="paymentRefund">
                                    <input type="hidden"
                                           name="id"
                                           value="${payment.paymentID}">

                                    <button class="btn btn-warning btn-sm"
                                            type="submit"
                                            onclick="return confirm('Record an INTERNAL refund? This does not call the VNPay refund API.')">
                                        Internal refund
                                    </button>
                                </form>
                            </c:if>

                            <c:if test="${(payment.paymentStatus eq 'PENDING'
                                          or payment.paymentStatus eq 'FAILED')
                                          and payment.order.orderStatus eq 'CANCELLED'}">
                                <form method="post"
                                      action="${pageContext.request.contextPath}/MainController">

                                    <input type="hidden"
                                           name="_csrf"
                                           value="${sessionScope.csrfToken}">
                                    <input type="hidden"
                                           name="action"
                                           value="paymentDelete">
                                    <input type="hidden"
                                           name="id"
                                           value="${payment.paymentID}">

                                    <button class="btn btn-outline-danger btn-sm"
                                            type="submit"
                                            onclick="return confirm('Delete this payment record?')">
                                        Delete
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
