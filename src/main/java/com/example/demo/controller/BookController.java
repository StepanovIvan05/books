package com.example.demo.controller;

import com.example.demo.model.Book;
import com.example.demo.service.BookService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // Главная страница с приветствием
    @GetMapping("/home")
    public String showHomePage(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));
        
        model.addAttribute("username", username);
        model.addAttribute("isAdmin", isAdmin);
        return "books/home";
    }

    // Показать все книги - доступно USER и ADMIN
    @GetMapping
    public String listBooks(Model model) {
        List<Book> books = bookService.findAll();
        model.addAttribute("books", books);
        return "books/list";
    }

    // Форма создания книги - только ADMIN
    @GetMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String showCreateForm(Model model) {
        model.addAttribute("book", new Book());
        return "books/create";
    }

    // Создание книги - только ADMIN
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createBook(@ModelAttribute Book book, RedirectAttributes redirectAttributes) {
        bookService.save(book);
        redirectAttributes.addFlashAttribute("successMessage", "Книга успешно добавлена!");
        return "redirect:/books";
    }

    // Форма редактирования - только ADMIN
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Book book = bookService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Неверный ID книги: " + id));
        model.addAttribute("book", book);
        return "books/edit";
    }

    // Обновление книги - только ADMIN
    @PostMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateBook(@PathVariable("id") Long id, @ModelAttribute Book book, 
                           RedirectAttributes redirectAttributes) {
        book.setId(id);
        bookService.save(book);
        redirectAttributes.addFlashAttribute("successMessage", "Книга успешно обновлена!");
        return "redirect:/books";
    }

    // Форма удаления - только ADMIN
    @GetMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String showDeleteForm(@PathVariable("id") Long id, Model model) {
        Book book = bookService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Неверный ID книги: " + id));
        model.addAttribute("book", book);
        return "books/delete";
    }

    // Удаление книги - только ADMIN
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteBook(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        bookService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Книга успешно удалена!");
        return "redirect:/books";
    }

    // Поиск по автору - доступно USER и ADMIN
    @GetMapping("/search/author")
    public String showSearchByAuthorForm() {
        return "books/search-author";
    }

    @PostMapping("/search/author")
    public String searchByAuthor(@RequestParam("author") String author, Model model) {
        List<Book> books = bookService.findByAuthor(author);
        model.addAttribute("books", books);
        model.addAttribute("searchCriteria", "Автор: " + author);
        return "books/search-results";
    }

    // Поиск по цене - доступно USER и ADMIN
    @GetMapping("/search/price")
    public String showSearchByPriceForm() {
        return "books/search-price";
    }

    @PostMapping("/search/price")
    public String searchByPrice(@RequestParam("price") double price, Model model) {
        List<Book> books = bookService.findByPriceGreaterThan(price);
        model.addAttribute("books", books);
        model.addAttribute("searchCriteria", "Цена выше: " + price);
        return "books/search-results";
    }
}