package source.application.view;

/**
 * Sự kiện hoạt ảnh có cấu trúc được sinh ra từ kết quả hành động chiến đấu,
 * phục vụ bộ phát hoạt ảnh trên giao diện (số sát thương, chữ hồi máu nổi, khiên hấp thụ, trượt và biểu tượng hiệu ứng).
 * Người phụ trách: Thành viên 1 (Data Architect & Project Coordinator)
 */
public final class AnimationEvent {

    /** Các loại sự kiện hoạt ảnh chiến đấu. */
    public enum EventType {
        /** Thông báo tên kỹ năng vừa sử dụng. */
        ACTION_NAME,
        /** Sát thương trừ vào máu (HP). */
        DAMAGE_HP,
        /** Sát thương bị khiên hấp thụ. */
        DAMAGE_SHIELD,
        /** Hồi phục máu (HP). */
        HEAL_HP,
        /** Hồi phục thể lực (STA). */
        RESTORE_STA,
        /** Đòn đánh bị trượt. */
        MISS,
        /** Đòn đánh chí mạng. */
        CRITICAL_HIT,
        /** Nhịp sát thương theo lượt (DoT). */
        EFFECT_TICK,
        /** Áp dụng hiệu ứng trạng thái mới. */
        EFFECT_APPLIED,
        /** Kháng thành công hiệu ứng trạng thái. */
        EFFECT_RESISTED,
        /** Hiệu ứng trạng thái hết hạn. */
        EFFECT_EXPIRED,
        /** Một bên bị hạ gục. */
        DEFEAT
    }

    /** Loại sự kiện hoạt ảnh. */
    private final EventType type;
    /** Tên nhân vật nguồn gây ra sự kiện. */
    private final String sourceName;
    /** Tên nhân vật mục tiêu nhận sự kiện. */
    private final String targetName;
    /** Giá trị số lượng (sát thương, hồi máu, khiên...) gắn với sự kiện. */
    private final int value;
    /** Chuỗi mô tả ngắn gọn sự kiện. */
    private final String description;
    /** Cờ đánh dấu sự kiện sát thương chí mạng. */
    private final boolean isCrit;
    /** Kiểu chuyển động hoạt ảnh đi kèm (nếu có). */
    private final MotionType motionType;

    /** Khởi tạo sự kiện hoạt ảnh không chỉ định kiểu chuyển động. */
    public AnimationEvent(
            EventType type,
            String sourceName,
            String targetName,
            int value,
            String description,
            boolean isCrit) {
        this(type, sourceName, targetName, value, description, isCrit, null);
    }

    /** Khởi tạo sự kiện hoạt ảnh đầy đủ thông tin kèm kiểu chuyển động. */
    public AnimationEvent(
            EventType type,
            String sourceName,
            String targetName,
            int value,
            String description,
            boolean isCrit,
            MotionType motionType) {
        this.type = type;
        this.sourceName = sourceName == null ? "" : sourceName;
        this.targetName = targetName == null ? "" : targetName;
        this.value = value;
        this.description = description == null ? "" : description;
        this.isCrit = isCrit;
        this.motionType = motionType;
    }

    /** Trả về loại sự kiện hoạt ảnh. */
    public EventType getType() {
        return type;
    }

    /** Trả về tên nhân vật nguồn. */
    public String getSourceName() {
        return sourceName;
    }

    /** Trả về tên nhân vật mục tiêu. */
    public String getTargetName() {
        return targetName;
    }

    /** Trả về giá trị số lượng của sự kiện. */
    public int getValue() {
        return value;
    }

    /** Trả về chuỗi mô tả sự kiện. */
    public String getDescription() {
        return description;
    }

    /** Kiểm tra xem sự kiện có phải đòn chí mạng hay không. */
    public boolean isCrit() {
        return isCrit;
    }

    /** Trả về kiểu chuyển động hoạt ảnh đi kèm. */
    public MotionType getMotionType() {
        return motionType;
    }

    @Override
    public String toString() {
        return "[" + type + "] " + sourceName + " -> " + targetName + ": " + value + " (" + description + ")";
    }
}
