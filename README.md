# Quỷ Nhập Tràng — Fabric Minecraft 1.21.11

Mod kinh dị dân gian Việt Nam độc lập, **v0.2.0 (mã nguồn thử nghiệm)**.
**Không sửa repo Trùng Tang**.

## Gameplay v0.2.0

- **Quỷ Nhập Tràng: đúng 4 HP** (tức 2 tim Minecraft), **0 sát thương**. Mob vẫn có thể đuổi và lao về phía người chơi để hù dọa, nhưng không đánh gây thương tích.
- **Không ngủ**: quỷ hoạt động cả ngày lẫn đêm. Không bốc cháy chỉ vì nắng và không bị despawn tự nhiên do khoảng cách.
- **Sợ lửa**: kiểm tra lửa thường, lửa linh hồn, lửa trại, magma và dung nham trong bán kính ngang 7 block, ưu tiên chạy ngược hướng lửa; nếu bị thiêu mà chưa thấy nguồn lửa thì chạy tránh xa mục tiêu.
- **Thối rữa tăng theo thời gian**: 4 skin liên tục; cứ mỗi **5 phút thực tế khi quỷ đang hoạt động** tăng một mức. Sau **15 phút**, đạt mức mục rữa nặng nhất và **không tự chết**. Tuổi mục rữa lưu cùng thế giới, skin cập nhật cho người chơi khác qua dữ liệu đồng bộ.
- **Đánh chết bằng cách thông thường**: tất cả **dân làng còn sống trong phạm vi 16 block** quanh quỷ đều biến ngay thành Quỷ Nhập Tràng mới. Vật chủ cũ chết. Nếu không có dân làng nào chuyển hóa thành công, vật chủ cũ **hồi 4 HP** và sống lại. Do đó đánh/bắn/đốt/nổ không thể tiêu diệt dứt điểm linh hồn.
- **Bùa Tách Hồn**: cầm trên tay (chính hoặc phụ) rồi **nhấp chuột phải lên quỷ** để xóa vĩnh viễn, **không lây lan sang dân làng**. Dùng mất 1 bùa (Creative không mất). Bùa **không hoạt động khi bấm chuột phải vào không khí hoặc block**.

### Giữ từ v0.1.0

- Dân làng chết vào ban đêm (tick 13000–23000) và có mèo đen đứng trong vòng 4 block thì quỷ xuất hiện.
- Ngoại hình 64×64 dạng xác sống mặc áo liệm, trứng spawn, hiệu ứng khói/hồn.
- **Bùa Trấn Thi** bảo vệ thụ động: có trong inventory và có quỷ cách trong 12 block sẽ được Resistance II. Đây là **vật phẩm khác** với Bùa Tách Hồn.

## Chế tạo

**Bùa Tách Hồn**:

```
 S 
PBP
 S 
```

`S` = cát linh hồn (Soul Sand), `P` = giấy, `B` = xương.

**Bùa Trấn Thi**: giữ công thức gốc: `" G "`, `"LPL"`, `" G "`; G = mảnh vàng, L = lưu ly, P = giấy.

## Kiểm thử thủ công trong game

1. Cài Minecraft 1.21.11, Fabric Loader >=0.18.4, Fabric API 0.141.6+1.21.11 và Java 21.
2. Trên máy có Gradle 9.2.1: `gradle --no-daemon clean build`. Chọn JAR đã remap trong `build/libs/` (loại trừ `-dev.jar`, `-sources.jar`), chép vào `mods/`.
3. Triệu hồi quỷ: `/summon quynhaptrang:quy_nhap_trang`.
4. Cho 1 dân làng đứng cách quỷ không quá 16 block. Dùng kiếm giết quỷ: quỷ cũ chết, dân làng lập tức thành quỷ mới.
5. Thử ở nơi **không có dân làng**: giết quỷ, nó tự hồi 4 HP.
6. Nhận bùa: `/give @s quynhaptrang:bua_tach_hon`; nhấp chuột phải trực tiếp lên quỷ: quỷ biến mất, dân làng an toàn.
7. Thử lửa/lava (có thể dùng chế độ Creative), đoán đường thoát. Có thể đứng sát lửa nhưng đường thoát bị chặn; AI không tự vượt qua được tất cả địa hình.
8. Chờ 5, 10, 15 phút quỷ đang hoạt động để xem skin đổi dần. Lưu và tải lại thế giới để thử giữ mức mục rữa.

## GitHub Actions và kiểm tra bảo mật

Workflow `.github/workflows/build.yml` thực hiện kiểm tra tĩnh asset, build và kiểm tra JAR (CRC, manifest, SHA-256) và quét ClamAV bắt buộc. Chỉ đăng GitHub Release khi build/scan thành công và có tag `v*`.

## Trạng thái thực tế

- Đã tạo đủ Java/texture/JSON/recipe và script kiểm tra nội bộ.
- **Chưa thể build Gradle trong môi trường hiện tại**, vì thiếu bản cài Gradle và không truy cập được kho Maven để lấy Minecraft/Fabric. Chưa thử game Minecraft trực tiếp, **không có JAR phát hành**.
- Cần chạy GitHub Actions trong repo GitHub mới trước khi coi là bản mod hoàn chỉnh.

## v0.3.0 — Linh Miêu và Xác Dân Làng

- Dân làng chết (ngày hay đêm, bất kể nguyên nhân) sẽ để lại xác **Xác Dân Làng**.
- **Linh Miêu** là mèo đen luôn có luồng tà khí khói đen/tím bao quanh.
- Linh Miêu tự tìm xác gần đó (trong phạm vi 64 block), chạy tới và phải **nhảy qua xác** mới biến xác thành **Quỷ Nhập Tràng**.
- Quỷ vẫn chỉ có **4 HP, 0 sát thương**, sợ lửa, thối rữa dần; đánh chết thông thường sẽ nhập vào dân làng gần đó, **Bùa Tách Hồn** mới tiêu diệt hoàn toàn.
- Trong Creative: xem mục **Spawn Eggs** để lấy Trứng Linh Miêu và Trứng Quỷ Nhập Tràng.

### Kiểm thử nhanh

1. Đảm bảo Minecraft **Java 1.21.11**, Fabric Loader và Fabric API được cài, và copy bản **JAR build đã xác minh** vào thư mục `mods`. Không copy file source ZIP.
2. Dùng `/give @s quynhaptrang:linh_mieu_spawn_egg` và `/give @s minecraft:villager_spawn_egg`.
3. Tạo một dân làng, giết nó trong Creative bằng `/kill` (hoặc trong Survival bằng vũ khí): **xác** phải xuất hiện.
4. Spawn Linh Miêu cách xác vài block và quan sát tà khí, đường đi, cú nhảy qua xác và Quỷ Nhập Tràng xuất hiện.
5. Test riêng: `/summon quynhaptrang:villager_corpse`, `/summon quynhaptrang:linh_mieu`, `/summon quynhaptrang:quy_nhap_trang`.
6. Dùng `/give @s quynhaptrang:bua_tach_hon` rồi nhấp chuột phải lên quỷ để tiêu diệt dứt điểm.

**Chú ý:** Build thành công không đồng nghĩa với kiểm thử hành vi trực tiếp trong game. Xác hiển thị theo model dân làng xoay nằm ngang.
