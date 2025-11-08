package com.example.demo.controller;

import com.example.demo.model.Book;
import com.example.demo.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // Главная страница
    @GetMapping("/home")
    public String showHomePage() {
        return "home";
    }

    // Показать все книги
    @GetMapping
    public String listBooks(Model model) {
        List<Book> books = bookService.findAll();
        model.addAttribute("books", books);
        return "books/list";
    }

    // Форма создания книги
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("book", new Book());
        return "books/create";
    }

    // Создание книги
    @PostMapping("/create")
    public String createBook(@ModelAttribute Book book, RedirectAttributes redirectAttributes) {
        bookService.save(book);
        redirectAttributes.addFlashAttribute("successMessage", "Книга успешно добавлена!");
        return "redirect:/books";
    }

    // Форма редактирования книги
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Book book = bookService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Неверный ID книги: " + id));
        model.addAttribute("book", book);
        return "books/edit";
    }

    // Обновление книги
    @PostMapping("/update/{id}")
    public String updateBook(@PathVariable("id") Long id, @ModelAttribute Book book,
                             RedirectAttributes redirectAttributes) {
        book.setId(id);
        bookService.save(book);
        redirectAttributes.addFlashAttribute("successMessage", "Книга успешно обновлена!");
        return "redirect:/books";
    }

    // Форма удаления книги
    @GetMapping("/delete/{id}")
    public String showDeleteForm(@PathVariable("id") Long id, Model model) {
        Book book = bookService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Неверный ID книги: " + id));
        model.addAttribute("book", book);
        return "books/delete";
    }

    // Удаление книги
    @PostMapping("/delete/{id}")
    public String deleteBook(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        bookService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Книга успешно удалена!");
        return "redirect:/books";
    }

    // Форма поиска по автору
    @GetMapping("/search/author")
    public String showSearchByAuthorForm() {
        return "books/search-author";
    }

    // Поиск по автору
    @PostMapping("/search/author")
    public String searchByAuthor(@RequestParam("author") String author, Model model) {
        List<Book> books = bookService.findByAuthor(author);
        model.addAttribute("books", books);
        model.addAttribute("searchCriteria", "Автор: " + author);
        return "books/search-results";
    }

    // Форма поиска по цене
    @GetMapping("/search/price")
    public String showSearchByPriceForm() {
        return "books/search-price";
    }

    // Поиск по цене
    @PostMapping("/search/price")
    public String searchByPrice(@RequestParam("price") double price, Model model) {
        List<Book> books = bookService.findByPriceGreaterThan(price);
        model.addAttribute("books", books);
        model.addAttribute("searchCriteria", "Цена выше: " + price);
        return "books/search-results";
    }
}