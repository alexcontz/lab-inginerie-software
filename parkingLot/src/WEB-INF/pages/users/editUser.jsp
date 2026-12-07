<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>

<t:pageTemplate pageTitle="Edit User">
    <h1>Edit User</h1>
    <form method="POST" action="${pageContext.request.contextPath}/EditUser">
        <input type="hidden" name="user_id" value="${user.id}">
        <div class="mb-3">
            <label for="username" class="form-label">Username</label>
            <input class="form-control" id="username" name="username" value="${user.username}" required>
        </div>
        <div class="mb-3">
            <label for="email" class="form-label">Email</label>
            <input class="form-control" type="email" id="email" name="email" value="${user.email}" required>
        </div>
        <div class="mb-3">
            <label for="password" class="form-label">New password (leave blank to keep current)</label>
            <input class="form-control" type="password" id="password" name="password" autocomplete="new-password">
        </div>
        <button class="btn btn-primary" type="submit">Save Changes</button>
    </form>
</t:pageTemplate>
