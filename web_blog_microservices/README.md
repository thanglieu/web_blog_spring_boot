# web_blog: bản microservices

Chuyển từ bản modular monolith. Mỗi module trở thành một ứng dụng Spring Boot riêng, có cơ sở dữ liệu riêng, giao tiếp qua HTTP và Kafka. Giao diện Thymeleaf cũ được giữ lại trong `web-bff`.

## Cách đọc chú thích trong mã

Mọi chỗ khác với bản modular đều có chú thích đứng đầu:

| Nhãn | Nghĩa |
|---|---|
| `[ĐỔI]` | Có ở bản modular nhưng đã sửa; chú thích ghi bản modular viết thế nào (ví dụ `users.adjustMark(...)`) |
| `[MỚI]` | Không có ở bản modular (outbox, client HTTP, JWT, REST controller...) |
| `[GIỮ]` | Giữ nguyên nội dung, chỉ đổi package |

Tìm nhanh: `grep -rn "\[ĐỔI\|\[MỚI" --include=*.java --include=*.properties .`

## Thành phần

| Ứng dụng | Cổng | Cơ sở dữ liệu | Việc chính |
|---|---|---|---|
| `web-bff` | 8080 | không có | Giao diện Thymeleaf, giữ session, gọi 3 service |
| `user-service` | 8081 | `user_db` | Tài khoản, đăng nhập (cấp JWT), điểm thưởng |
| `topic-service` | 8082 | `topic_db` | Chủ đề |
| `article-service` | 8083 | `article_db` | Bài viết, bình luận, lượt thích |
| Kafka | 9092 | | Sự kiện `article-liked`, `user-deleted` |

```mermaid
graph LR
  Browser --> web-bff
  web-bff -->|HTTP + JWT| user-service
  web-bff -->|HTTP + JWT| topic-service
  web-bff -->|HTTP + JWT| article-service
  article-service -->|HTTP /internal| user-service
  article-service -->|HTTP /internal| topic-service
  article-service -. article-liked .-> kafka[(Kafka)]
  kafka -. article-liked .-> user-service
  user-service -. user-deleted .-> kafka
  kafka -. user-deleted .-> article-service
```

## Từ modular sang microservices: thay đổi ở mức LLD

| Chỗ trong bản modular | Bản microservices |
|---|---|
| `ArticleService` gọi `UserService.findSummaries` | Gọi `UserDirectory` (`HttpUserDirectory`): HTTP, timeout 0,5 s/1,5 s, lỗi thì trả map rỗng và hiển thị "(không rõ)" |
| `ArticleService` gọi `TopicService.findByIds` | Tương tự với `TopicDirectory` |
| `toggleLike` sửa like và điểm trong một transaction | Chỉ lưu like và ghi `ArticleLiked` vào bảng `outbox_events` trong cùng transaction; `user-service` nhận và cộng điểm |
| `ApplicationEventPublisher` + `UserDeleted` | `UserDeleted` ghi vào outbox, gửi qua Kafka; `article-service` dọn dữ liệu |
| `CurrentUser` trong session | JWT HS256 do `user-service` ký; BFF giữ token trong session và gắn vào lời gọi cần quyền |
| Modulith và `ModularityTests` | Bỏ: ranh giới nay do tiến trình và mạng đảm bảo |
| Entity, repository, luật nghiệp vụ, template | Giữ nguyên |

### Outbox và nhận trùng

- Gửi: `OutboxWriter` ghi sự kiện cùng transaction với dữ liệu; `OutboxPublisher` (chạy mỗi giây) đẩy sang Kafka, lỗi thì thử lại, nên sự kiện có thể bị gửi trùng.
- Nhận: `ArticleLikedConsumer` lưu `eventId` đã xử lý (`processed_events`) nên nhận trùng không cộng điểm hai lần. `UserDeletedConsumer` chỉ xóa nên chạy lại vẫn an toàn.

### Bảo mật

- `/admin/**` ở mọi service yêu cầu token có role `ADMIN`. `POST /articles/**` và `GET /articles/{id}/liked` yêu cầu token hợp lệ.
- `/internal/**` (service gọi service) yêu cầu header `X-Internal-Key`.
- Các service dùng chung `JWT_SECRET` (tối thiểu 32 ký tự) và `INTERNAL_KEY`. **Phải đổi giá trị mặc định** trước khi dùng thật.

## API

| Service | Endpoint |
|---|---|
| user | `POST /auth/login`, `POST /users`, `GET /users/exists`, `GET /users/ranking`, `GET /users/search`, `GET /users/{id}`, `GET /admin/users`, `DELETE /admin/users/{id}`, `GET\|POST /admin/admins`, `GET /internal/users/summaries` |
| topic | `GET /topics`, `POST /admin/topics`, `DELETE /admin/topics/{id}`, `GET /internal/topics` |
| article | `GET /articles`, `/articles/search`, `/articles/by-topics`, `/articles/by-author/{id}`, `/articles/{id}`, `/articles/{id}/liked`; `POST /articles`, `/articles/{id}/comments`, `/articles/{id}/like`; `GET /admin/articles`, `DELETE /admin/articles/{id}` |

## Chạy

```
docker compose up --build
```

Mở http://localhost:8080. Tài khoản admin mặc định: `admin` / `admin123` (do `user-service` tạo khi khởi động lần đầu).

Chạy từng service bằng Maven: `mvn -pl user-service spring-boot:run` (cần MySQL và Kafka đang chạy, xem `application.properties`).

## Chuyển dữ liệu từ bản cũ

Tách bảng theo cơ sở dữ liệu: `users` → `user_db`; `topics` → `topic_db`; `article`, `comments`, `likes`, `article_topic` → `article_db`. Khi nhập vào `article_db`, bỏ các khóa ngoại trỏ sang `users` và `topics` (nay chỉ còn là cột id).

## Lưu ý

- Điểm tác giả sau khi thích cập nhật **sau vài giây**, không còn tức thì.
- Khi `user-service` hoặc `topic-service` không trả lời, trang vẫn hiển thị nhưng tên tác giả hoặc chủ đề có thể thiếu.
- `OutboxPublisher` giả định chạy một bản sao mỗi service; nhiều bản sao sẽ gửi trùng (phía nhận đã chịu được).
- DTO được sao chép ở từng service thay vì dùng thư viện chung; đổi hợp đồng API phải sửa cả hai phía.
