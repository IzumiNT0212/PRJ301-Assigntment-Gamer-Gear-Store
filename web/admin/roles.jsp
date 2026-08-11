<%@page contentType="text/html; charset=UTF-8"
        pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core"
          prefix="c"%>

<c:set var="pageTitle" value="Roles"/>
<%@include file="/common/header.jsp"%>

<h1 class="mb-3">Role CRUD</h1>

<c:if test="${not empty error}">
    <div class="alert alert-danger">
        <c:out value="${error}"/>
    </div>
</c:if>

<div id="roleForm" class="card mb-4">
    <div class="card-header">
        <strong>
            ${empty editRole ? 'Create role' : 'Update role'}
        </strong>
    </div>

    <div class="card-body">
        <form method="post"
              action="${pageContext.request.contextPath}/MainController"
              class="row g-2 align-items-end">

            <input type="hidden"
                   name="_csrf"
                   value="${sessionScope.csrfToken}">

            <input type="hidden"
                   name="action"
                   value="roleSave">

            <c:if test="${not empty editRole}">
                <input type="hidden"
                       name="id"
                       value="${editRole.roleID}">
            </c:if>

            <div class="col-md-4">
                <label class="form-label">
                    Role name
                </label>

                <input class="form-control"
                       name="roleName"
                       value="<c:out value='${editRole.roleName}'/>"
                       placeholder="Role name"
                       maxlength="50"
                       required>
            </div>

            <div class="col-md-5">
                <label class="form-label">
                    Description
                </label>

                <input class="form-control"
                       name="description"
                       value="<c:out value='${editRole.description}'/>"
                       placeholder="Description">
            </div>

            <div class="col-md-3 d-flex gap-2">
                <button class="btn btn-primary"
                        type="submit">
                    ${empty editRole ? 'Create' : 'Update'}
                </button>

                <c:if test="${not empty editRole}">
                    <a class="btn btn-outline-secondary"
                       href="${pageContext.request.contextPath}/MainController?action=roleList">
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
                <th>Role name</th>
                <th>Description</th>
                <th class="text-end">Actions</th>
            </tr>
        </thead>

        <tbody>
            <c:forEach var="role" items="${roles}">
                <tr>
                    <td>
                        <c:out value="${role.roleID}"/>
                    </td>

                    <td>
                        <strong>
                            <c:out value="${role.roleName}"/>
                        </strong>
                    </td>

                    <td>
                        <c:out value="${role.description}"/>
                    </td>

                    <td class="text-end">
                        <div class="d-inline-flex gap-2">
                            <a class="btn btn-sm btn-outline-success"
                               href="${pageContext.request.contextPath}/MainController?action=roleEdit&id=${role.roleID}#roleForm">
                                Edit
                            </a>

                            <c:set var="systemRole"
                                   value="${role.roleName eq 'Admin'
                                            or role.roleName eq 'Staff'
                                            or role.roleName eq 'Customer'}"/>

                            <form method="post"
                                  action="${pageContext.request.contextPath}/MainController"
                                  onsubmit="return confirm('Soft delete this role?');">

                                <input type="hidden"
                                       name="_csrf"
                                       value="${sessionScope.csrfToken}">

                                <input type="hidden"
                                       name="action"
                                       value="roleDelete">

                                <input type="hidden"
                                       name="id"
                                       value="${role.roleID}">

                                <button class="btn btn-sm btn-outline-danger"
                                        type="submit"
                                        ${systemRole ? 'disabled' : ''}>
                                    Delete
                                </button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>

            <c:if test="${empty roles}">
                <tr>
                    <td colspan="4"
                        class="text-center text-muted py-4">
                        No active roles found.
                    </td>
                </tr>
            </c:if>
        </tbody>
    </table>
</div>
<%@include file="/common/footer.jsp"%>
