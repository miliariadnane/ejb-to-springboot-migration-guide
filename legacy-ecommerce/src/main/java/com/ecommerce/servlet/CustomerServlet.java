package com.ecommerce.servlet;

import com.ecommerce.dto.CustomerDTO;
import com.ecommerce.ejb.CustomerService;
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

@WebServlet(name="CustomerServlet", urlPatterns={"/api/customers", "/api/customers/*"})
public class CustomerServlet
extends HttpServlet {
    private static final long serialVersionUID = 1L;
    @EJB
    private CustomerService customerService;
    private ObjectMapper objectMapper = new ObjectMapper().registerModule((Module)new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        block10: {
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            try {
                String pathInfo = request.getPathInfo();
                if (pathInfo == null || pathInfo.equals("/")) {
                    String email = request.getParameter("email");
                    if (email != null && !email.isEmpty()) {
                        CustomerDTO customer = this.customerService.findCustomerByEmail(email);
                        if (customer != null) {
                            response.setStatus(200);
                            response.getWriter().write(this.objectMapper.writeValueAsString((Object)customer));
                        } else {
                            response.setStatus(404);
                            response.getWriter().write("{\"error\": \"Customer not found with email: " + email + "\"}");
                        }
                    } else {
                        List<CustomerDTO> customers = this.customerService.getAllCustomers();
                        response.setStatus(200);
                        response.getWriter().write(this.objectMapper.writeValueAsString(customers));
                    }
                    break block10;
                }
                String idStr = pathInfo.substring(1);
                try {
                    Long id = Long.parseLong(idStr);
                    CustomerDTO customer = this.customerService.findCustomerById(id);
                    if (customer != null) {
                        response.setStatus(200);
                        response.getWriter().write(this.objectMapper.writeValueAsString((Object)customer));
                        break block10;
                    }
                    response.setStatus(404);
                    response.getWriter().write("{\"error\": \"Customer not found with id: " + id + "\"}");
                }
                catch (NumberFormatException e) {
                    response.setStatus(400);
                    response.getWriter().write("{\"error\": \"Invalid customer ID format\"}");
                }
            }
            catch (Exception e) {
                response.setStatus(500);
                response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
            }
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try {
            CustomerDTO customerDTO = (CustomerDTO)this.objectMapper.readValue((Reader)request.getReader(), CustomerDTO.class);
            CustomerDTO created = this.customerService.createCustomer(customerDTO);
            response.setStatus(201);
            response.getWriter().write(this.objectMapper.writeValueAsString((Object)created));
        }
        catch (IllegalArgumentException e) {
            response.setStatus(400);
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
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(400);
                response.getWriter().write("{\"error\": \"Customer ID is required\"}");
                return;
            }
            String idStr = pathInfo.substring(1);
            Long id = Long.parseLong(idStr);
            CustomerDTO customerDTO = (CustomerDTO)this.objectMapper.readValue((Reader)request.getReader(), CustomerDTO.class);
            CustomerDTO updated = this.customerService.updateCustomer(id, customerDTO);
            response.setStatus(200);
            response.getWriter().write(this.objectMapper.writeValueAsString((Object)updated));
        }
        catch (NumberFormatException e) {
            response.setStatus(400);
            response.getWriter().write("{\"error\": \"Invalid customer ID format\"}");
        }
        catch (IllegalArgumentException e) {
            response.setStatus(400);
            response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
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
                response.getWriter().write("{\"error\": \"Customer ID is required\"}");
                return;
            }
            String idStr = pathInfo.substring(1);
            Long id = Long.parseLong(idStr);
            this.customerService.deleteCustomer(id);
            response.setStatus(204);
        }
        catch (NumberFormatException e) {
            response.setStatus(400);
            response.getWriter().write("{\"error\": \"Invalid customer ID format\"}");
        }
        catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
