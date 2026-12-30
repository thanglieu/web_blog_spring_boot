package com.example.demo.web;

import com.example.demo.article.ArticleDetail;
import com.example.demo.article.ArticleService;
import com.example.demo.article.ArticleSummary;
import com.example.demo.topic.TopicService;
import com.example.demo.topic.TopicSummary;
import com.example.demo.user.CurrentUser;
import com.example.demo.user.LoginFailure;
import com.example.demo.user.LoginResult;
import com.example.demo.user.NewUser;
import com.example.demo.user.Role;
import com.example.demo.user.UserProfile;
import com.example.demo.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** Tầng web chỉ điều phối: nhận request, gọi service của từng module, chọn view. */
@Controller
public class MainController {

    private final ArticleService articleService;
    private final UserService userService;
    private final TopicService topicService;

    public MainController(ArticleService articleService, UserService userService, TopicService topicService) {
        this.articleService = articleService;
        this.userService = userService;
        this.topicService = topicService;
    }

    // ---------- đăng nhập, đăng ký ----------

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String loginSubmit(@RequestParam String username,
                              @RequestParam String password,
                              HttpSession session,
                              Model model) {
        LoginResult result = userService.login(username, password);
        if (!result.success()) {
            model.addAttribute("loginError", result.failure() == LoginFailure.UNKNOWN_USER
                    ? "Tên đăng nhập không tồn tại"
                    : "Mật khẩu không đúng");
            return "login";
        }
        session.setAttribute(SessionKeys.CURRENT_USER, result.user());
        return result.user().isAdmin() ? "redirect:/admin" : "redirect:/";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@ModelAttribute("user") RegisterForm form,
                                 BindingResult result) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "error.user", "Mật khẩu xác nhận không khớp");
        }
        if (userService.usernameExists(form.getUsername())) {
            result.rejectValue("username", "error.user", "Username đã tồn tại");
        }
        if (result.hasErrors()) {
            return "register";
        }
        userService.create(new NewUser(form.getUsername(), form.getPassword(), form.getName(),
                form.getEmail(), form.getGender(), form.getBirth(), Role.USER));
        return "redirect:/login";
    }

    // ---------- trang chủ ----------

    @GetMapping("/")
    public String home(HttpServletRequest request,
                       HttpSession session,
                       Model model,
                       @RequestParam(defaultValue = "0") int page) {
        String form = request.getParameter("form");

        if (form == null) {
            return showAll(page, model);
        }
        switch (form) {
            case "search":
                Page<ArticleSummary> found = articleService.searchByTitle(
                        request.getParameter("keyword"), PageRequest.of(page, 10));
                model.addAttribute("posts", found.getContent());
                model.addAttribute("pageObj", found);
                return "home";
            case "logout":
                session.invalidate();
                return "redirect:/login";
            case "create":
                return "redirect:/articles/new";
            case "filter":
                return "redirect:/filter";
            case "user":
                return "redirect:/user";
            case "BXH":
                return "redirect:/users/rank";
            default:
                return showAll(page, model);
        }
    }

    private String showAll(int page, Model model) {
        Page<ArticleSummary> all = articleService.findAll(PageRequest.of(page, 10));
        model.addAttribute("posts", all.getContent());
        model.addAttribute("pageObj", all);
        return "home";
    }

    // ---------- người dùng ----------

    @GetMapping("/users/rank")
    public String userRank(Model model) {
        model.addAttribute("users", userService.ranking());
        return "users/users_list";
    }

    @GetMapping("/users/{id}")
    public String userDetail(@PathVariable Long id, Model model) {
        return showUser(id, model);
    }

    @GetMapping("/user")
    public String userPage(HttpSession session, Model model) {
        CurrentUser current = (CurrentUser) session.getAttribute(SessionKeys.CURRENT_USER);
        if (current == null) {
            return "redirect:/login";
        }
        return showUser(current.id(), model);
    }

    private String showUser(Long id, Model model) {
        UserProfile user = userService.findProfile(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("user", user);
        model.addAttribute("articles", articleService.findByAuthor(id));
        return "users/user";
    }

    // ---------- bài viết ----------

    @GetMapping("/articles/new")
    public String showCreateForm(Model model) {
        model.addAttribute("article", new ArticleForm());
        model.addAttribute("topics", topicService.findAll());
        return "articles/create";
    }

    @PostMapping("/articles")
    public String createArticle(@ModelAttribute("article") ArticleForm form, HttpSession session) {
        CurrentUser current = (CurrentUser) session.getAttribute(SessionKeys.CURRENT_USER);
        if (current == null) {
            return "redirect:/login";
        }
        articleService.create(current.id(), form.getTitle(), form.getContent(), form.getTopics());
        return "redirect:/";
    }

    @GetMapping("/articles/{id}")
    public String articleDetail(@PathVariable Long id, HttpSession session, Model model) {
        ArticleDetail article = articleService.findDetail(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bài viết với id: " + id));

        CurrentUser current = (CurrentUser) session.getAttribute(SessionKeys.CURRENT_USER);
        boolean isAuthenticated = current != null;
        boolean liked = isAuthenticated && articleService.isLikedBy(id, current.id());

        model.addAttribute("article", article);
        model.addAttribute("comments", article.comments());
        model.addAttribute("userLikedArticle", liked);
        model.addAttribute("isAuthenticated", isAuthenticated);
        return "articles/article";
    }

    @PostMapping("/articles/{id}/comments")
    public String createComment(@PathVariable Long id,
                                @RequestParam("content") String content,
                                HttpSession session) {
        CurrentUser current = (CurrentUser) session.getAttribute(SessionKeys.CURRENT_USER);
        if (current == null) {
            return "redirect:/login";
        }
        articleService.addComment(id, current.id(), content);
        return "redirect:/articles/" + id;
    }

    @PostMapping("/articles/{id}/like")
    public String likeArticle(@PathVariable Long id, HttpSession session) {
        CurrentUser current = (CurrentUser) session.getAttribute(SessionKeys.CURRENT_USER);
        if (current == null) {
            return "redirect:/login";
        }
        articleService.toggleLike(id, current.id());
        return "redirect:/articles/" + id;
    }

    // ---------- tìm kiếm, lọc ----------

    @GetMapping("/search")
    public String search(@RequestParam(value = "keyword", required = false) String keyword,
                         @RequestParam(value = "page_articles", defaultValue = "0") int pageArticles,
                         @RequestParam(value = "page_users", defaultValue = "0") int pageUsers,
                         Model model) {
        String k = keyword != null ? keyword.trim() : "";

        Page<ArticleSummary> articles;
        Page<UserProfile> users;
        if (!k.isEmpty()) {
            articles = articleService.searchByTitle(k, PageRequest.of(pageArticles, 10));
            users = userService.searchByName(k, PageRequest.of(pageUsers, 9));
        } else {
            articles = Page.empty();
            users = Page.empty();
        }
        model.addAttribute("articles", articles);
        model.addAttribute("users", users);
        model.addAttribute("keyword", k);
        return "search";
    }

    @GetMapping("/filter")
    public String filter(@RequestParam(value = "topics", required = false) List<Long> selectedTopics,
                         Model model) {
        List<TopicSummary> topics = topicService.findAll();
        List<ArticleSummary> articles = selectedTopics != null && !selectedTopics.isEmpty()
                ? articleService.findByTopicIds(selectedTopics)
                : List.of();

        model.addAttribute("topics", topics);
        model.addAttribute("articles", articles);
        model.addAttribute("selectedTopics", selectedTopics != null ? selectedTopics : List.of());
        return "filter";
    }
}
