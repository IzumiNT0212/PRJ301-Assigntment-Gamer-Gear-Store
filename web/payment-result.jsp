<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<c:set var="pageTitle" value="Payment result"/>
<%@include file="/common/header.jsp"%>

<div class="mx-auto" style="max-width: 720px;">
    <c:choose>
        <c:when test="${paymentSuccess}">
            <div class="alert alert-success">
                <h2 class="mb-2">Payment successful</h2>
                <p class="mb-0">
                    <c:out value="${paymentMessage}"/>
                </p>
            </div>
        </c:when>

        <c:otherwise>
            <div class="alert alert-danger">
                <h2 class="mb-2">Payment not completed</h2>
                <p class="mb-0">
                    <c:out value="${paymentMessage}"/>
                </p>
            </div>
        </c:otherwise>
    </c:choose>

    <c:if test="${not empty orderNumber}">
        <div class="card mb-3">
            <div class="card-body">
                <div class="text-muted small">Order number</div>
                <strong><c:out value="${orderNumber}"/></strong>

                <c:if test="${not paymentStateChanged}">
                    <div class="small text-muted mt-2">
                        This callback had already been processed, so no
                        database values were changed again.
                    </div>
                </c:if>
            </div>
        </div>
    </c:if>

    <div class="d-flex flex-wrap gap-2">
        <c:if test="${not empty orderID}">
            <a class="btn btn-primary"
               href="${pageContext.request.contextPath}/MainController?action=orderDetail&id=${orderID}">
                View order
            </a>
        </c:if>

        <a class="btn btn-outline-secondary"
           href="${pageContext.request.contextPath}/MainController?action=orderHistory">
            Order history
        </a>
    </div>
</div>

<%@include file="/common/footer.jsp"%>
