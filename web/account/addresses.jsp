<%@page contentType="text/html; charset=UTF-8"
        pageEncoding="UTF-8"%>

<%@taglib uri="http://java.sun.com/jsp/jstl/core"
          prefix="c"%>

<c:set var="pageTitle" value="Addresses"/>

<%@include file="/common/header.jsp"%>

<h1 class="mb-4">Addresses</h1>

<form method="post"
      action="${pageContext.request.contextPath}/MainController"
      class="row g-2 mb-4">

    <input type="hidden"
           name="_csrf"
           value="${sessionScope.csrfToken}">

    <input type="hidden"
           name="action"
           value="addressSave">

    <div class="col-md-3">
        <input type="text"
               class="form-control"
               name="receiverName"
               placeholder="Receiver"
               required>
    </div>

    <div class="col-md-2">
        <input type="text"
               class="form-control"
               name="receiverPhone"
               placeholder="Phone"
               required>
    </div>

    <div class="col-md-2">
        <input type="text"
               class="form-control"
               name="province"
               placeholder="Province"
               required>
    </div>

    <div class="col-md-2">
        <input type="text"
               class="form-control"
               name="district"
               placeholder="District"
               required>
    </div>

    <div class="col-md-2">
        <input type="text"
               class="form-control"
               name="ward"
               placeholder="Ward"
               required>
    </div>

    <div class="col-12">
        <input type="text"
               class="form-control"
               name="detailAddress"
               placeholder="Detail address"
               required>
    </div>

    <div class="col-12 d-flex align-items-center gap-3">
        <label class="form-check-label">
            <input type="checkbox"
                   class="form-check-input me-1"
                   name="isDefault">
            Default
        </label>

        <button type="submit"
                class="btn btn-primary">
            Save
        </button>
    </div>
</form>

<div class="table-responsive">
    <table class="table">
        <thead>
            <tr>
                <th>Receiver</th>
                <th>Phone</th>
                <th>Address</th>
                <th>Action</th>
            </tr>
        </thead>

        <tbody>
            <c:forEach var="address"
                       items="${addresses}">

                <tr>
                    <td>
                        <c:out value="${address.receiverName}"/>
                    </td>

                    <td>
                        <c:out value="${address.receiverPhone}"/>
                    </td>

                    <td>
                        <c:out value="${address.detailAddress}"/>,
                        <c:out value="${address.ward}"/>,
                        <c:out value="${address.district}"/>,
                        <c:out value="${address.province}"/>
                    </td>

                    <td>
                        <form method="post"
                              action="${pageContext.request.contextPath}/MainController"
                              class="m-0">

                            <input type="hidden"
                                   name="_csrf"
                                   value="${sessionScope.csrfToken}">

                            <input type="hidden"
                                   name="action"
                                   value="addressDelete">

                            <input type="hidden"
                                   name="id"
                                   value="${address.addressID}">

                            <button type="submit"
                                    class="btn btn-sm btn-danger">
                                Delete
                            </button>
                        </form>
                    </td>
                </tr>

            </c:forEach>

            <c:if test="${empty addresses}">
                <tr>
                    <td colspan="4"
                        class="text-center text-muted py-4">
                        No addresses found.
                    </td>
                </tr>
            </c:if>
        </tbody>
    </table>
</div>

<%@include file="/common/footer.jsp"%>