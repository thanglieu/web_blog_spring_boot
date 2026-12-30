package com.example.web.web;

import com.example.web.client.ArticleClient;
import com.example.web.client.TopicClient;
import com.example.web.client.UserClient;
import com.example.web.dto.ArticleDetail;
import com.example.web.dto.ArticleRequest;
import com.example.web.dto.ArticleSummary;
import com.example.web.dto.CurrentUser;
import com.example.web.dto.RegisterRequest;
import com.example.web.dto.TopicSummary;
import com.example.web.dto.UserProfile;
import com.example.web.form.ArticleForm;
import com.example.web.form.RegisterForm;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/*
 * [ĐỔI so với modular]
 *  - Modular: inject ArticleService, UserService, TopicService (gọi hàm trong cùng tiến trình).
 *    Nay: inject ArticleClient, UserClient, TopicClient (gọi HTTP).
 *  - Modular: session giữ CurrentUser. Nay: session giữ CurrentUser và token JWT.
 *  - Modular: "đã đăng nhập" nghĩa là session có CurrentUser. Nay các thao tác ghi kiểm tra token.
 * [GIỮ] URL, tên view, tên thuộc tính model, template Thymeleaf.
 */
/**
 * Giao diện (BFF): giữ session trình duyệt, gọi các service qua HTTP, ghép dữ liệu cho template.
 * Token JWT lấy lúc đăng nhập được lưu trong session và gắn vào các lời gọi cần quyền.
 */
@Controller
public class MainController {

    private final ArticleClient articles;
    private final UserClient users;
    private final TopicClient topics;

    public MainController(ArticleClient articles, UserClient users, TopicClient topics) {
        this.articles = articles;
        this.users = users;
        this.topics = topics;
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
        // [ĐỔI] Modular: LoginResult result = userService.login(...) (gọi hàm). Nay: POST /auth/login tới user-service.
        UserClient.LoginOutcome outcome = users.login(username, password);
        if (!outcome.success()) {
            model.addAttribute("loginError", "UNKNOWN_USER".equals(outcome.error())
                    ? "Tên đăng nhập không tồn tại"
                    : "Mật khẩu không đúng");
            return "login";
        }
        session.setAttribute(SessionKeys.CURRENT_USER, outcome.response().user());
        // [MỚI] Giữ JWT trong session để gắn vào các lời gọi cần quyền
        session.setAttribute(SessionKeys.TOKEN, outcome.response().token());
        return outcome.response().user().isAdmin() ? "redirect:/admin" : "redirect:/";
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
        if (users.usernameExists(form.getUsername())) {
            result.rejectValue("username", "error.user", "Username đã tồn tại");
        }
        if (result.hasErrors()) {
            return "register";
        }
        // [ĐỔI] Modular: userService.create(new NewUser(..., Role.USER)). Nay: POST /users, role USER do service tự gán.
        users.register(new RegisterRequest(form.getUsername(), form.getPassword(), form.getName(),
                form.getEmail(), form.getGender(), form.getBirth()));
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
                Page<ArticleSummary> found = articles.search(request.getParameter("keyword"), page, 10);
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
        Page<ArticleSummary> all = articles.list(page, 10);
        model.addAttribute("posts", all.getContent());
        model.addAttribute("pageObj", all);
        return "home";
    }

    // ---------- người dùng ----------

    @GetMapping("/users/rank")
    public String userRank(Model model) {
        model.addAttribute("users", users.ranking());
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
        UserProfile user = users.profile(id).orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("user", user);
        // [ĐỔI] Modular: articleService.findByAuthor(id). Nay: GET /articles/by-author/{id}
        model.addAttribute("articles", articles.byAuthor(id));
        return "users/user";
    }

    // ---------- bài viết ----------

    @GetMapping("/articles/new")
    public String showCreateForm(Model model) {
        model.addAttribute("article", new ArticleForm());
        model.addAttribute("topics", topics.list());
        return "articles/create";
    }

    @PostMapping("/articles")
    public String createArticle(@ModelAttribute("article") ArticleForm form, HttpSession session) {
        // [ĐỔI] Modular: lấy CurrentUser rồi articleService.create(current.id(), ...).
        // Nay: gửi token; article-service tự lấy id người đăng từ JWT nên BFF không thể giả mạo tác giả.
        String token = (String) session.getAttribute(SessionKeys.TOKEN);
        if (token == null) {
            return "redirect:/login";
        }
        articles.create(token, new ArticleRequest(form.getTitle(), form.getContent(), form.getTopics()));
        return "redirect:/";
    }

    @GetMapping("/articles/{id}")
    public String articleDetail(@PathVariable Long id, HttpSession session, Model model) {
        ArticleDetail article = articles.detail(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bài viết với id: " + id));

        String token = (String) session.getAttribute(SessionKeys.TOKEN);
        boolean isAuthenticated = token != null;
        // [ĐỔI] Modular: articleService.isLikedBy(id, current.id()). Nay: GET /articles/{id}/liked kèm token.
        boolean liked = isAuthenticated && articles.liked(token, id);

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
        String token = (String) session.getAttribute(SessionKeys.TOKEN);
        if (token == null) {
            return "redirect:/login";
        }
        articles.comment(token, id, content);
        return "redirect:/articles/" + id;
    }

    @PostMapping("/articles/{id}/like")
    public String likeArticle(@PathVariable Long id, HttpSession session) {
        String token = (String) session.getAttribute(SessionKeys.TOKEN);
        if (token == null) {
            return "redirect:/login";
        }
        // [ĐỔI] Modular: articleService.toggleLike(id, current.id()) và điểm đổi ngay. Nay: điểm tác giả đổi sau vài giây.
        articles.toggleLike(token, id);
        return "redirect:/articles/" + id;
    }

    // ---------- tìm kiếm, lọc ----------

    @GetMapping("/search")
    public String search(@RequestParam(value = "keyword", required = false) String keyword,
                         @RequestParam(value = "page_articles", defaultValue = "0") int pageArticles,
                         @RequestParam(value = "page_users", defaultValue = "0") int pageUsers,
                         Model model) {
        String k = keyword != null ? keyword.trim() : "";

        Page<ArticleSummary> foundArticles;
        Page<UserProfile> foundUsers;
        if (!k.isEmpty()) {
            foundArticles = articles.search(k, pageArticles, 10);
            // [ĐỔI] Modular: userService.searchByName(...) và articleService.searchByTitle(...) là hai lời gọi hàm.
            // Nay là hai lời gọi HTTP tới hai service khác nhau; BFF ghép kết quả cho trang tìm kiếm.
            foundUsers = users.search(k, pageUsers, 9);
        } else {
            foundArticles = Page.empty();
            foundUsers = Page.empty();
        }
        model.addAttribute("articles", foundArticles);
        model.addAttribute("users", foundUsers);
        model.addAttribute("keyword", k);
        return "search";
    }

    @GetMapping("/filter")
    public String filter(@RequestParam(value = "topics", required = false) List<Long> selectedTopics,
                         Model model) {
        List<TopicSummary> allTopics = topics.list();
        List<ArticleSummary> found = selectedTopics != null && !selectedTopics.isEmpty()
                ? articles.byTopics(selectedTopics)
                : List.of();

        model.addAttribute("topics", allTopics);
        model.addAttribute("articles", found);
        model.addAttribute("selectedTopics", selectedTopics != null ? selectedTopics : List.of());
        return "filter";
    }
}
