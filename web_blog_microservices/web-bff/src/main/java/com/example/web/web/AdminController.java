package com.example.web.web;

import com.example.web.client.ArticleClient;
import com.example.web.client.TopicClient;
import com.example.web.client.UserClient;
import com.example.web.dto.CurrentUser;
import com.example.web.dto.RegisterRequest;
import com.example.web.form.RegisterForm;
import com.example.web.form.TopicForm;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/*
 * [ĐỔI so với modular] Modular không kiểm tra quyền ở đây (SecurityConfig permitAll, ai cũng vào được /admin).
 * Nay: kiểm tra phiên là admin (adminToken) và gửi token để từng service kiểm tra role ADMIN thêm một lần.
 * [GIỮ] URL và tên view.
 */
/**
 * Khu quản trị. Chỉ phiên đăng nhập của admin mới vào được; các service còn kiểm tra
 * lại role ADMIN trong token nên không thể vượt quyền bằng cách gọi thẳng API.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {
    private static final String REDIRECT_LOGIN = "redirect:/login";

    private final TopicClient topics;
    private final ArticleClient articles;
    private final UserClient users;

    public AdminController(TopicClient topics, ArticleClient articles, UserClient users) {
        this.topics = topics;
        this.articles = articles;
        this.users = users;
    }

    /** [MỚI] Trả về token nếu phiên là của admin, ngược lại null. */
    private static String adminToken(HttpSession session) {
        CurrentUser current = (CurrentUser) session.getAttribute(SessionKeys.CURRENT_USER);
        return current != null && current.isAdmin() ? (String) session.getAttribute(SessionKeys.TOKEN) : null;
    }

    @GetMapping
    public String adminHome(HttpSession session) {
        return adminToken(session) == null ? REDIRECT_LOGIN : "admin/home";
    }

    // ---------- chủ đề ----------
    @GetMapping("/topics")
    public String listTopics(HttpSession session, Model model) {
        if (adminToken(session) == null) {
            return REDIRECT_LOGIN;
        }
        model.addAttribute("topics", topics.list());
        model.addAttribute("newTopic", new TopicForm());
        return "admin/topics";
    }

    @PostMapping("/topics")
    public String addTopic(@ModelAttribute("newTopic") TopicForm form, HttpSession session) {
        String token = adminToken(session);
        if (token == null) {
            return REDIRECT_LOGIN;
        }
        topics.create(token, form.getName());
        return "redirect:/admin/topics";
    }

    @PostMapping("/topics/{id}/delete")
    public String deleteTopic(@PathVariable Long id, HttpSession session) {
        String token = adminToken(session);
        if (token == null) {
            return REDIRECT_LOGIN;
        }
        topics.delete(token, id);
        return "redirect:/admin/topics";
    }

    // ---------- bài viết ----------
    @GetMapping("/articles")
    public String listArticles(HttpSession session, Model model) {
        String token = adminToken(session);
        if (token == null) {
            return REDIRECT_LOGIN;
        }
        model.addAttribute("articles", articles.listAll(token));
        return "admin/articles";
    }

    @PostMapping("/articles/{id}/delete")
    public String deleteArticle(@PathVariable Long id, HttpSession session) {
        String token = adminToken(session);
        if (token == null) {
            return REDIRECT_LOGIN;
        }
        articles.delete(token, id);
        return "redirect:/admin/articles";
    }

    // ---------- người dùng ----------
    @GetMapping("/users")
    public String listUsers(HttpSession session, Model model) {
        String token = adminToken(session);
        if (token == null) {
            return REDIRECT_LOGIN;
        }
        model.addAttribute("users", users.listAll(token));
        return "admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, HttpSession session) {
        String token = adminToken(session);
        if (token == null) {
            return REDIRECT_LOGIN;
        }
        users.delete(token, id);
        return "redirect:/admin/users";
    }

    // ---------- quản trị viên ----------
    @GetMapping("/admins")
    public String listAdmins(HttpSession session, Model model) {
        String token = adminToken(session);
        if (token == null) {
            return REDIRECT_LOGIN;
        }
        model.addAttribute("admins", users.admins(token));
        model.addAttribute("newAdmin", new RegisterForm());
        return "admin/admins";
    }

    @PostMapping("/admins")
    public String addAdmin(@ModelAttribute("newAdmin") RegisterForm form, HttpSession session) {
        String token = adminToken(session);
        if (token == null) {
            return REDIRECT_LOGIN;
        }
        users.createAdmin(token, new RegisterRequest(form.getUsername(), form.getPassword(),
                form.getName(), form.getEmail(), null, null));
        return "redirect:/admin/admins";
    }

    @PostMapping("/admins/{id}/delete")
    public String deleteAdmin(@PathVariable Long id, HttpSession session) {
        String token = adminToken(session);
        if (token == null) {
            return REDIRECT_LOGIN;
        }
        users.delete(token, id);
        return "redirect:/admin/admins";
    }
}
