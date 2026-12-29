# VLSC Live Text Scanner & Object Detection

Ứng dụng Android tích hợp AI On-device sử dụng CameraX và Google ML Kit (Text Recognition & Object Detection) - Bài kiểm tra định kỳ & Lab Buổi 13 môn "Phát triển Ứng dụng Di động Tích hợp AI".

---

## 1. Tính năng chính

### Phần A: VLSC Live Text Scanner (CameraX + ML Kit Text Recognition - OCR)
* **Real-time OCR**: Nhận diện văn bản thời gian thực từ camera stream.
* **RecyclerView + ListAdapter + DiffUtil**: Hiển thị danh sách các dòng văn bản nhận diện được mượt mà, tối ưu hiệu năng.
* **Nút Tạm dừng / Tiếp tục**: Đóng băng danh sách và khung hình camera analyzer khi tạm dừng để tiết kiệm tài nguyên CPU/pin.
* **Nút Sao chép**: Đưa toàn bộ nội dung danh sách văn bản nhận diện được vào bộ nhớ tạm (Clipboard) của hệ thống.
* **Camera Ảo (Virtual Camera / Mode Giả Lập)**: Chế độ giả lập hình ảnh mẫu cho phép kiểm thử tính năng nhận diện OCR và Object Detection trực tiếp trên Emulator hoặc máy thật mà không cần di chuyển camera thật.
* **Runtime Permission**: Xử lý cấp quyền camera an toàn với `ActivityResultContracts.RequestPermission`, không crash khi từ chối.
* **Edge-to-Edge**: Tích hợp `enableEdgeToEdge()` và `WindowInsetsCompat`.

### Phần B: ML Kit Object Detection & Tracking
* **Định vị & Phân loại vật thể**: Phát hiện tới 5 vật thể nổi bật cùng nhãn phân loại (Fashion, Food, Home good, Place, Plant) và độ tin cậy.
* **Tracking ID**: Theo dõi vật thể liên tục giữa các khung hình trong `STREAM_MODE`.
* **Custom OverlayView**: Bounding box và nhãn được vẽ chuẩn tọa độ upright phủ lên `PreviewView` (`FILL_CENTER`).

---

## 2. Hướng dẫn cài đặt & Chạy ứng dụng

1. **Yêu cầu môi trường**:
   * Android Studio Ladybug / Koala hoặc mới hơn.
   * JDK 17.
   * Android SDK 35 (minSdk 24).
   * Thiết bị thật Android (có camera) hoặc Android Virtual Device (AVD) kích hoạt Webcam hoặc dùng tính năng **Camera Ảo** trực tiếp trên app.

2. **Các bước chạy app**:
   * Clone repository về máy:
     ```bash
     git clone <URL_PUBLIC_REPO>
     ```
   * Mở dự án trong Android Studio và Sync Gradle.
   * Kết nối thiết bị Android hoặc khởi chạy Emulator.
   * Nhấn **Run** (`Shift + F10`) để cài đặt và chạy ứng dụng.
   * Bấm nút **Cam Ảo: TẮT / BẬT** trên thanh công cụ để bật chế độ Camera Ảo và bấm **Đổi mẫu** để chuyển các ảnh mẫu kiểm thử AI.

---

## 3. Quản lý tài nguyên & Tối ưu hiệu năng

* **CameraX ImageAnalysis**: Dùng `STRATEGY_KEEP_ONLY_LATEST` để tránh ùn tắc bộ đệm khung hình.
* **Tài nguyên ImageProxy**: Bắt buộc gọi `imageProxy.close()` trong `addOnCompleteListener` để giải phóng khung hình.
* **Lifecycle Cleanup**: Trong `onDestroy()`, ứng dụng gọi `unbindAll()`, ngắt `analysisExecutor.shutdown()`, và giải phóng `recognizer.close()` / `detector.close()`.

---

## 4. Minh chứng hoạt động (Screenshots)

Các ảnh chụp giao diện hoạt động được lưu trong thư mục `screenshots/`:
* `screenshots/01_ocr_scanner.png`: Màn hình nhận diện văn bản OCR thời gian thực.
* `screenshots/02_object_detection.png`: Màn hình nhận diện và khoanh vùng vật thể.

---

## 5. Giấy phép & Tác giả
* Học viên / Sinh viên VLSC
* Đề bài: Buổi 13 - Kiểm tra định kỳ & ML Kit Object Detection
