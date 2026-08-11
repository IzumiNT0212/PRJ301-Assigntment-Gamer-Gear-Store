<%@page contentType="text/html; charset=UTF-8"
        pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core"
          prefix="c"%>

<c:set var="pageTitle" value="Users"/>
<%@include file="/common/header.jsp"%>

<h1 class="mb-3">User CRUD</h1>

<c:if test="${not empty error}">
    <div class="alert alert-danger">
        <c:out value="${error}"/>
    </div>
</c:if>

<div id="userForm" class="card mb-4">
    <div class="card-header">
        <strong>
            ${empty editUser ? 'Create user' : 'Update user'}
        </strong>
    </div>

    <div class="card-body">
        <form method="post"
              action="${pageContext.request.contextPath}/MainController"
              class="row g-3">

            <input type="hidden"
                   name="_csrf"
                   value="${sessionScope.csrfToken}">

            <input type="hidden"
                   name="action"
                   value="userSave">

            <c:if test="${not empty editUser}">
                <input type="hidden"
                       name="id"
                       value="${editUser.userID}">
            </c:if>

            <div class="col-md-4">
                <label class="form-label">
                    Username
                </label>

                <input class="form-control"
                       name="username"
                       value="<c:out value='${editUser.username}'/>"
                       maxlength="50"
                       required>
            </div>

            <div class="col-md-4">
                <label class="form-label">
                    Email
                </label>

                <input class="form-control"
                       name="email"
                       type="email"
                       value="<c:out value='${editUser.email}'/>"
                       maxlength="150"
                       required>
            </div>

            <div class="col-md-4">
                <label class="form-label">
                    Full name
                </label>

                <input class="form-control"
                       name="fullName"
                       value="<c:out value='${editUser.fullName}'/>"
                       maxlength="150"
                       required>
            </div>

            <div class="col-md-3">
                <label class="form-label">
                    Phone
                </label>

                <input class="form-control"
                       name="phone"
                       value="<c:out value='${editUser.phone}'/>"
                       maxlength="30">
            </div>

            <div class="col-md-3">
                <label class="form-label">
                    Password
                </label>

                <c:choose>
                    <c:when test="${empty editUser}">
                        <input class="form-control"
                               name="password"
                               type="password"
                               minlength="6"
                               required>
                    </c:when>

                    <c:otherwise>
                        <input class="form-control"
                               name="password"
                               type="password"
                               minlength="6"
                               placeholder="Leave blank to keep current password">
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="col-md-3">
                <label class="form-label">
                    Role
                </label>

                <select class="form-select"
                        name="roleID"
                        required>

                    <c:forEach var="role" items="${roles}">
                        <option value="${role.roleID}"
                                ${not empty editUser
                                  and editUser.role.roleID eq role.roleID
                                  ? 'selected'
                                  : ''}>
                            <c:out value="${role.roleName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="col-md-3">
                <label class="form-label">
                    Status
                </label>

                <select class="form-select"
                        name="status"
                        required>

                    <option value="ACTIVE"
                            ${empty editUser
                              or editUser.status eq 'ACTIVE'
                              ? 'selected'
                              : ''}>
                        ACTIVE
                    </option>

                    <option value="BLOCKED"
                            ${editUser.status eq 'BLOCKED'
                              ? 'selected'
                              : ''}>
                        BLOCKED
                    </option>
                </select>
            </div>

            <div class="col-12 d-flex gap-2">
                <button class="btn btn-primary"
                        type="submit">
                    ${empty editUser ? 'Create' : 'Update'}
                </button>

                <c:if test="${not empty editUser}">
                    <a class="btn btn-outline-secondary"
                       href="${pageContext.request.contextPath}/MainController?action=userList">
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
                <th>Username</th>
                <th>Full name</th>
                <th>Email</th>
                <th>Role</th>
                <th>Status</th>
                <th class="text-end">Actions</th>
            </tr>
        </thead>

        <tbody>
            <c:forEach var="user" items="${users}">
                <tr>
                    <td>
                        <c:out value="${user.userID}"/>
                    </td>

                    <td>
                        <strong>
                            <c:out value="${user.username}"/>
                        </strong>
                    </td>

                    <td>
                        <c:out value="${user.fullName}"/>
                    </td>

                    <td>
                        <c:out value="${user.email}"/>
                    </td>

                    <td>
                        <c:out value="${user.role.roleName}"/>
                    </td>

                    <td>
                        <c:out value="${user.status}"/>
                    </td>

                    <td class="text-end">
                        <div class="d-inline-flex gap-2">
                            <a class="btn btn-sm btn-outline-success"
                               href="${pageContext.request.contextPath}/MainController?action=userForm&id=${user.userID}#userForm">
                                Edit
                            </a>

                            <form method="post"
                                  action="${pageContext.request.contextPath}/MainController"
                                  onsubmit="return confirm('Permanently delete this user? This action cannot be undone.');">

                                <input type="hidden"
                                       name="_csrf"
                                       value="${sessionScope.csrfToken}">

                                <input type="hidden"
                                       name="action"
                                       value="userDelete">

                                <input type="hidden"
                                       name="id"
                                       value="${user.userID}">

                                <button class="btn btn-sm btn-outline-danger"
                                        type="submit"
                                        ${sessionScope.user.userID eq user.userID
                                          ? 'disabled'
                                          : ''}>
                                    Delete
                                </button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>

            <c:if test="${empty users}">
                <tr>
                    <td colspan="7"
                        class="text-center text-muted py-4">
                        No users found.
                    </td>
                </tr>
            </c:if>
        </tbody>
    </table>
</div>

<%@include file="/common/footer.jsp"%>
