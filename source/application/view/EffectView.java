package source.application.view;

import source.domain.entity.effect.EffectType;
import source.domain.entity.effect.StatusEffect;

/**
 * Mô hình hiển thị bất biến biểu diễn một hiệu ứng trạng thái đang kích hoạt trên chiến binh.
 * Người phụ trách: Thành viên 1 (Data Architect & Project Coordinator)
 */
public final class EffectView {
    private final EffectType type;
    private final String name;
    private final int duration;
    private final int value;

    /** Khởi tạo mô hình hiển thị hiệu ứng trạng thái. */
    private EffectView(EffectType type, String name, int duration, int value) {
        this.type = type;
        this.name = name == null ? "" : name;
        this.duration = duration;
        this.value = value;
    }

    /** Chuyển đổi từ đối tượng {@link StatusEffect} của tầng domain sang {@link EffectView}. */
    public static EffectView fromDomain(StatusEffect effect) {
        if (effect == null) {
            return new EffectView(null, "", 0, 0);
        }
        return new EffectView(
                effect.getType(),
                effect.getName(),
                effect.getDuration(),
                effect.getValue());
    }

    /** Trả về loại hiệu ứng trạng thái. */
    public EffectType getType() {
        return type;
    }

    /** Trả về tên hiển thị của hiệu ứng. */
    public String getName() {
        return name;
    }

    /** Trả về số lượt hiệu lực còn lại. */
    public int getDuration() {
        return duration;
    }

    /** Trả về độ lớn/cường độ của hiệu ứng. */
    public int getValue() {
        return value;
    }

    @Override
    public String toString() {
        return name + " (" + duration + " turns)";
    }
}
