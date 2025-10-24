/**
 * 
 */
package no.hvl.dat152.rest.ws.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import no.hvl.dat152.rest.ws.exceptions.BookNotFoundException;
import no.hvl.dat152.rest.ws.exceptions.UpdateBookFailedException;
import no.hvl.dat152.rest.ws.exceptions.UserNotFoundException;
import no.hvl.dat152.rest.ws.model.Author;
import no.hvl.dat152.rest.ws.model.Book;
import no.hvl.dat152.rest.ws.repository.BookRepository;

/**
 * @author tdoy
 */
@Service
public class BookService {

	@Autowired
	private BookRepository bookRepository;
	
	
	public Book saveBook(Book book) {
		
		return bookRepository.save(book);
		
	}
	
	public List<Book> findAll(){
		
		return (List<Book>) bookRepository.findAll();
		
	}
	
	
	public Book findByISBN(String isbn) throws BookNotFoundException {
		
		Book book = bookRepository.findByIsbn(isbn)
				.orElseThrow(() -> new BookNotFoundException("Book with isbn = "+isbn+" not found!"));
		
		return book;
	}
	
	public Book updateBook(Book book, String isbn)throws BookNotFoundException, UpdateBookFailedException {
		Book b = bookRepository.findBookByISBN(isbn);
		if (book==null) throw new BookNotFoundException("Book with isbn: " + isbn + " not found");
		
		try {
			b.setAuthors(book.getAuthors());
			b.setId(book.getId());
			b.setIsbn(book.getIsbn());
			b.setTitle(book.getTitle());
			return bookRepository.save(b);
		}catch (Exception e) {
			throw new UpdateBookFailedException("Failed to update book with isbn = " + isbn);
		}
	}
	
	public List<Book> findAllPaginate(Pageable page) {
		return (List<Book>) bookRepository.findAll(page);
	}
	
	public Set<Author> findAuthorsOfBookByISBN(String isbn) throws BookNotFoundException {
		Book book = bookRepository.findBookByISBN(isbn);
		if (book==null) throw new BookNotFoundException("Book with isbn: " + isbn + " not found");
		return book.getAuthors();
	}
	
	public void deleteById(long id)throws BookNotFoundException {
		Optional<Book> book = bookRepository.findById(id);
		if (book.isEmpty()) throw new BookNotFoundException("Book with id: " + id + " not found");
		
	    bookRepository.delete(book.get());
	}
	
	public void deleteByISBN(String isbn)throws BookNotFoundException {
		Optional<Book> book = Optional.ofNullable(bookRepository.findBookByISBN(isbn));
		if (book.isEmpty()) throw new BookNotFoundException("Book with isbn: " + isbn + " not found");
		
	    bookRepository.delete(book.get());
	}
	
	
}
