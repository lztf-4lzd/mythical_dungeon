# Epic Turn-Based RPG (Mythical Dungeon)

Tựa game nhập vai đánh theo lượt (Turn-Based RPG) phong cách pixel, phát triển bằng Java (Swing).

## Tính năng chính

- **4 lớp nhân vật**: Warrior, Mage, Paladin, Archer với chỉ số và bộ kỹ năng riêng.
- **4 hầm ngục**: Undead Crypt, Orc Stronghold, Infernal Abyss, Dark Citadel.
- **Tùy chỉnh bộ kỹ năng (Skill Loadout)**: Mang theo 3 kỹ năng thường và 1 kỹ năng Ultimate cùng đòn đánh cơ bản; hỗ trợ các hiệu ứng trạng thái (Bleed, Burn, Stun, Shield, Heal, Buff/Debuff).
- **Campfire Rest**: Nghỉ ngơi và đổi lại kỹ năng giữa hành trình trước khi đối đầu Mini-Boss và Boss.
- **Âm thanh & Cài đặt**: Tùy chỉnh riêng Master Volume, nhạc nền (BGM) và hiệu ứng (SFX).

## Cấu trúc thư mục

```text
├── source/
│   ├── app/           # Điểm khởi chạy (Main)
│   ├── domain/        # Thực thể, tính toán sát thương, chỉ số, hiệu ứng
│   ├── application/   # Luồng game, chiến đấu, dungeon, thiết lập kỹ năng
│   └── presentation/  # Giao diện đồ họa Swing & nạp tài nguyên
└── resources/assets/  # Hình ảnh, sprite nhân vật/quái vật, âm thanh
```

## Yêu cầu & Cách chạy

- **JDK 21** (hoặc JDK 17+).

Biên dịch và chạy từ thư mục gốc của dự án:

```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem -Path source -Recurse -Filter *.java).FullName
java -cp "bin;resources" source.app.Main
```
