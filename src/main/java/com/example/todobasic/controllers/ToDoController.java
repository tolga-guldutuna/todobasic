package com.example.todobasic.controllers;

import com.example.todobasic.exceptions.ResourceNotFoundException;
import com.example.todobasic.dto.ToDodto;
import com.example.todobasic.services.ToDoService;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Created on February, 2021
 *
 * @author tolga
 */

@Controller
public class ToDoController {

    private final ToDoService todoService;

    public ToDoController(ToDoService toDoService) {
        this.todoService = toDoService;
    }

    @GetMapping("/")
    public String indexPage(Model model) {
        List<ToDodto> todos = todoService.findCurrentUserToDos();
        model.addAttribute("todos", todos);
        return "index";
    }

    @GetMapping("/todo/{id}")
    public String todoPage(@PathVariable("id") Long id, Model model) {
        ToDodto todoRepr = todoService.findById(id).orElseThrow(ResourceNotFoundException::new);
        model.addAttribute("todo", todoRepr);
        return "todo";
    }

    @GetMapping("/todo/create")
    public String createTodoPage(Model model) {
        model.addAttribute("todo", new ToDodto());
        return "todo";
    }

    @PostMapping("/todo/create")
    public String createTodoPost(@Valid @ModelAttribute("todo") ToDodto todo, BindingResult result) {
        if (result.hasErrors()) {
            return "todo";
        }
        todoService.save(todo);
        return "redirect:/";
    }

    @PostMapping("/todo/delete/{id}")
    public String deleteTodo(@PathVariable Long id) {
        todoService.delete(id);
        return "redirect:/";
    }
}
