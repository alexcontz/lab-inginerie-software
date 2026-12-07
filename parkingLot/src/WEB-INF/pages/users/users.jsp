<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:pageTemplate pageTitle="Users">
    <h1>Users</h1>
    <c:if test="${pageContext.request.isUserInRole('WRITE_USERS')}">
        <a href="${pageContext.request.contextPath}/AddUser" class="btn btn-primary btn-lg">Add User</a>
    </c:if>
    <c:if test="${pageContext.request.isUserInRole('INVOICING')}">
        <form method="POST" action="${pageContext.request.contextPath}/Users">
            <div class="container text-center">
                <c:forEach var="user" items="${users}">
                    <div class="row">
                        <div class="col">
                            <input type="checkbox" name="user_ids" value="${user.id}" aria-label="Select ${user.username} for invoice">
                        </div>
                        <div class="col">${user.username}</div>
                        <div class="col">${user.email}</div>
                        <div class="col">
                            <c:if test="${pageContext.request.isUserInRole('WRITE_USERS')}">
                                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/EditUser?id=${user.id}">Edit User</a>
                            </c:if>
                        </div>
                    </div>
                </c:forEach>
            </div>
            <button class="btn btn-primary" type="submit" name="invoice" value="true">Create Invoice</button>
        </form>
        <section class="mt-4" aria-labelledby="invoice-heading">
            <h2 id="invoice-heading">Current invoice</h2>
            <c:choose>
                <c:when test="${empty invoices}"><p>No users selected.</p></c:when>
                <c:otherwise>
                    <ol>
                        <c:forEach var="invoice" items="${invoices}" varStatus="status">
                            <li>${status.index + 1}. ${invoice} — selected</li>
                        </c:forEach>
                    </ol>
                </c:otherwise>
            </c:choose>
        </section>
    </c:if>
    <c:if test="${not pageContext.request.isUserInRole('INVOICING')}">
        <div class="container text-center">
            <c:forEach var="user" items="${users}">
                <div class="row">
                    <div class="col">${user.username}</div>
                    <div class="col">${user.email}</div>
                    <div class="col">
                        <c:if test="${pageContext.request.isUserInRole('WRITE_USERS')}">
                            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/EditUser?id=${user.id}">Edit User</a>
                        </c:if>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:if>
</t:pageTemplate>
