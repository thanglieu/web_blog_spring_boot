package com.example.demo.web;

import com.example.demo.article.ArticleService;
import com.example.demo.topic.TopicService;
import com.example.demo.user.NewUser;
import com.example.demo.user.Role;
import com.example.demo.user.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final TopicService topicService;
    private final ArticleService articleService;
    private final UserService userService;

    public AdminController(TopicService topicService, ArticleService articleService, UserService userService) {
        this.topicService = topicService;
        this.articleService = articleService;
        this.userService = userService;
    }

    @GetMapping
    public String adminHome() {
        return "admin/home";
    }

    // ---------- chủ đề ----------
    @GetMapping("/topics")
    public String listTopics(Model model) {
        model.addAttribute("topics", topicService.findAll());
        model.addAttribute("newTopic", new TopicForm());
        return "admin/topics";
    }

    @PostMapping("/topics")
    public String addTopic(@ModelAttribute("newTopic") TopicForm form) {
        topicService.create(form.getName());
        return "redirect:/admin/topics";
    }

    @PostMapping("/topics/{id}/delete")
    public String deleteTopic(@PathVariable Long id) {
        topicService.deleteById(id);
        return "redirect:/admin/topics";
    }

    // ---------- bài viết ----------
    @GetMapping("/articles")
    public String listArticles(Model model) {
        model.addAttribute("articles", articleService.findAll());
        return "admin/articles";
    }

    @PostMapping("/articles/{id}/delete")
    public String deleteArticle(@PathVariable Long id) {
        articleService.delete(id);
        return "redirect:/admin/articles";
    }

    // ---------- người dùng ----------
    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return "redirect:/admin/users";
    }

    // ---------- quản trị viên ----------
    @GetMapping("/admins")
    public String listAdmins(Model model) {
        model.addAttribute("admins", userService.findAdmins());
        model.addAttribute("newAdmin", new RegisterForm());
        return "admin/admins";
    }

    @PostMapping("/admins")
    public String addAdmin(@ModelAttribute("newAdmin") RegisterForm form) {
        userService.create(new NewUser(form.getUsername(), form.getPassword(), form.getName(),
                form.getEmail(), null, null, Role.ADMIN));
        return "redirect:/admin/admins";
    }

    @PostMapping("/admins/{id}/delete")
    public String deleteAdmin(@PathVariable Long id) {
        userService.delete(id);
        return "redirect:/admin/admins";
    }
}
