package com.ebookstore.service;

import com.ebookstore.entity.Book;
import com.ebookstore.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Page<Book> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
    }

    public Book getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new RuntimeException("Book not found with ISBN: " + isbn));
    }

    public List<Book> getBooksByCategory(String category) {
        return bookRepository.findByCategory(category);
    }

    public Page<Book> getBooksByCategory(String category, Pageable pageable) {
        return bookRepository.findByCategory(category, pageable);
    }

    public List<Book> getBooksByAuthor(String author) {
        return bookRepository.findByAuthor(author);
    }

    public Page<Book> getBooksByAuthor(String author, Pageable pageable) {
        return bookRepository.findByAuthor(author, pageable);
    }

    public List<Book> getFeaturedBooks() {
        return bookRepository.findByFeaturedTrue();
    }

    public List<Book> getBestsellerBooks() {
        return bookRepository.findByBestsellerTrue();
    }

    public List<Book> getNewArrivalBooks() {
        return bookRepository.findByNewArrivalTrue();
    }

    public Page<Book> searchBooks(String keyword, Pageable pageable) {
        return bookRepository.searchBooks(keyword, pageable);
    }

    public List<String> getAllCategories() {
        return bookRepository.findAllCategories();
    }

    public List<String> getAllAuthors() {
        return bookRepository.findAllAuthors();
    }

    public List<Book> getRelatedBooks(Long id) {
        Book book = getBookById(id);
        return bookRepository.findByCategory(book.getCategory()).stream()
                .filter(relatedBook -> !relatedBook.getId().equals(id))
                .limit(4)
                .collect(Collectors.toList());
    }

    public Book createBook(Book book) {
        return bookRepository.save(book);
    }

    public Book updateBook(Long id, Book bookDetails) {
        Book book = getBookById(id);
        
        book.setTitle(bookDetails.getTitle());
        book.setAuthor(bookDetails.getAuthor());
        book.setDescription(bookDetails.getDescription());
        book.setIsbn(bookDetails.getIsbn());
        book.setPrice(bookDetails.getPrice());
        book.setDiscountPrice(bookDetails.getDiscountPrice());
        book.setCategory(bookDetails.getCategory());
        book.setPublisher(bookDetails.getPublisher());
        book.setPublicationYear(bookDetails.getPublicationYear());
        book.setLanguage(bookDetails.getLanguage());
        book.setPageCount(bookDetails.getPageCount());
        book.setCoverImageUrl(bookDetails.getCoverImageUrl());
        book.setStockQuantity(bookDetails.getStockQuantity());
        book.setFeatured(bookDetails.getFeatured());
        book.setBestseller(bookDetails.getBestseller());
        book.setNewArrival(bookDetails.getNewArrival());
        book.setStatus(bookDetails.getStatus());
        
        return bookRepository.save(book);
    }

    public void deleteBook(Long id) {
        Book book = getBookById(id);
        bookRepository.delete(book);
    }

    public boolean isBookAvailable(Long id, int quantity) {
        Book book = getBookById(id);
        return book.getStockQuantity() >= quantity && 
               book.getStatus() == Book.BookStatus.AVAILABLE;
    }

    public void updateStock(Long id, int quantity) {
        Book book = getBookById(id);
        int newStock = book.getStockQuantity() - quantity;
        
        if (newStock < 0) {
            throw new RuntimeException("Insufficient stock for book: " + book.getTitle());
        }
        
        book.setStockQuantity(newStock);
        
        if (newStock == 0) {
            book.setStatus(Book.BookStatus.OUT_OF_STOCK);
        }
        
        bookRepository.save(book);
    }
}

// Made with Bob
