package org.example.task_ngay1.controller;

import jakarta.validation.Valid;
import org.example.task_ngay1.model.entity.Todo;
import org.example.task_ngay1.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class TodoController {

    @Autowired
    private TodoRepository todoRepository;

    @GetMapping
    public String showTodos(Model model) {
        model.addAttribute("todos", todoRepository.findAll());
        if (!model.containsAttribute("todo")) {
            model.addAttribute("todo", new Todo());
        }
        return "index";
    }

    @PostMapping("/add")
    public String addTodo(@Valid @ModelAttribute("todo") Todo todo,
                          BindingResult bindingResult,
                          Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("todos", todoRepository.findAll());
            return "index";
        }
        todoRepository.save(todo);
        return "redirect:/";
    }
}