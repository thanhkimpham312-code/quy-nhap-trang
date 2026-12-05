# Quỷ Nhập Tràng — Minecraft Fabric 1.21.11

## v0.6.0

- Xác dân làng ở lại trên mặt đất sau khi dân làng chết.
- Dân làng còn sống trong vòng **24 block** tìm xác, đi tới và an táng trong khoảng **6 giây** khi đứng cạnh xác. Hoàn tất an táng sẽ khiến xác biến mất.
- **Linh Miêu** vẫn tìm xác, chạy tới, nhảy qua xác để biến thành **Quỷ Nhập Tràng**. Bên nào hoàn thành trước sẽ quyết định số phận xác.
- Quỷ không là mục tiêu hợp lệ của AI quái vật thuộc nhóm `MONSTER`, đồng thời miễn nhiễm sát thương do quái vật gây ra.
- Renderer Quỷ Nhập Tràng bỏ layer mũ/nghề và sử dụng texture dân làng mục rữa riêng; mắt phải hiển thị trên mặt trước.
- Dùng Bùa Tách Hồn: quỷ **giữ nguyên kích thước**, phát tro và khói ngày càng dày, trở nên vô hình ở cuối nghi thức và biến mất sau khoảng 3 giây.
- Giữ: 4 HP, không tiếng, không gây sát thương, hiếm khi di chuyển, chạy khỏi lửa, Hunger I trong vòng 30 block, 4 giai đoạn mục rữa, danh tiếng xấu khiến dân làng tăng giá và Iron Golem đuổi người chơi khi giết quỷ không mang Bùa Tách Hồn.
- Bùa Trấn Yêu tiếp tục cho Linh Miêu siêu thoát; hai trứng spawn có texture riêng.

## Thử trong game

1. Cài Java 21, Minecraft 1.21.11, Fabric Loader + Fabric API và **JAR của bản build v0.6.0**.
2. Lấy trứng: `/give @s quynhaptrang:linh_mieu_spawn_egg` và `/give @s quynhaptrang:quy_nhap_trang_spawn_egg`.
3. Spawn 3 dân làng; giết một dân làng bằng vũ khí. Theo dõi hai dân làng còn lại đi tới xác và an táng.
4. Thử lại với Linh Miêu ở gần xác; Linh Miêu có cơ hội thắng nếu nhảy qua trước khi an táng xong.
5. Spawn zombie và skeleton cạnh quỷ: chúng không được đuổi đánh quỷ.
6. Dùng Bùa Tách Hồn lên quỷ: cơ thể không co nhỏ, có tro/khói dày dần trước khi mất hẳn.

**Đã kiểm tra compile không đồng nghĩa đã kiểm thử thực tế trong game.**
