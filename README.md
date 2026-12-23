# CARO VÔ TẬN – Android

**CHUYÊN VIÊN THỰC HIỆN – NGUYỄN TẤN SĨ**

## Nội dung
- Android native Java, không cần máy tính để chỉnh sửa nếu dùng GitHub web.
- Hai người chơi trên một điện thoại.
- Chơi với máy: Dễ / Trung bình / Khó (AI chạy offline).
- Bàn cờ 15×15, tự tăng thêm 2 hàng và 2 cột sau mỗi 30 nước đi.
- Luật thắng: từ 5 quân liên tiếp; nếu cả hai đầu bị chặn thì không tính thắng.
- Giao diện nền giấy vở, X xanh, O đỏ.
- Có khung chơi qua Wi-Fi/LAN: một máy tạo phòng, máy kia nhập địa chỉ IP để kết nối (cùng mạng Wi-Fi, không cần Internet).

## Build APK trên GitHub
Workflow `.github/workflows/main.yml` tự chạy khi push lên nhánh `main`.
Mở tab **Actions** → chọn lần chạy mới nhất → phần **Artifacts** → tải `CARO-VO-TAN-APK`.

Workflow dùng Gradle 8.7 trực tiếp, không cần file `gradlew`.

## Lưu ý
Đây là bản nền Android đầu tiên để build và thử nghiệm. Chế độ LAN cần cấp quyền mạng và hai điện thoại phải cùng Wi-Fi; một số router bật chế độ cô lập thiết bị có thể chặn kết nối.
