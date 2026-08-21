package com.lms.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.lms.pojo.Book;
import com.lms.pojo.BookIssued;
import com.lms.pojo.User;
import com.lms.service.BookService;
import com.lms.service.UserService;
import com.lms.serviceImpl.BookServiceImpl;
import com.lms.serviceImpl.UserServiceImpl;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/BookController")
public class BookController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    	String action = request.getParameter("action");

        if ("showAddBook".equalsIgnoreCase(action)) {
            RequestDispatcher dispatcher = request.getRequestDispatcher("/jsp/addBook.jsp");
            dispatcher.forward(request, response);
        }
        else if ("allBookList".equalsIgnoreCase(action)) {

            BookService bookService = new BookServiceImpl();

            List<Book> booklist = bookService.getAllBookList();

            request.setAttribute("booklist", booklist);

            RequestDispatcher dispatcher =
                    request.getRequestDispatcher("/jsp/bookList.jsp");

            dispatcher.forward(request, response);
        }
        else if("viewBook".equalsIgnoreCase(action)) {
			List<Book> booklist = new ArrayList<>(); 
			
			long bookId = Long.parseLong(request.getParameter("bookId"));
			
			BookService bookService = new BookServiceImpl();
			Book book = bookService.getBookById(bookId);

			if(book != null) {
				request.setAttribute("book", book);
				
				RequestDispatcher dispatcher = request.getRequestDispatcher("jsp/editBook.jsp");
				dispatcher.forward(request, response);
			}
			else {
				booklist = bookService.getAllBookList();
				
				if(booklist != null && booklist.size() > 0) {
					request.setAttribute("errorMessage", "Book data not found.!!");
					request.setAttribute("booklist", booklist);
					
					RequestDispatcher dispatcher = request.getRequestDispatcher("jsp/bookList.jsp");
					dispatcher.forward(request, response);
				}
			}
        }
			else if("showAssignBook".equalsIgnoreCase(action)) {
				UserService userService = new UserServiceImpl();
				BookService bookService = new BookServiceImpl();
				
				List<Book> bookList = new ArrayList<>();
				bookList = bookService.getAllAvailableBookList();
				
				List<User> userList = new ArrayList<>();
				userList = userService.getAllUserList();
				
				System.out.println("Available Books: " + bookList.size());
			    System.out.println("Users: " + userList.size());
				
				if(bookList != null && bookList.size() > 0 && userList !=null && userList.size() > 0) {
					request.setAttribute("bookList", bookList);
					request.setAttribute("userList", userList);
					RequestDispatcher dispatcher = request.getRequestDispatcher("jsp/assignBook.jsp");
					dispatcher.forward(request, response);
				}
				else {
					request.setAttribute("errorMessage", "Either book or user not available. Please try again.");
					RequestDispatcher dispatcher = request.getRequestDispatcher("jsp/assignBook.jsp");
					dispatcher.forward(request, response);
				}
			}
			else if("assignBook".equalsIgnoreCase(action)) {
				long bookId = Long.parseLong(request.getParameter("bookId"));
				long userId = Long.parseLong(request.getParameter("userId"));
				
				String dueDate = request.getParameter("dueDate");
				String assignmmentNotes = request.getParameter("assignmmentNotes");
				
				Book book = new Book();
				book.setBookId(bookId);
				
				User user = new User();
				user.setUserId(userId);
				
				BookIssued bookIssued = new BookIssued();
				bookIssued.setBook(book);
				bookIssued.setUser(user);
				
				DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
				LocalDate localDueDate = null;
		        try {
		            localDueDate = LocalDate.parse(dueDate, dateFormatter);
		            System.out.println("Parsed localDueDate: " + localDueDate);
		        } catch (DateTimeParseException e) {
		            System.err.println("Error parsing date: " + e.getMessage());
		        }
				
				bookIssued.setDueDate(localDueDate);
				bookIssued.setAssignmentNotes(assignmmentNotes);
				
				BookService bookService = new BookServiceImpl();
				boolean assignflag = bookService.assignBook(bookIssued);
				if(assignflag) {
					HttpSession session = request.getSession();
					session.setAttribute("sucessMessage", "Book assign successful!!");
					response.sendRedirect("BookController?action=showAssignBook");
				}
				else {
					request.setAttribute("errorMessage", "Book not assigned. Please try again.");
					RequestDispatcher dispatcher = request.getRequestDispatcher("jsp/assignBook.jsp");
					dispatcher.forward(request, response);
				}
			}
			else if("showReturnBook".equalsIgnoreCase(action)) {
				BookService bookService = new BookServiceImpl();
				List<BookIssued> issuedList = bookService.getAllIssuedBookList();
				
				if(issuedList != null && issuedList.size() > 0) {
					LocalDate today = LocalDate.now();
					
					for (BookIssued bookIssued : issuedList) {
						LocalDate dueDate = bookIssued.getDueDate();
						
						if(dueDate.isBefore(today)) {
							bookIssued.setDueDayStatus("Overdue");
						}
						else if(dueDate.isEqual(today)) { 
							bookIssued.setDueDayStatus("Due Today");
						}
						else {
							bookIssued.setDueDayStatus("Active");
						}
					}
					
					request.setAttribute("issuedList", issuedList);
					RequestDispatcher dispatcher = request.getRequestDispatcher("jsp/returnBook.jsp");
					dispatcher.forward(request, response);
				}
			}
			else if("showReturnBookDetails".equalsIgnoreCase(action)) {
				long issuedId = Long.parseLong(request.getParameter("issuedId"));
				
				System.out.println("Issued ID: " + issuedId);
				
				BookService bookService = new BookServiceImpl();
				BookIssued bookIssued = bookService.getIssuedBookById(issuedId);
				
				System.out.println("BookIssued object: " + bookIssued);
				
				if(bookIssued != null) {
					System.out.println("BookIssued found");
					request.setAttribute("bookIssued", bookIssued);
					RequestDispatcher dispatcher = request.getRequestDispatcher("jsp/showReturnBookDetails.jsp");
					dispatcher.forward(request, response);
				}
			}
			
			else {
				System.out.print("No action found");
			}
		}
    

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("Inside BookController doPost");

        String action = request.getParameter("action");

        if ("addBook".equalsIgnoreCase(action)) {

            String bookTitle = request.getParameter("bookTitle");
            String author = request.getParameter("author");
            String isbn = request.getParameter("isbn");
            String category = request.getParameter("category");
            String publisher = request.getParameter("publisher");
            String availableCopies = request.getParameter("availableCopies");
            String numberofcopies = request.getParameter("numberofcopies");

            Book book = new Book();

            book.setTitle(bookTitle);
            book.setAuthor(author);
            book.setCategory(category);
            book.setIsbn(isbn);
            book.setPublisher(publisher);
            book.setTotalCopies(Integer.parseInt(numberofcopies));
            book.setAvailableCopies(Integer.parseInt(availableCopies));
            book.setCreatedAt(new Date());
            book.setStatus("AVAILABLE");

            BookService bookService = new BookServiceImpl();

            boolean flag = bookService.addBook(book);

            if (flag) {

                List<Book> booklist = bookService.getAllBookList();

                request.setAttribute("booklist", booklist);
                request.setAttribute("successMessage",
                        "Book added successfully!!");

                RequestDispatcher dispatcher =
                        request.getRequestDispatcher("/jsp/bookList.jsp");

                dispatcher.forward(request, response);

            } else {

                request.setAttribute("errorMessage",
                        "Something went wrong");

                RequestDispatcher dispatcher =
                        request.getRequestDispatcher("/jsp/addBook.jsp");

                dispatcher.forward(request, response);
            }

        } else if ("allBookList".equalsIgnoreCase(action)) {

            BookService bookService = new BookServiceImpl();

            List<Book> booklist = bookService.getAllBookList();

            request.setAttribute("booklist", booklist);

            RequestDispatcher dispatcher =
                    request.getRequestDispatcher("/jsp/bookList.jsp");

            dispatcher.forward(request, response);

        } 
        else if("updateBook".equalsIgnoreCase(action)) {
        	System.out.println("Inside updateBook block");
        	
			String bookTitle = request.getParameter("bookTitle");
			String author = request.getParameter("author");
			String isbn = request.getParameter("isbn");
			String category = request.getParameter("category");
			String publisher = request.getParameter("publisher");
			String numberofcopies = request.getParameter("numberofcopies");
			long bookId = Long.parseLong(request.getParameter("bookId"));
			String availableCopies = request.getParameter("availableCopies");
			
			Book book = new Book();
			book.setTitle(bookTitle);
			book.setAuthor(author);
			book.setCategory(category);
            book.setIsbn(isbn);
            book.setPublisher(publisher);
            book.setTotalCopies(Integer.parseInt(numberofcopies));
            book.setBookId(bookId);
            book.setAvailableCopies(Integer.parseInt(availableCopies));
			
			BookService bookService = new BookServiceImpl();
			boolean updatedFlag = bookService.updateBook(book);

			if (updatedFlag) {

			    response.sendRedirect(
			            "BookController?action=allBookList"
			    );

			} else {

			    request.setAttribute("book", book);

			    request.setAttribute(
			            "errorMessage",
			            "Something went wrong"
			    );

			    RequestDispatcher dispatcher =
			            request.getRequestDispatcher(
			                    "/jsp/editBook.jsp"
			            );

			    dispatcher.forward(request, response);
			}
		}
       
    else if("returnBook".equalsIgnoreCase(action)) {

        System.out.println("Inside returnBook");

        int issuedId = Integer.parseInt(request.getParameter("issuedId"));

        String returnDate = request.getParameter("returnDate");
        String bookCondition = request.getParameter("bookCondition");
        String returnNotes = request.getParameter("returnNotes");

        System.out.println("Issued ID: " + issuedId);
        System.out.println("Return Date: " + returnDate);
        System.out.println("Book Condition: " + bookCondition);
        System.out.println("Return Notes: " + returnNotes);

        BookIssued bookIssued = new BookIssued();

        bookIssued.setIssueId(issuedId);

        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd");

        LocalDate localReturnDate = null;

        try {
            localReturnDate =
                    LocalDate.parse(returnDate, dateFormatter);

        } catch (DateTimeParseException e) {
            System.err.println("Error parsing date: " + e.getMessage());
        }

        bookIssued.setReturnDate(localReturnDate);
        bookIssued.setBookCondition(bookCondition);
        bookIssued.setReturnNotes(returnNotes);

        BookService bookService = new BookServiceImpl();

        boolean flag = bookService.updateBookReturn(bookIssued);

        if(flag) {

            System.out.println("Book returned successfully");

            HttpSession session = request.getSession();

            session.setAttribute(
                    "sucessMessage",
                    "Book return successful!!"
            );

            response.sendRedirect(
                    "BookController?action=showReturnBook"
            );

        } else {

            System.out.println("Book return failed");

            HttpSession session = request.getSession();

            session.setAttribute(
                    "errorMessage",
                    "Something went wrong"
            );

            response.sendRedirect(
                    "BookController?action=showReturnBook"
            );
        }
    }
    else {

        System.out.println("no action found");
    }
}
}