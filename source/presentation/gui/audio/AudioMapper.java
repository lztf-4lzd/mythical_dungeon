package source.presentation.gui.audio;

import source.application.view.AnimationEvent;
import source.application.view.MotionType;

import java.util.List;
import java.util.Locale;

/**
 * Chuyển đổi chuỗi sự kiện hoạt ảnh chiến đấu thành các hiệu ứng âm thanh (SFX) tương ứng.
 * Đảm bảo tính nhất quán âm thanh: trượt đòn không phát tiếng trúng/chí mạng, chí mạng dùng âm riêng,
 * hấp thụ khiên/hồi máu/buff/debuff/hạ gục phát đúng âm hiệu đặc trưng.
 * Người phụ trách: Thành viên 1 (Data Architect & Project Coordinator)
 */
public final class AudioMapper {

    private AudioMapper() {}

    /**
     * Ánh xạ danh sách sự kiện hoạt ảnh sang hiệu ứng âm thanh (SFX) tương ứng.
     *
     * @param events chuỗi sự kiện hoạt ảnh sinh ra từ kết quả lượt đánh
     * @param audioService dịch vụ âm thanh nhận lệnh phát SFX
     */
    public static void playCombatEvents(List<AnimationEvent> events, AudioService audioService) {
        if (events == null || events.isEmpty() || audioService == null) {
            return;
        }

        boolean hasMiss = false;
        boolean hasCrit = false;
        boolean hasDamageHp = false;
        boolean hasDamageShield = false;
        boolean hasHeal = false;
        boolean hasBuff = false;
        boolean hasDebuff = false;
        boolean hasDefeat = false;

        MotionType resolvedMotion = null;

        for (AnimationEvent event : events) {
            if (event == null || event.getType() == null) {
                continue;
            }

            if (event.getMotionType() != null) {
                if (event.getType() == AnimationEvent.EventType.DAMAGE_HP) {
                    resolvedMotion = event.getMotionType();
                } else if (resolvedMotion == null) {
                    resolvedMotion = event.getMotionType();
                }
            }

            switch (event.getType()) {
                case MISS:
                    hasMiss = true;
                    break;
                case CRITICAL_HIT:
                    hasCrit = true;
                    break;
                case DAMAGE_HP:
                    hasDamageHp = true;
                    if (event.isCrit()) {
                        hasCrit = true;
                    }
                    break;
                case DAMAGE_SHIELD:
                    hasDamageShield = true;
                    break;
                case HEAL_HP:
                    hasHeal = true;
                    break;
                case EFFECT_APPLIED:
                    String desc = event.getDescription() != null
                            ? event.getDescription().toLowerCase(Locale.ROOT)
                            : "";
                    if (desc.contains("bleed") || desc.contains("poison")
                            || desc.contains("stun") || desc.contains("paralyze")
                            || desc.contains("frost") || desc.contains("burn")
                            || desc.contains("weaken") || desc.contains("blind")
                            || desc.contains("vulnerable")
                            || desc.contains("defense down") || desc.contains("def down")
                            || desc.contains("attack down") || desc.contains("atk down")
                            || desc.contains("speed down") || desc.contains("spd down")
                            || desc.contains("dodge down") || desc.contains("crit down")
                            || desc.contains("resistance down") || desc.contains("res down")
                            || desc.contains("instant death")) {
                        hasDebuff = true;
                    } else {
                        hasBuff = true;
                    }
                    break;
                case DEFEAT:
                    hasDefeat = true;
                    break;
                default:
                    break;
            }
        }

        // 1. Âm thanh hạ gục được ưu tiên phát khi mục tiêu bị tiêu diệt
        if (hasDefeat) {
            audioService.playSfx(SoundType.DEFEAT);
        }

        // 2. Xác định âm thanh đòn đánh: Trượt vs Chí mạng vs Trúng đòn thường vs Chặn bởi khiên
        if (hasMiss) {
            audioService.playSfx(SoundType.MISS);
        } else if (hasCrit) {
            audioService.playSfx(SoundType.CRITICAL_HIT);
        } else if (hasDamageHp) {
            audioService.playSfx(resolveHitSound(resolvedMotion));
        } else if (hasDamageShield) {
            audioService.playSfx(SoundType.SHIELD_ABSORB);
        }

        // 3. Âm thanh hồi phục và hiệu ứng trạng thái
        if (hasHeal) {
            audioService.playSfx(SoundType.HEAL);
        }
        if (hasBuff) {
            audioService.playSfx(SoundType.BUFF);
        }
        if (hasDebuff) {
            audioService.playSfx(SoundType.DEBUFF);
        }
    }

    /** Chọn hiệu ứng âm thanh trúng đòn tương ứng với kiểu chuyển động của đòn đánh. */
    private static SoundType resolveHitSound(MotionType motionType) {
        if (motionType == null) {
            return SoundType.MELEE_HIT;
        }
        switch (motionType) {
            case PROJECTILE:
                return SoundType.PROJECTILE_HIT;
            case CASTING:
                return SoundType.CASTING_HIT;
            case MELEE:
            case BUFF:
            default:
                return SoundType.MELEE_HIT;
        }
    }
}
