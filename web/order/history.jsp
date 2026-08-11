<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<c:set var="pageTitle" value="Order history"/>

<%@include file="/common/header.jsp"%>

<h1>Order history</h1>

<c:choose>
    <c:when test="${empty orders}">
        <div class="alert alert-info">
            You do not have any orders.
        </div>
    </c:when>

    <c:otherwise>
        <div class="table-responsive">
            <table class="table table-striped align-middle">
                <thead>
                    <tr>
                        <th>Number</th>
                        <th>Date</th>
                        <th>Status</th>
                        <th>Total</th>
                        <th></th>
                    </tr>
                </thead>

                <tbody>
                    <c:forEach var="o" items="${orders}">
                        <tr>
                            <td>${o.orderNumber}</td>

                            <td>${o.createdAt}</td>

                            <td>
                                <span class="badge bg-secondary">
                                    ${o.orderStatus}
                                </span>
                            </td>

                            <td>
                                <fmt:formatNumber value="${o.totalAmount}"
                                                  pattern="#,##0"/>
                                VND
                            </td>

                            <td>
                                <a href="MainController?action=orderDetail&id=${o.orderID}">
                                    View
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@include file="/common/footer.jsp"%>