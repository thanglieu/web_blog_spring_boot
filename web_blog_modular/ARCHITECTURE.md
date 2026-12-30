# Thiết kế LLD: modular monolith cho web_blog

Vẫn là một ứng dụng Spring Boot, một file JAR, một cơ sở dữ liệu MySQL. Mã chia theo nghiệp vụ và ranh giới được kiểm tra bằng Spring Modulith.

## Module và quy tắc phụ thuộc

| Module | Trách nhiệm | Được phụ thuộc vào |
|---|---|---|
| `user` | Tài khoản, đăng nhập, điểm thưởng | (không) |
| `topic` | Chủ đề | (không) |
| `article` | Bài viết, bình luận, lượt thích | `user`, `topic` |
| `web` | Controller, form, chọn view | `user`, `topic`, `article` |
| `config` | Cấu hình bảo mật | (không) |

```mermaid
graph LR
  web --> article
  web --> user
  web --> topic
  article --> user
  article --> topic
```

Quy tắc ghi trong `package-info.java` của từng module (`@ApplicationModule(allowedDependencies = ...)`).

## Mỗi module có hai phần

```
user/
├── UserService.java        ← API công khai (cửa vào duy nhất)
├── UserProfile.java        ← DTO trả ra ngoài
├── UserSummary.java
├── CurrentUser.java
├── UserDeleted.java        ← sự kiện
└── internal/               ← ẩn với module khác
    ├── User.java           ← entity JPA
    ├── UserRepository.java
    └── AdminSeeder.java
```

Module khác chỉ được import các class ở thư mục gốc của module, không được import `internal`.

## Ánh xạ sáu tiêu chí

| Tiêu chí | Trước | Sau |
|---|---|---|
| Tổ chức package | `entity`, `repository`, `service` | `user`, `topic`, `article`, `web`; bên trong mới chia `internal` |
| Truy cập | Mọi class `public` | Entity và repository nằm trong `internal`; vi phạm làm `ModularityTests` thất bại |
| Phụ thuộc | Controller gọi cả 5 service, entity trỏ lẫn nhau | `article → user, topic`, không có vòng; xóa người dùng đi qua sự kiện `UserDeleted` |
| Dữ liệu | `@ManyToOne User`, `@ManyToMany Topic` | `article` chỉ lưu `authorId`, `topicIds`; bảng `article_topic` thuộc `article` |
| Trao đổi dữ liệu | Truyền entity thẳng ra template | DTO dạng `record` (`ArticleSummary`, `UserProfile`...) |
| Giao dịch | Controller tự sửa điểm tác giả rồi `save` | `toggleLike` nằm trong một giao dịch của `article`, gọi `UserService.adjustMark` |

## Giới hạn còn lại

- Cả ba module dùng chung một cơ sở dữ liệu và một transaction manager. `toggleLike` vẫn cập nhật bảng của hai module trong cùng một giao dịch; muốn tách hẳn thì chuyển sang sự kiện bất đồng bộ.
- Các service là class cụ thể, chưa có interface riêng; `ModularityTests` chỉ kiểm tra hướng phụ thuộc và phần `internal`.
- Chưa tách thành Maven multi-module.

## Chạy kiểm tra

```
mvn test -Dtest=ModularityTests
```

Sơ đồ PlantUML sinh ra trong `target/spring-modulith-docs`.
