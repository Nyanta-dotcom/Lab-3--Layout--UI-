# LAB 3.1 – Smart Calculator (Android Native)

Ứng dụng máy tính viết bằng **Java + XML**. App thực hiện bốn phép tính cộng, trừ, nhân, chia, lưu lịch sử, xem chi tiết, dùng lại, xóa và chia sẻ kết quả.

## Video demo

[Xem video demo trên Google Drive](https://drive.google.com/file/d/1MeDWHH8vSs7Oj_QA0aN3MBx2nfp24Vz_/view?usp=sharing)

## Ảnh chụp màn hình

| Tính toán | Báo lỗi chia cho 0 | Lịch sử |
|:---:|:---:|:---:|
| <img src="screenshots/main.png" width="240" alt="Màn hình chính với kết quả và danh sách phép tính"> | <img src="screenshots/error.png" width="240" alt="Thông báo lỗi khi chia cho 0"> | <img src="screenshots/history.png" width="240" alt="Lịch sử phép tính với Custom ListView"> |

| Chi tiết | Chia sẻ | Giới thiệu |
|:---:|:---:|:---:|
| <img src="screenshots/detail.png" width="240" alt="Chi tiết một phép tính"> | <img src="screenshots/share.png" width="240" alt="Bảng chọn ứng dụng để chia sẻ kết quả"> | <img src="screenshots/about.png" width="240" alt="Màn hình About với danh sách phép toán"> |

Bố cục riêng khi xoay ngang:

<img src="screenshots/landscape.png" width="720" alt="Màn hình chính khi xoay ngang">

## Các màn hình

| Activity | Chức năng |
|---|---|
| `MainActivity` | Nhập số, tính toán, hiện danh sách kết quả |
| `HistoryActivity` | Hiện lịch sử bằng Custom ListView, xóa từng dòng hoặc xóa tất cả |
| `DetailActivity` | Xem chi tiết, dùng lại, chia sẻ, xóa một phép tính |
| `AboutActivity` | Hiện danh sách phép toán (danh sách tĩnh) và mở trang tài liệu |

Để mở `AboutActivity`, chạm vào thanh tiêu đề màu xanh ở màn hình chính.

## Giải thích ListView, Adapter và Intent

### ListView

`ListView` là thành phần giao diện hiển thị dữ liệu thành danh sách cuộn dọc. Bài này có ba danh sách:

- **Tĩnh:** nội dung cố định, khai báo trong `strings.xml` và gắn bằng `android:entries` (`activity_about.xml`).
- **Động:** mỗi phép tính hợp lệ được thêm một dòng mới (`MainActivity`).
- **Tùy chỉnh:** mỗi dòng có biểu tượng, biểu thức, kết quả và thời gian (`HistoryActivity`, `item_calculation.xml`).

### Adapter

`ListView` không tự đọc dữ liệu. `Adapter` đứng giữa, lấy từng phần tử trong danh sách dữ liệu và tạo ra một dòng giao diện tương ứng.

| Thành phần | Vai trò |
|---|---|
| `ArrayList` | Chứa dữ liệu, có thể thêm hoặc xóa phần tử |
| `ArrayAdapter` | Chuyển mỗi phần tử trong `ArrayList` thành một dòng |
| `setAdapter()` | Gắn Adapter vào `ListView` |
| `notifyDataSetChanged()` | Báo cho `ListView` vẽ lại khi dữ liệu đã thay đổi |

`CalculationAdapter` kế thừa `ArrayAdapter` và ghi đè `getView()` để tự tạo giao diện cho từng dòng:

- `LayoutInflater` biến file `item_calculation.xml` thành một `View`.
- `convertView` là dòng cũ đã cuộn khỏi màn hình. Adapter dùng lại dòng này thay vì tạo mới, nên danh sách cuộn mượt hơn.
- `ViewHolder` giữ sẵn các `View` con để không phải gọi `findViewById()` nhiều lần.

### Intent

`Intent` là lời yêu cầu thực hiện một hành động, ví dụ mở một màn hình khác.

- **Explicit Intent (tường minh):** chỉ rõ Activity cần mở. App dùng loại này để chuyển giữa các màn hình và gửi dữ liệu bằng `putExtra()`.
- **Implicit Intent (ngầm định):** chỉ nêu hành động, Android sẽ tìm ứng dụng phù hợp. App dùng `ACTION_SEND` để chia sẻ kết quả và `ACTION_VIEW` để mở trang tài liệu.

```java
// Explicit Intent: mở DetailActivity
Intent detail = new Intent(this, DetailActivity.class);
detail.putExtra("numberA", 25.0);

// Implicit Intent: chia sẻ văn bản
Intent send = new Intent(Intent.ACTION_SEND);
send.setType("text/plain");
send.putExtra(Intent.EXTRA_TEXT, "25 + 15 = 40");
startActivity(Intent.createChooser(send, "Share Result"));
```

Để nhận kết quả trả về (khi bấm Delete hoặc Reuse), màn hình gọi dùng `registerForActivityResult()` và `ActivityResultLauncher`. Màn hình được mở gọi `setResult()` rồi `finish()`.

## Chức năng mở rộng (Task 7)

1. **Lưu lịch sử lâu dài** bằng `SharedPreferences`: tắt app rồi mở lại vẫn còn lịch sử (`HistoryStore.java`).
2. **Màn hình giới thiệu** `AboutActivity`.

## Cách chạy

1. Mở thư mục dự án bằng Android Studio và chờ Gradle Sync xong.
2. Chọn máy ảo hoặc điện thoại chạy Android 7.0 (API 24) trở lên.
3. Bấm **Run**.

Chạy unit test trên Windows:

```
gradlew.bat testDebugUnitTest
```
