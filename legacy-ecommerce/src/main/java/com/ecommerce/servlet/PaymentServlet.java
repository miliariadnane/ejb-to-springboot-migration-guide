package com.ecommerce.servlet;

import com.ecommerce.ejb.PaymentService;
import com.ecommerce.entity.Payment;
import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.io.Reader;
import java.util.List;
import java.util.Map;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name="PaymentServlet", urlPatterns={"/api/payments", "/api/payments/*"})
public class PaymentServlet
extends HttpServlet {
    private static final long serialVersionUID = 1L;
    @EJB
    private PaymentService paymentService;
    private ObjectMapper objectMapper = new ObjectMapper().registerModule((Module)new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try {
            String pathInfo = request.getPathInfo();
            String orderIdParam = request.getParameter("orderId");
            if (pathInfo == null || pathInfo.equals("/")) {
                if (orderIdParam != null) {
                    Long orderId = Long.parseLong(orderIdParam);
                    List<Payment> payments = this.paymentService.getPaymentsByOrder(orderId);
                    response.setStatus(200);
                    response.getWriter().write(this.objectMapper.writeValueAsString(payments));
                } else {
                    response.setStatus(400);
                    response.getWriter().write("{\"error\": \"Order ID required\"}");
                }
            } else if (pathInfo.matches("/\\d+/validate")) {
                String idStr = pathInfo.split("/")[1];
                Long paymentId = Long.parseLong(idStr);
                boolean isValid = this.paymentService.validatePayment(paymentId);
                response.setStatus(200);
                response.getWriter().write("{\"valid\": " + isValid + "}");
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

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                Map paymentRequest = (Map)this.objectMapper.readValue((Reader)request.getReader(), Map.class);
                Long orderId = Long.valueOf(paymentRequest.get("orderId").toString());
                String paymentMethod = paymentRequest.get("paymentMethod").toString();
                String cardLastFour = paymentRequest.get("cardLastFour").toString();
                Payment payment = this.paymentService.processPayment(orderId, paymentMethod, cardLastFour);
                response.setStatus(201);
                response.getWriter().write(this.objectMapper.writeValueAsString((Object)payment));
            } else if (pathInfo.matches("/\\d+/refund")) {
                String idStr = pathInfo.split("/")[1];
                Long paymentId = Long.parseLong(idStr);
                this.paymentService.refundPayment(paymentId);
                response.setStatus(200);
                response.getWriter().write("{\"message\": \"Payment refunded successfully\"}");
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
}
