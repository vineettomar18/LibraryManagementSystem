package com.lms.controller;


import java.io.IOException;

import com.lms.pojo.User;
import com.lms.service.UserService;
import com.lms.serviceImpl.UserServiceImpl;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/login")
public class AuthenticationController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/jsp/login.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if("checkLogin".equalsIgnoreCase(action)){
            String username = request.getParameter("username");
            String password = request.getParameter("password");

            UserService userService = new UserServiceImpl();
           User user = userService.CheckLogin(username, password);
           if(user != null){
               RequestDispatcher dispatcher = request.getRequestDispatcher("/jsp/dashboard.jsp");
               dispatcher.forward(request, response);
           }else{
               request.setAttribute("errorMessage", "Invalid username or password");
             RequestDispatcher dispatcher = request.getRequestDispatcher("/jsp/login.jsp");
               dispatcher.forward(request, response);
           }
        }
        else {
            RequestDispatcher dispatcher = request.getRequestDispatcher("/jsp/error.jsp");
              dispatcher.forward(request, response);
        }


    }
}
