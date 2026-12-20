# SimpleESP 1.1.0 (Fabric, Minecraft 1.21.11)

Mã nguồn đầy đủ của mod + các module mới. **Chưa được build/test trong môi trường mình dùng** (không tải được Minecraft ở đó),
nên bạn cần build trên máy của bạn.

## Build
1. Cần JDK 21.
2. Mở `gradle.properties`, điền 2 dòng `yarn_mappings` và `fabric_version` (lấy ở https://fabricmc.net/develop, chọn 1.21.11).
3. Chạy `./gradlew build` (Windows: `gradlew.bat build`).
4. File jar nằm ở `build/libs/SimpleESP-1.1.0.jar` (không dùng file `-sources`). Bỏ vào `mods/` cùng Fabric API.

## Dùng
- **Right Shift**: mở menu (đổi trong Controls).
- Click **trái** vào module: bật/tắt. Click **phải**: mở/đóng phần cài đặt của module đó.
- Trong cài đặt: click nút bool, kéo thanh trượt, click mode (chuột phải = lùi), click **Bind** rồi bấm phím để gán phím tắt (ESC = xóa).
- Kéo thanh tiêu đề để di chuyển bảng, lăn chuột để cuộn.

## Module mới
| Module | Nhóm | Mô tả |
|---|---|---|
| Auto Totem | Combat | Tự đưa Totem vào tay phụ. Có delay và ngưỡng máu (20 = luôn giữ totem). |
| Crystal Aura | Combat | Chuột phải đặt crystal lên obsidian/bedrock thì crystal của bạn tự nổ. Chỉ đánh crystal ở block bạn vừa bấm; có range, delay, min health. |
| Freecam | Render | Bay camera, người thật đứng yên (chặn phím di chuyển/đánh). WASD/Space/Shift, Ctrl = nhanh gấp đôi. |
| Freelook | Movement | Xoay camera tự do, hướng người/aim giữ nguyên. Dùng F5 để xem ngôi thứ ba. |
| Chunk Finder | Render | Chunk khả nghi: khung cầu vồng dưới lòng đất, mặt phẳng cầu vồng trên mặt đất, cột sáng cầu vồng lên trời, và báo chat toạ độ + độ sâu để đào xuống tìm base. |

Các ESP cũ (Chest/Shulker/Storage ESP, Tracers) giờ cũng nằm trong menu mới.
Cấu hình lưu ở `config/simpleesp.json` và `config/simpleesp_modules.json`.

## Lưu ý
- Freecam/Freelook không tự bật lại sau khi khởi động lại game.
- Auto Totem, Crystal Aura, Freecam, Chunk Finder bị nhiều server cấm; chỉ dùng nơi được phép.
- Nếu Gradle báo lỗi tên hàm/hằng số nào đó, rất có thể chỉ là khác biệt nhỏ về tên Yarn; mình đã kiểm tra các tên chính với bảng Yarn 1.21.11.

## Build bằng GitHub (không cần cài gì)
1. Điền `yarn_mappings` và `fabric_version` trong `gradle.properties` trước.
2. Tạo repo mới trên GitHub, đẩy toàn bộ thư mục này lên (kể cả `.github`).
3. Vào tab **Actions**, chờ workflow `build` chạy xong (vài phút).
4. Mở lần chạy đó, mục **Artifacts** tải `SimpleESP-jar`, giải nén ra file `.jar`.
