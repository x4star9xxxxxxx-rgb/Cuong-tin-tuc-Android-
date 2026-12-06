# Cường Tin Tức — Android MVP

Ứng dụng Android native (Kotlin + Jetpack Compose) để dựng nhanh video tin tức dọc.

## Tính năng trong bản 0.1
- Nhập tiêu đề và nội dung tóm tắt.
- Chọn một ảnh minh họa từ thư viện Android Photo Picker.
- Tự dựng video MP4 dọc 720 × 1280, 24 fps, dài khoảng 7 giây.
- Tạo lớp phủ đỏ, ngày đăng, tiêu đề và watermark “CƯỜNG TIN TỨC”.
- Lưu video vào `Movies/CuongTinTuc`.
- Logo kênh được đặt trong `app/src/main/res/drawable-nodpi/logo_cuong_tin_tuc.png`.

## Mở và tạo APK
1. Cài Android Studio bản ổn định và Android SDK Platform 35.
2. Giải nén ZIP, mở thư mục `CuongTinTucAndroid` bằng Android Studio.
3. Chờ Gradle Sync hoàn tất.
4. Chọn **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. APK debug thường nằm ở `app/build/outputs/apk/debug/app-debug.apk`.
6. Cài APK lên điện thoại Android (cho phép cài ứng dụng từ nguồn bạn chọn nếu Android hỏi).

## Lưu ý kỹ thuật
- Đây là mã nguồn MVP để mở và build trong Android Studio; môi trường tạo ZIP này không có Android SDK/Gradle cài sẵn nên chưa thể xác nhận build APK tại đây.
- Bộ dựng hiện tạo video từ một ảnh tĩnh (hoặc nền đồ họa nếu không chọn ảnh), chưa có giọng đọc TTS, nhạc nền, tự lấy tin từ Internet hay ghép nhiều ảnh/clip.
- Bộ mã hóa dùng Android MediaCodec AVC với đầu vào YUV420 planar; mức hỗ trợ có thể khác nhau giữa thiết bị. Cần kiểm thử trên máy Android mục tiêu.
- Bản tiếp theo nên bổ sung TTS tiếng Việt, nhiều ảnh theo thứ tự, hiệu ứng chuyển cảnh, nhạc nền có quyền sử dụng, mẫu chữ chạy và màn hình kiểm tra nội dung trước khi xuất.
- Người đăng cần tự kiểm chứng thông tin, ghi nguồn khi cần và chỉ dùng ảnh/video có quyền sử dụng; không tự động khẳng định tin chưa xác minh.
