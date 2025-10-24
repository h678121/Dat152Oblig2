/**
 * 
 */
package no.hvl.dat152.rest.ws.controller;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import no.hvl.dat152.rest.ws.exceptions.AuthorNotFoundException;
import no.hvl.dat152.rest.ws.exceptions.BookNotFoundException;
import no.hvl.dat152.rest.ws.exceptions.UpdateBookFailedException;
import no.hvl.dat152.rest.ws.model.Author;
import no.hvl.dat152.rest.ws.model.Book;
import no.hvl.dat152.rest.ws.service.AuthorService;
import no.hvl.dat152.rest.ws.service.BookService;

/**
 * 
 */
@RestController
@RequestMapping("/elibrary/api/v1")
@PreAuthorize("hasAuthority('ADMIN')")
public class AuthorController {

	@Autowired
	private AuthorService authorService;
	
	// TODO - getAllAuthor (@Mappings, URI, and method)
	@GetMapping("/authors")
	public ResponseEntity<Object> getAllAuthor() throws AuthorNotFoundException{
		List<Author> authors = authorService.findAll();
		
		if(authors.isEmpty())
			return new ResponseEntity<>(HttpStatus.NO_CONTENT);
		
		return new ResponseEntity<>(authors, HttpStatus.OK);
	}
	
	// TODO - getAuthor (@Mappings, URI, and method)
	@GetMapping("/authors/{id}")
	public ResponseEntity<Object> getAuthor(@PathVariable int id) throws AuthorNotFoundException {
		Author author = authorService.findById(id);
		return new ResponseEntity<>(author, HttpStatus.OK);
	}
	
	// TODO - getBooksByAuthorId (@Mappings, URI, and method)
	@GetMapping("/authors/{id}/books")
	public ResponseEntity<Object> getBooksByAuthorId(@PathVariable int id) throws AuthorNotFoundException {
		Author author = authorService.findById(id);
		
		return new ResponseEntity<>(author.getBooks(),HttpStatus.OK);
	}
	
	// TODO - createAuthor (@Mappings, URI, and method)
	@PostMapping("/authors")
	public ResponseEntity<Author> createAuthor(@RequestBody Author author){
		
		Author nauthor = authorService.saveAuthor(author);
		
		return new ResponseEntity<>(nauthor, HttpStatus.CREATED);
	}
	
	// TODO - updateAuthor (@Mappings, URI, and method)
	@PutMapping("/authors/{id}")
	public ResponseEntity<Object> updateAuthor(@PathVariable int id, @RequestBody Author author) throws AuthorNotFoundException {
		Author oldAuthor = authorService.findById(id);
		if (oldAuthor == null) {
			throw new AuthorNotFoundException("Author with id " + id + " not found.");
		}
		
		oldAuthor.setAuthorId(author.getAuthorId());
		oldAuthor.setBooks(author.getBooks());
		oldAuthor.setFirstname(author.getFirstname());
		oldAuthor.setLastname(author.getLastname());
		
		Author savedAuthor = authorService.updateAuthor(oldAuthor, id);
		
		return new ResponseEntity<>(savedAuthor, HttpStatus.OK);
	}
}
