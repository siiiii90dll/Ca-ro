# CARO VÔ TẬN – Bộ dữ liệu nền tảng

Bộ dữ liệu gồm:
- `game_settings.json`: luật chơi, giao diện, chế độ và hiệu ứng.
- `game_config.json`: cấu hình ứng dụng, AI, Wi-Fi và lưu trữ.
- `caro_vo_tan.sqlite`: cơ sở dữ liệu SQLite trống với các bảng người chơi, trận đấu, nước đi, thống kê và tùy chọn.

## Luật thắng đã chốt
- Có ít nhất 5 quân liên tiếp theo ngang, dọc hoặc chéo.
- Hai đầu đều bị quân đối phương chặn: không thắng.
- Chỉ một đầu bị chặn: vẫn thắng.
- Không đầu nào bị chặn: thắng.

## Bàn cờ
- Bắt đầu 15 × 15.
- Cứ đủ 30 nước đi, tăng thêm 2 hàng và 2 cột.
- Giữ nguyên các quân đã đánh.

## Lưu ý
Đây là bộ dữ liệu cấu hình và cơ sở dữ liệu khởi tạo, chưa phải ứng dụng APK hoàn chỉnh.
Chế độ Wi-Fi cần được triển khai thêm phần giao tiếp mạng LAN trong mã nguồn Android.
