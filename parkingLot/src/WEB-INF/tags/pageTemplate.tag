<%@tag description="base page template" pageEncoding="UTF-8"%>
<%@attribute name="pageTitle" %>
<!DOCTYPE html>
<html>
<head>
    <title>${pageTitle}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</head>
<body>
    <jsp:include page="/WEB-INF/pages/shared/menu.jsp" />
    <main class="container-fluid mt-5">
        <jsp:doBody/>
    </main>
    <jsp:include page="/WEB-INF/pages/shared/footer.jsp" />
    <script src="${pageContext.request.contextPath}/scripts/form-validation.js"></script>
</body>
</html>
