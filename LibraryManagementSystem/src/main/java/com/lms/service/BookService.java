package com.lms.service;

import java.util.List;

import com.lms.pojo.Book;
import com.lms.pojo.BookIssued;

public interface BookService {
    boolean addBook(Book book);
    
    public List<Book> getAllBookList();
    
//    public Book getBookById(long bookId);

	Book getBookById(long bookId);

	boolean updateBook(Book book);
	
	public boolean assignBook(BookIssued bookIssued);

	List<Book> getAllAvailableBookList();
	
	public BookIssued getIssuedBookById(long issuedId);

	List<BookIssued> getAllIssuedBookList();

	boolean updateBookReturn(BookIssued bookIssued);

	List<BookIssued> getIssuedBookListForDashboard();

	

}
