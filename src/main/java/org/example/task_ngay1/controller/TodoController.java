package org.example.task_ngay1.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.task_ngay1.model.entity.Todo;
import org.example.task_ngay1.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/")
public class TodoController {

    @Autowired
    private TodoRepository todoRepository;

    @GetMapping("/welcome")
    public String showWelcomePage(HttpSession session) {
        if (session.getAttribute("ownerName") != null) {
            return "redirect:/";
        }
        return "welcome";
    }

    @PostMapping("/login")
    public String login(@RequestParam("ownerName") String ownerName, HttpSession session, RedirectAttributes redirectAttributes) {
        if (ownerName == null || ownerName.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Tên không được để trống!");
            return "redirect:/welcome";
        }
        session.setAttribute("ownerName", ownerName.trim());
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // Xóa session
        return "redirect:/welcome";
    }

    @GetMapping
    public String showTodos(Model model, HttpSession session) {
        if (session.getAttribute("ownerName") == null) {
            return "redirect:/welcome";
        }

        model.addAttribute("todos", todoRepository.findAll());
        if (!model.containsAttribute("todo")) {
            model.addAttribute("todo", new Todo());
        }
        return "index";
    }

    @PostMapping("/save")
    public String saveTodo(@Valid @ModelAttribute("todo") Todo todo,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes,
                           HttpSession session) {
        if (session.getAttribute("ownerName") == null) return "redirect:/welcome";

        if (bindingResult.hasErrors()) {
            model.addAttribute("todos", todoRepository.findAll());
            return "index";
        }
        todoRepository.save(todo);
        redirectAttributes.addFlashAttribute("message", "Thao tác thành công!");
        return "redirect:/";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes, HttpSession session) {
        if (session.getAttribute("ownerName") == null) return "redirect:/welcome";

        Optional<Todo> todoOpt = todoRepository.findById(id);
        if (todoOpt.isPresent()) {
            model.addAttribute("todo", todoOpt.get());
            model.addAttribute("todos", todoRepository.findAll());
            return "index";
        } else {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy bản ghi!");
            return "redirect:/";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteTodo(@PathVariable("id") Long id, RedirectAttributes redirectAttributes, HttpSession session) {
        if (session.getAttribute("ownerName") == null) return "redirect:/welcome";

        if (todoRepository.existsById(id)) {
            todoRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Đã xóa công việc thành công");
        } else {
            redirectAttributes.addFlashAttribute("error", " Công việc không tồn tại!");
        }
        return "redirect:/";
    }
}