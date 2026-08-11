<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<c:set var="pageTitle" value="Checkout"/>

<%@include file="/common/header.jsp"%>

<h1>Checkout</h1>

<c:if test="${not empty error}">
    <div class="alert alert-danger">
        ${error}
    </div>
</c:if>

<form method="post"
      action="${pageContext.request.contextPath}/MainController">
    <input type="hidden"
           name="_csrf"
           value="${sessionScope.csrfToken}">

    <input type="hidden"
           name="action"
           value="checkout">

    <div class="row">
        <div class="col-md-7">
            <div class="card">
                <div class="card-body">

                    <label class="form-label required">
                        Address
                    </label>

                    <select class="form-select mb-3"
                            name="addressID"
                            required>

                        <c:forEach var="a" items="${addresses}">
                            <option value="${a.addressID}">
                                ${a.receiverName}
                                -
                                ${a.detailAddress},
                                ${a.ward},
                                ${a.district},
                                ${a.province}
                            </option>
                        </c:forEach>
                    </select>

                    <a href="${pageContext.request.contextPath}/MainController?action=addressList">
                        Manage addresses
                    </a>

                    <label class="form-label mt-3">
                        Voucher
                    </label>

                    <input class="form-control"
                           name="voucherCode">

                    <label class="form-label mt-3">
                        Note
                    </label>

                    <textarea class="form-control"
                              name="note"></textarea>

                    <label class="form-label mt-3 required">
                        Payment
                    </label>

                    <select class="form-select"
                            name="paymentMethod">

                        <option value="COD">
                            COD
                        </option>

                        <option value="VNPAY">
                            VNPay sandbox
                        </option>
                    </select>

                    <div class="form-text mt-2">
                        COD orders remain payment PENDING until delivery is completed.
                        VNPay orders are confirmed only after a valid callback with the
                        correct checksum and amount.
                    </div>
                </div>
            </div>
        </div>

        <div class="col-md-5">
            <div class="card">
                <div class="card-body">
                    <h4>Summary</h4>

                    <c:forEach var="i" items="${cartItems}">
                        <div class="d-flex justify-content-between">
                            <span>
                                ${i.product.productName}
                                x
                                ${i.quantity}
                            </span>

                            <span>
                                <fmt:formatNumber value="${i.lineTotal}"
                                                  pattern="#,##0"/>
                                VND
                            </span>
                        </div>
                    </c:forEach>

                    <hr>

                    <h5>
                        Total before discount:
                        <fmt:formatNumber value="${total}"
                                          pattern="#,##0"/>
                        VND
                    </h5>

                    <button class="btn btn-success w-100 mt-3"
                            type="submit">
                        Place order
                    </button>
                </div>
            </div>
        </div>
    </div>
</form>

<%@include file="/common/footer.jsp"%>