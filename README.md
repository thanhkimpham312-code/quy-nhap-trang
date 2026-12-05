# Quỷ Nhập Tràng — Fabric Minecraft 1.21.11 v0.5.0

Dự án độc lập với Trùng Tang.

## Chức năng

- Linh Miêu có ngoại hình mèo đen, tà khí; nhảy qua xác dân làng để gọi Quỷ Nhập Tràng.
- Quỷ giống dân làng, 4 HP, im lặng, đi chậm/hiếm khi di chuyển, sợ lửa, không đánh ai; gây Hunger I lên sinh vật sống trong bán kính 30 block; có 4 mức thối rữa.
- Đánh chết quỷ thông thường: vật chủ cũ chết, **đúng tối đa một dân làng gần nhất trong 16 block** biến thành quỷ.
- Giết quỷ bằng vũ khí khi không mang **Bùa Tách Hồn trong inventory**: **dân làng trong 48 block ghi gossip xấu về người chơi**, khiến giá giao dịch tăng; Iron Golem gần đó lập tức nhắm và tấn công người chơi. **Không dùng Bad Omen**.
- Dùng Bùa Tách Hồn nhấp chuột phải lên quỷ: quỷ dần **tan rã trong 60 tick (3 giây)**, co nhỏ và có hiệu ứng tro, sau đó biến mất. Không gây lan truyền.
- Dùng Bùa Trấn Yêu nhấp chuột phải lên Linh Miêu: Linh Miêu **siêu thoát trong 55 tick (2,75 giây)**, linh hồn bay lên, cơ thể co nhỏ và biến mất. Không tính là bị giết.
- **Hai trứng spawn riêng** có texture pixel-art 16×16 do mod cung cấp (không còn dùng template trứng vanilla).

## Kiểm tra

Minecraft Java 1.21.11 + Fabric Loader + Fabric API. JAR tải từ GitHub Actions artifact của commit v0.5.0. Không dùng source ZIP như mod.

Lệnh nhanh: `/give @s quynhaptrang:quy_nhap_trang_spawn_egg`, `/give @s quynhaptrang:linh_mieu_spawn_egg`, `/give @s quynhaptrang:bua_tach_hon`, `/give @s quynhaptrang:bua_tran_yeu`.

Thử tiếng xấu khi có dân làng và Iron Golem trong vòng 48 block, người chơi không mang bùa. Đóng/mở giao dịch để xem giá cập nhật.

**Build thành công không đồng nghĩa đã kiểm tra hành vi trực tiếp trong Minecraft.**
