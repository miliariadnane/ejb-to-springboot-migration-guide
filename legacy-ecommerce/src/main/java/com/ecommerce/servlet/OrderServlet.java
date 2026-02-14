package com.ecommerce.servlet;

import com.ecommerce.ejb.OrderService;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.OrderStatus;
import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name="OrderServlet", urlPatterns={"/api/orders", "/api/orders/*"})
public class OrderServlet
extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String ORDER_SERVICE_KEY = "orderService";
    @EJB
    private OrderService orderService;
    private ObjectMapper objectMapper = new ObjectMapper().registerModule((Module)new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private OrderService getOrderService(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        OrderService service = (OrderService)session.getAttribute(ORDER_SERVICE_KEY);
        if (service == null) {
            service = this.orderService;
            session.setAttribute(ORDER_SERVICE_KEY, (Object)service);
        }
        return service;
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                String customerIdStr = request.getParameter("customerId");
                if (customerIdStr != null) {
                    Long customerId = Long.parseLong(customerIdStr);
                    List<Order> orders = this.orderService.getCustomerOrders(customerId);
                    response.setStatus(200);
                    response.getWriter().write(this.objectMapper.writeValueAsString(orders));
                } else {
                    response.setStatus(400);
                    response.getWriter().write("{\"error\": \"Customer ID required\"}");
                }
            } else if (pathInfo.equals("/cart")) {
                OrderService service = this.getOrderService(request);
                List<OrderItem> items = service.getCartItems();
                response.setStatus(200);
                response.getWriter().write(this.objectMapper.writeValueAsString(items));
            } else if (pathInfo.equals("/cart/total")) {
                OrderService service = this.getOrderService(request);
                BigDecimal total = service.calculateTotal();
                response.setStatus(200);
                response.getWriter().write("{\"total\": " + total + "}");
            } else {
                String idStr = pathInfo.substring(1);
                Long id = Long.parseLong(idStr);
                Order order = this.orderService.getOrderById(id);
                response.setStatus(200);
                response.getWriter().write(this.objectMapper.writeValueAsString((Object)order));
            }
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
            String pathInfo = request.getPathInfo();
            OrderService service = this.getOrderService(request);
            if (pathInfo == null || pathInfo.equals("/init")) {
                String customerIdStr = request.getParameter("customerId");
                Long customerId = Long.parseLong(customerIdStr);
                service.initializeOrder(customerId);
                response.setStatus(200);
                response.getWriter().write("{\"message\": \"Order initialized\"}");
            } else if (pathInfo.equals("/cart/add")) {
                String productIdStr = request.getParameter("productId");
                String quantityStr = request.getParameter("quantity");
                Long productId = Long.parseLong(productIdStr);
                Integer quantity = Integer.parseInt(quantityStr);
                service.addItemToCart(productId, quantity);
                response.setStatus(200);
                response.getWriter().write("{\"message\": \"Item added to cart\"}");
            } else if (pathInfo.equals("/shipping")) {
                Map addressData = (Map)this.objectMapper.readValue((Reader)request.getReader(), Map.class);
                service.setShippingAddress((String)addressData.get("address"), (String)addressData.get("city"), (String)addressData.get("country"), (String)addressData.get("postalCode"));
                response.setStatus(200);
                response.getWriter().write("{\"message\": \"Shipping address set\"}");
            } else if (pathInfo.equals("/submit")) {
                Long orderId = service.submitOrder();
                response.setStatus(201);
                response.getWriter().write("{\"orderId\": " + orderId + "}");
            } else if (pathInfo.matches("/\\d+/cancel")) {
                String idStr = pathInfo.split("/")[1];
                Long orderId = Long.parseLong(idStr);
                service.cancelOrder(orderId);
                response.setStatus(200);
                response.getWriter().write("{\"message\": \"Order cancelled\"}");
            } else {
                response.setStatus(404);
                response.getWriter().write("{\"error\": \"Endpoint not found\"}");
            }
        }
        catch (IllegalStateException e) {
            response.setStatus(409);
            response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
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
            if (pathInfo != null && pathInfo.matches("/\\d+/status")) {
                String idStr = pathInfo.split("/")[1];
                Long orderId = Long.parseLong(idStr);
                String statusStr = request.getParameter("status");
                OrderStatus status = OrderStatus.valueOf(statusStr);
                this.orderService.updateOrderStatus(orderId, status);
                response.setStatus(200);
                response.getWriter().write("{\"message\": \"Order status updated\"}");
            } else {
                response.setStatus(404);
                response.getWriter().write("{\"error\": \"Endpoint not found\"}");
            }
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
            if (pathInfo != null && pathInfo.equals("/cart")) {
                OrderService service = this.getOrderService(request);
                service.checkout();
                request.getSession().removeAttribute(ORDER_SERVICE_KEY);
                response.setStatus(204);
            } else if (pathInfo != null && pathInfo.matches("/cart/\\d+")) {
                String indexStr = pathInfo.substring(pathInfo.lastIndexOf("/") + 1);
                int index = Integer.parseInt(indexStr);
                OrderService service = this.getOrderService(request);
                service.removeItemFromCart(index);
                response.setStatus(200);
                response.getWriter().write("{\"message\": \"Item removed\"}");
            }
        }
        catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
