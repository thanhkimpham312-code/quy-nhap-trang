# Quỷ Nhập Tràng — Fabric 1.21.11 (v0.4.0)

Mod kinh dị dân gian Việt Nam, repository độc lập với Trùng Tang.

## Gameplay hiện tại

- **Dân làng chết** sẽ để lại một **xác dân làng** có ngoại hình dân làng nằm ngang. **Linh Miêu** (mèo đen có tà khí) chạy tới, nhảy qua xác, xác biến thành quỷ.
- **Quỷ Nhập Tràng** có hình dạng **dân làng**, giữ nghề và kiểu dân làng từ xác khi được Linh Miêu hồi sinh. Có 4 HP (2 tim), **câm lặng hoàn toàn**, không tấn công, gần như đứng yên, chỉ thi thoảng đi rất chậm. Khi gần lửa, quỷ ưu tiên bỏ chạy.
- Mỗi **5 phút** tăng một giai đoạn thối rữa (4 ngoại hình); không tự chết vì thối rữa.
- Các sinh vật sống trong bán kính **30 block** quanh quỷ chịu **Hunger I** liên tục.
- **Giết quỷ bằng vũ khí bình thường:** quỷ cũ **chết thật**, đồng thời chọn chính xác **một dân làng sống gần nhất trong vòng 16 block** để hóa thành quỷ mới. Nếu không có dân làng, không xuất hiện quỷ mới.
- **Mang tiếng xấu:** Người chơi giết quỷ bằng vũ khí bình thường mà **không có Bùa Tách Hồn trong hành trang** sẽ nhận **Bad Omen II** trong 5 phút. Mang bùa trong hành trang ngăn hiệu ứng này, nhưng vẫn bị chuyển hồn nếu đánh chết quỷ như thường.
- **Bùa Tách Hồn:** Cầm bùa và nhấp chuột phải **trực tiếp lên quỷ** để tiêu diệt quỷ **vĩnh viễn**, không chuyển sang dân làng và không bị Bad Omen. Bùa tiêu thụ 1 chiếc, trừ Creative.
- **Bùa Trấn Yêu:** Cầm bùa và nhấp chuột phải lên Linh Miêu để xóa Linh Miêu. Linh Miêu miễn nhiễm sát thương thông thường.
- **Đã xóa Bùa Trấn Thi** hoàn toàn khỏi registry, resource, công thức và hiệu ứng Resistance cũ.

## Công thức

**Bùa Tách Hồn**: `" S " / "PBP" / " S "`; S = Soul Sand, P = giấy, B = xương.

**Bùa Trấn Yêu**: `" E " / "PBP" / " E "`; E = Emerald, P = giấy, B = xương.

## Kiểm thử

1. Cài Minecraft Java **1.21.11**, Fabric Loader và Fabric API phù hợp; chỉ dùng file JAR trong GitHub Actions Artifacts.
2. Nhận vật phẩm: `/give @s quynhaptrang:linh_mieu_spawn_egg`, `/give @s quynhaptrang:quy_nhap_trang_spawn_egg`, `/give @s quynhaptrang:bua_tach_hon`, `/give @s quynhaptrang:bua_tran_yeu`.
3. Spawn dân làng, đánh chết bằng vũ khí, tạo xác; spawn Linh Miêu cạnh xác để theo dõi nghi thức biến thành quỷ.
4. Thử giết quỷ bằng kiếm khi có đúng **hai** dân làng bên cạnh: phải chuyển **đúng một** người thành quỷ.
5. Thử giết quỷ khi không có dân làng và không có Bùa Tách Hồn: quỷ chết, người chơi nhận **Bad Omen II**.
6. Đo hiệu ứng Hunger I trong 30 block; thử Bùa Tách Hồn/Bùa Trấn Yêu bằng nhấp chuột phải.
7. Thử âm thanh, tần suất đi lại, ngoại hình villager và thối rữa theo thời gian.

**Kiểm tra GitHub Actions mới chỉ xác nhận build và tài nguyên; không thay thế kiểm thử chơi Minecraft trực tiếp.**
