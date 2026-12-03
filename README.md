# Punchy Legacy (Fabric 1.16.5)

Mod client-side mô phỏng phong cách animation tay góc nhìn thứ nhất của mod **Punchy!**, dành cho Minecraft Java 1.16.5 + Fabric. Đây là bản làm lại độc lập, không phải mod chính thức của Punchy.

## Tính năng
- Đòn đấm/đập: tay thúc về phía trước, có nhịp lấy đà và thu về (dùng cho cả đánh và đào block)
- Đung đưa tay khi đi bộ, tư thế tay khi chạy nhanh
- Thở nhẹ khi đứng yên
- Tay nâng/hạ khi nhảy và rơi
- Quán tính camera: tay trễ theo khi xoay chuột
- Leo thang/dây leo, bơi, và animation lấy vật phẩm ra
- Phím `K` bật/tắt, phím `J` tải lại cấu hình (đổi được trong Controls)
- Cấu hình ở `config/punchy_legacy.json` (từng hiệu ứng nhân 0 = tắt, 1 = mặc định, 2 = gấp đôi)

## Build
Cần **JDK 17** (Gradle 7.x không chạy được trên JDK 21).

Project đã kèm Gradle wrapper (Gradle 7.4.2, tự tải lần đầu chạy):

```
./gradlew build        # Linux/macOS
gradlew.bat build      # Windows
```

Hoặc mở thư mục bằng IntelliJ IDEA rồi chạy task `build`.

### Build bằng GitHub Actions
Đẩy cả thư mục này (kể cả `.github/workflows/build.yml`) lên một repo GitHub. Mỗi lần push, GitHub tự build bằng JDK 17. Vào tab **Actions**, chọn lần chạy mới nhất, tải file `punchy-legacy` ở mục **Artifacts** (bên trong là file `.jar`). Có thể chạy tay bằng nút **Run workflow**.

File mod nằm ở `build/libs/punchy-legacy-1.0.0.jar`. Bỏ vào thư mục `mods` cùng Fabric Loader 1.16.5 và Fabric API (0.42.0+1.16 trở lên).

Chạy thử trong môi trường dev: `./gradlew runClient`.

## Giới hạn so với Punchy gốc
Punchy gốc có engine animation riêng, resource pack, model tay tuỳ chỉnh, vật phẩm 3D và nhiều mod tương thích. Bản này chỉ biến đổi pose của tay/vật phẩm vanilla bằng một mixin vào `HeldItemRenderer`, nên không có các phần đó.

## Cấu trúc
- `PunchyAnimator`: toàn bộ công thức pose (chỉnh số ở đây nếu muốn đổi cảm giác)
- `PunchyState`: theo dõi chuyển động mỗi tick, nội suy theo partial tick
- `mixin/HeldItemRendererMixin`: móc vào `renderFirstPersonItem`
- `PunchyConfig`: file cấu hình JSON
