#!/usr/bin/env python3
"""Static validations for 1.21.11 assets. Does NOT prove Java compiles or mod runs."""
from pathlib import Path
import json
import struct
import zlib

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/quynhaptrang"
DATA = ROOT / "src/main/resources/data/quynhaptrang/recipe"


def png_dimensions(path):
    data = path.read_bytes()
    assert data[:8] == b'\x89PNG\r\n\x1a\n', f"Not a PNG: {path}"
    assert data[12:16] == b'IHDR'
    assert data.endswith(b'\x00\x00\x00\x00IEND\xaeB`\x82'), f"Truncated PNG: {path}"
    return struct.unpack('>II', data[16:24])


def check_json(path):
    return json.loads(path.read_text(encoding="utf-8"))


for path in (ROOT / "src/main/resources").rglob("*.json"):
    check_json(path)
check_json(ROOT / "src/main/resources/pack.mcmeta")
mixins = check_json(ROOT / "src/main/resources/quynhaptrang.mixins.json")
assert "NoMonsterTargetGhostMixin" in mixins["mixins"]

for index, name in enumerate(("quy_nhap_trang.png", "quy_nhap_trang_rot1.png",
                              "quy_nhap_trang_rot2.png", "quy_nhap_trang_rot3.png")):
    dims = png_dimensions(ASSETS / "textures/entity" / name)
    assert dims == (64, 64), (name, dims)
    print("OK: rotting skin", index, name, dims)
assert png_dimensions(ASSETS / "textures/item/bua_tach_hon.png") == (16, 16)
assert png_dimensions(ASSETS / "textures/item/bua_tran_yeu.png") == (16, 16)
assert png_dimensions(ASSETS / "textures/item/quy_nhap_trang_spawn_egg.png") == (16, 16)
assert png_dimensions(ASSETS / "textures/item/linh_mieu_spawn_egg.png") == (16, 16)

for lang in ("vi_vn", "en_us"):
    entries = check_json(ASSETS / "lang" / f"{lang}.json")
    assert entries["item.quynhaptrang.bua_tach_hon"]
    assert entries["message.quynhaptrang.banished"]

for item in ("bua_tach_hon", "bua_tran_yeu", "quy_nhap_trang_spawn_egg", "linh_mieu_spawn_egg"):
    assert (ASSETS / "items" / f"{item}.json").is_file()
    assert (ASSETS / "models/item" / f"{item}.json").is_file()

recipe = check_json(DATA / "bua_tach_hon.json")
assert recipe["result"]["id"] == "quynhaptrang:bua_tach_hon"
assert all(len(row) == 3 for row in recipe["pattern"])

entity_code = (ROOT / "src/main/java/vn/truyendangian/quynhaptrang/QuyNhapTrangEntity.java").read_text()
attr_code = (ROOT / "src/main/java/vn/truyendangian/quynhaptrang/ModEntities.java").read_text()
mod_code = (ROOT / "src/main/java/vn/truyendangian/quynhaptrang/QuyNhapTrangMod.java").read_text()
assert "Attributes.MAX_HEALTH, 4.0" in attr_code
assert "Attributes.MOVEMENT_SPEED, 0.08" in attr_code
assert "setSilent(true)" in entity_code
assert "POSSESSION_RADIUS = 16.0" in entity_code
assert "HUNGER_RADIUS = 30.0" in entity_code
assert "rotAgeTicks" in entity_code and "getRotStage" in entity_code
assert "getNavigation().moveTo" in entity_code
assert "BadReputationSystem.punish" in entity_code
assert "MobEffects.BAD_OMEN" not in entity_code
assert "BANISH_PROGRESS" in entity_code and "getBanishProgress" in entity_code
assert "RELEASE_PROGRESS" in (ROOT / "src/main/java/vn/truyendangian/quynhaptrang/LinhMieuEntity.java").read_text()
assert "victim != null" in entity_code
assert "UseEntityCallback.EVENT.register" in mod_code
assert "possessed.banish(server)" in mod_code and "spiritCat.releaseSoul(server)" in mod_code
print("PASS: Asset validation + source contract checks (NOT a game/build test)")

# Linh Mieu and corpse registration contracts (static checks, not an in-game test).
m = (ROOT / "src/main/java/vn/truyendangian/quynhaptrang/ModEntities.java").read_text()
cat = (ROOT / "src/main/java/vn/truyendangian/quynhaptrang/LinhMieuEntity.java").read_text()
mod = (ROOT / "src/main/java/vn/truyendangian/quynhaptrang/QuyNhapTrangMod.java").read_text()
client = (ROOT / "src/client/java/vn/truyendangian/quynhaptrang/client/QuyNhapTrangClient.java").read_text()
assert 'LINH_MIEU' in m and 'VILLAGER_CORPSE' in m
assert 'ParticleTypes.PORTAL' in cat and 'beginLeap' in cat and 'transformCorpse' in cat
assert 'ServerLivingEntityEvents.AFTER_DEATH' in mod and 'VillagerCorpseEntity' in mod
assert 'LinhMieuRenderer::new' in client and 'VillagerCorpseRenderer::new' in client
print('PASS: Linh Mieu egg + corpse + transformation contracts')

assert 'QuyNhapTrangEntity' in (ROOT / 'src/main/java/vn/truyendangian/quynhaptrang/QuyNhapTrangMod.java').read_text()
assert 'extends Villager' in entity_code and 'setSilent(true)' in entity_code
assert 'BUA_TRAN_THI' not in mod_code
assert not (ASSETS / "items/bua_tran_thi.json").exists()
assert not (ROOT / "src/main/resources/data/quynhaptrang/recipe/bua_tran_thi.json").exists()
assert check_json(DATA / 'bua_tran_yeu.json')['result']['id'] == 'quynhaptrang:bua_tran_yeu'
print('PASS: v0.4.0 gameplay/assets contracts')

# Burial race, targeted monster immunity and no model shrinking.
corpse_code = (ROOT / "src/main/java/vn/truyendangian/quynhaptrang/VillagerCorpseEntity.java").read_text()
renderer_code = (ROOT / "src/client/java/vn/truyendangian/quynhaptrang/client/QuyNhapTrangRenderer.java").read_text()
assert "BURIAL_REQUIRED_TICKS" in corpse_code and "getNavigation().moveTo" in corpse_code
assert "discard()" in corpse_code
assert "this.layers.clear()" in renderer_code
assert "stack.scale(" not in renderer_code
assert "boolean hurtServer" in entity_code
assert "MobCategory.MONSTER" in entity_code
assert "setInvisible(true)" in entity_code
print("PASS: burial, model and monster immunity static contracts")
