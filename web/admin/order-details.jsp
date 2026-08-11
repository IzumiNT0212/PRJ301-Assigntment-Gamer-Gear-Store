<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<c:set var="pageTitle" value="Order detail CRUD"/>
<%@include file="/common/header.jsp"%>

<h1 class="mb-3">OrderDetail CRUD</h1>

<c:if test="${not empty error}">
    <div class="alert alert-danger">
        <c:out value="${error}"/>
    </div>
</c:if>

<div class="card mb-4">
    <div class="card-header">
        ${empty editDetail ? 'Add order detail' : 'Update order detail'}
    </div>

    <div class="card-body">
        <form method="post"
              action="${pageContext.request.contextPath}/MainController"
              class="row g-3">

            <input type="hidden"
                   name="_csrf"
                   value="${sessionScope.csrfToken}">
            <input type="hidden" name="action" value="orderDetailSave">

            <c:if test="${not empty editDetail}">
                <input type="hidden"
                       name="id"
                       value="${editDetail.orderDetailID}">
            </c:if>

            <div class="col-md-4">
                <label class="form-label required">Order</label>
                <select class="form-select" name="orderID" required>
                    <option value="">Select order</option>
                    <c:forEach var="order" items="${orders}">
                        <option value="${order.orderID}"
                                ${not empty editDetail
                                  and editDetail.order.orderID eq order.orderID
                                  ? 'selected' : ''}>
                            ${order.orderNumber} - ${order.user.username}
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="col-md-4">
                <label class="form-label required">Product</label>
                <select class="form-select" name="productID" required>
                    <option value="">Select product</option>
                    <c:forEach var="product" items="${products}">
                        <option value="${product.productID}"
                                ${not empty editDetail
                                  and editDetail.product.productID eq product.productID
                                  ? 'selected' : ''}>
                            ${product.productID} - ${product.productName}
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="col-md-4">
                <label class="form-label">Product name snapshot</label>
                <input class="form-control"
                       name="productName"
                       value="${editDetail.productName}"
                       placeholder="Leave blank to use current product name">
            </div>

            <div class="col-md-3">
                <label class="form-label required">Quantity</label>
                <input class="form-control"
                       name="quantity"
                       type="number"
                       min="1"
                       value="${editDetail.quantity}"
                       required>
            </div>

            <div class="col-md-3">
                <label class="form-label required">Unit price</label>
                <input class="form-control"
                       name="unitPrice"
                       type="number"
                       min="0"
                       step="0.01"
                       value="${editDetail.unitPrice}"
                       required>
            </div>

            <div class="col-md-3">
                <label class="form-label">Discount percent</label>
                <input class="form-control"
                       name="discountPercent"
                       type="number"
                       min="0"
                       max="100"
                       step="0.01"
                       value="${empty editDetail.discountPercent ? 0 : editDetail.discountPercent}">
            </div>

            <div class="col-md-3 d-flex align-items-end gap-2">
                <button class="btn btn-primary" type="submit">
                    ${empty editDetail ? 'Add' : 'Update'}
                </button>

                <c:if test="${not empty editDetail}">
                    <a class="btn btn-outline-secondary"
                       href="${pageContext.request.contextPath}/MainController?action=orderDetailAdmin">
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
                <th>Order</th>
                <th>Product</th>
                <th>Quantity</th>
                <th>Unit price</th>
                <th>Discount</th>
                <th>Line total</th>
                <th>Actions</th>
            </tr>
        </thead>

        <tbody>
            <c:forEach var="detail" items="${details}">
                <tr>
                    <td>${detail.orderDetailID}</td>
                    <td>${detail.order.orderNumber}</td>
                    <td><c:out value="${detail.productName}"/></td>
                    <td>${detail.quantity}</td>
                    <td>
                        <fmt:formatNumber value="${detail.unitPrice}"
                                          pattern="#,##0"/>
                    </td>
                    <td>${detail.discountPercent}%</td>
                    <td>
                        <fmt:formatNumber value="${detail.lineTotal}"
                                          pattern="#,##0"/>
                    </td>
                    <td>
                        <div class="d-flex gap-2">
                            <a class="btn btn-sm btn-outline-primary"
                               href="${pageContext.request.contextPath}/MainController?action=orderDetailEdit&id=${detail.orderDetailID}">
                                Edit
                            </a>

                            <form method="post"
                                  action="${pageContext.request.contextPath}/MainController">

                                <input type="hidden"
                                       name="_csrf"
                                       value="${sessionScope.csrfToken}">
                                <input type="hidden" name="action" value="orderDetailDelete">
                                <input type="hidden" name="id" value="${detail.orderDetailID}">

                                <button class="btn btn-sm btn-outline-danger"
                                        type="submit"
                                        onclick="return confirm('Delete this order detail?')">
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
