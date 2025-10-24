/**
 * 
 */
package no.hvl.dat152.rest.ws.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import no.hvl.dat152.rest.ws.exceptions.AuthorNotFoundException;
import no.hvl.dat152.rest.ws.exceptions.BookNotFoundException;
import no.hvl.dat152.rest.ws.exceptions.UpdateBookFailedException;
import no.hvl.dat152.rest.ws.model.Author;
import no.hvl.dat152.rest.ws.model.Book;
import no.hvl.dat152.rest.ws.repository.AuthorRepository;

/**
 * @author tdoy
 */
@Service
public class AuthorService {

	@Autowired
	private AuthorRepository authorRepository;
		
	
	public Author findById(int id) throws AuthorNotFoundException {
		
		Author author = authorRepository.findById(id)
				.orElseThrow(()-> new AuthorNotFoundException("Author with the id: "+id+ "not found!"));
		
		return author;
	}
	
	public Author saveAuthor(Author author) {
		return authorRepository.save(author);
	}
		
	
	public Author updateAuthor(Author author, int id) throws AuthorNotFoundException {
		Optional<Author> a = authorRepository.findById(id);
		if (a==null) throw new AuthorNotFoundException("Author with id: " + id + " not found");
		
		a.get().setAuthorId(author.getAuthorId());
		a.get().setBooks(author.getBooks());
		a.get().setFirstname(author.getFirstname());
		a.get().setLastname(author.getLastname());
		return authorRepository.save(a.get());
	}
		
	
	public List<Author> findAll() throws AuthorNotFoundException {
		return (List<Author>) authorRepository.findAll();
	}
	
	
	public void deleteById(int id) throws AuthorNotFoundException {
		Optional<Author> author = authorRepository.findById(id);
		if (author.isEmpty()) throw new AuthorNotFoundException("Author with id: " + id + " not found");
		
	    authorRepository.delete(author.get());
	}

	
	public Set<Book> findBooksByAuthorId(int id) {
		return authorRepository.findById(id).get().getBooks();
	}
}
