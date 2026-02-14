package com.ecommerce.servlet;

import com.ecommerce.dto.ProductDTO;
import com.ecommerce.ejb.ProductService;
import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.io.Reader;
import java.util.List;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name="ProductServlet", urlPatterns={"/api/products", "/api/products/*"})
public class ProductServlet
extends HttpServlet {
    private static final long serialVersionUID = 1L;
    @EJB
    private ProductService productService;
    private ObjectMapper objectMapper = new ObjectMapper().registerModule((Module)new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try {
            String pathInfo = request.getPathInfo();
            String category = request.getParameter("category");
            String availableParam = request.getParameter("available");
            if (pathInfo == null || pathInfo.equals("/")) {
                if (category != null && !category.isEmpty()) {
                    List<ProductDTO> products = this.productService.findProductsByCategory(category);
                    response.setStatus(200);
                    response.getWriter().write(this.objectMapper.writeValueAsString(products));
                } else if ("true".equalsIgnoreCase(availableParam)) {
                    List<ProductDTO> products = this.productService.getAvailableProducts();
                    response.setStatus(200);
                    response.getWriter().write(this.objectMapper.writeValueAsString(products));
                } else {
                    List<ProductDTO> products = this.productService.getAllProducts();
                    response.setStatus(200);
                    response.getWriter().write(this.objectMapper.writeValueAsString(products));
                }
            } else {
                String idStr = pathInfo.substring(1);
                Long id = Long.parseLong(idStr);
                ProductDTO product = this.productService.findProductById(id);
                if (product != null) {
                    response.setStatus(200);
                    response.getWriter().write(this.objectMapper.writeValueAsString((Object)product));
                } else {
                    response.setStatus(404);
                    response.getWriter().write("{\"error\": \"Product not found\"}");
                }
            }
        }
        catch (NumberFormatException e) {
            response.setStatus(400);
            response.getWriter().write("{\"error\": \"Invalid product ID\"}");
        }
        catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try {
            ProductDTO productDTO = (ProductDTO)this.objectMapper.readValue((Reader)request.getReader(), ProductDTO.class);
            ProductDTO created = this.productService.createProduct(productDTO);
            response.setStatus(201);
            response.getWriter().write(this.objectMapper.writeValueAsString((Object)created));
        }
        catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(400);
                response.getWriter().write("{\"error\": \"Product ID is required\"}");
                return;
            }
            String idStr = pathInfo.substring(1);
            Long id = Long.parseLong(idStr);
            ProductDTO productDTO = (ProductDTO)this.objectMapper.readValue((Reader)request.getReader(), ProductDTO.class);
            ProductDTO updated = this.productService.updateProduct(id, productDTO);
            response.setStatus(200);
            response.getWriter().write(this.objectMapper.writeValueAsString((Object)updated));
        }
        catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(400);
                response.getWriter().write("{\"error\": \"Product ID is required\"}");
                return;
            }
            String idStr = pathInfo.substring(1);
            Long id = Long.parseLong(idStr);
            this.productService.deleteProduct(id);
            response.setStatus(204);
        }
        catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
