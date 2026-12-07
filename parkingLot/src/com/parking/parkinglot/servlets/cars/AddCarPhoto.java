package com.parking.parkinglot.servlets.cars;

import com.parking.parkinglot.common.CarDto;
import com.parking.parkinglot.common.IdParser;
import com.parking.parkinglot.ejb.CarsBean;
import jakarta.annotation.security.DeclareRoles;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

@DeclareRoles("WRITE_CARS")
@ServletSecurity(@HttpConstraint(rolesAllowed = "WRITE_CARS"))
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
@WebServlet(name = "AddCarPhoto", value = "/AddCarPhoto")
public class AddCarPhoto extends HttpServlet {
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/gif", "image/webp");

    @Inject
    CarsBean carsBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long carId = IdParser.parseId(request.getParameter("id"), response, "Invalid car id");
        if (carId == null) {
            return;
        }
        CarDto car = carsBean.findById(carId);
        if (car == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute("car", car);
        request.getRequestDispatcher("/WEB-INF/pages/cars/addCarPhoto.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long carId = IdParser.parseId(request.getParameter("car_id"), response, "Invalid car id");
        if (carId == null) {
            return;
        }
        CarDto car = carsBean.findById(carId);
        if (car == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Part photo = request.getPart("photo");
        if (photo == null || photo.getSize() == 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Choose an image to upload");
            return;
        }
        String fileType = photo.getContentType();
        if (fileType == null || !ALLOWED_TYPES.contains(fileType.toLowerCase(Locale.ROOT))) {
            response.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Unsupported image type");
            return;
        }
        String submittedName = photo.getSubmittedFileName();
        String filename = submittedName == null ? "" : Path.of(submittedName.replace('\\', '/')).getFileName().toString();
        if (filename.isBlank() || filename.length() > 255) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid image filename");
            return;
        }
        byte[] fileContent;
        try (var input = photo.getInputStream()) {
            fileContent = input.readAllBytes();
        }
        fileType = fileType.toLowerCase(Locale.ROOT);
        if (!matchesImageSignature(fileType, fileContent)) {
            response.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Image content does not match its type");
            return;
        }
        carsBean.addPhotoToCar(carId, filename, fileType, fileContent);
        response.sendRedirect(request.getContextPath() + "/Cars");
    }

    private boolean matchesImageSignature(String fileType, byte[] content) {
        return switch (fileType) {
            case "image/jpeg" -> content.length >= 3
                    && (content[0] & 0xff) == 0xff && (content[1] & 0xff) == 0xd8 && (content[2] & 0xff) == 0xff;
            case "image/png" -> content.length >= 8
                    && (content[0] & 0xff) == 0x89 && content[1] == 'P' && content[2] == 'N' && content[3] == 'G';
            case "image/gif" -> content.length >= 6
                    && content[0] == 'G' && content[1] == 'I' && content[2] == 'F';
            case "image/webp" -> content.length >= 12
                    && content[0] == 'R' && content[1] == 'I' && content[2] == 'F' && content[3] == 'F'
                    && content[8] == 'W' && content[9] == 'E' && content[10] == 'B' && content[11] == 'P';
            default -> false;
        };
    }
}
