<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>

<t:pageTemplate pageTitle="Add Car Photo">
    <h1>Add or replace photo for ${car.licensePlate}</h1>
    <form method="POST" enctype="multipart/form-data" action="${pageContext.request.contextPath}/AddCarPhoto">
        <input type="hidden" name="car_id" value="${car.id}">
        <div class="mb-3">
            <label for="photo" class="form-label">Image (JPEG, PNG, GIF or WebP; up to 5 MB)</label>
            <input class="form-control" type="file" id="photo" name="photo" accept="image/jpeg,image/png,image/gif,image/webp" required>
        </div>
        <button class="btn btn-primary" type="submit">Upload Photo</button>
    </form>
</t:pageTemplate>
