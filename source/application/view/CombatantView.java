package source.application.view;

import source.domain.entity.elemental.Elemental;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Mô hình hiển thị bất biến biểu diễn thông tin của một chiến binh (Anh hùng hoặc Quái vật) trên màn hình.
 * Người phụ trách: Thành viên 1 (Data Architect & Project Coordinator)
 */
public final class CombatantView {
    private final String name;
    private final String className;
    private final int level;
    private final Elemental element;
    private final int currentHp;
    private final int maxHp;
    private final int currentSta;
    private final int maxSta;
    private final int shield;
    private final List<EffectView> activeEffects;
    private final boolean isBoss;

    /** Khởi tạo mô hình hiển thị chiến binh với đầy đủ thông tin chỉ số và hiệu ứng. */
    public CombatantView(
            String name,
            String className,
            int level,
            Elemental element,
            int currentHp,
            int maxHp,
            int currentSta,
            int maxSta,
            int shield,
            List<EffectView> activeEffects,
            boolean isBoss) {
        this.name = name == null ? "" : name;
        this.className = className == null ? "" : className;
        this.level = Math.max(1, level);
        this.element = element == null ? Elemental.NORMAL : element;
        this.currentHp = Math.max(0, currentHp);
        this.maxHp = Math.max(1, maxHp);
        this.currentSta = Math.max(0, currentSta);
        this.maxSta = Math.max(1, maxSta);
        this.shield = Math.max(0, shield);
        this.activeEffects = activeEffects == null
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(activeEffects));
        this.isBoss = isBoss;
    }

    /** Trả về tên gốc của chiến binh. */
    public String getName() {
        return name;
    }

    /** Trả về tên lớp nhân vật hoặc định danh loại quái vật. */
    public String getClassName() {
        return className;
    }

    /** Trả về chuỗi định danh loại ổn định của chiến binh trong source.domain. */
    public String getTypeIdentifier() {
        return className;
    }

    /** Trả về cấp độ hiện tại. */
    public int getLevel() {
        return level;
    }

    /** Trả về nguyên tố của chiến binh. */
    public Elemental getElement() {
        return element;
    }

    /** Trả về lượng HP hiện tại. */
    public int getCurrentHp() {
        return currentHp;
    }

    /** Trả về lượng HP tối đa. */
    public int getMaxHp() {
        return maxHp;
    }

    /** Trả về lượng STA hiện tại. */
    public int getCurrentSta() {
        return currentSta;
    }

    /** Trả về lượng STA tối đa. */
    public int getMaxSta() {
        return maxSta;
    }

    /** Trả về giá trị khiên hiện tại. */
    public int getShield() {
        return shield;
    }

    /** Trả về danh sách các hiệu ứng trạng thái đang tác dụng. */
    public List<EffectView> getActiveEffects() {
        return activeEffects;
    }

    /** Kiểm tra xem chiến binh có phải Boss / Mini-Boss hay không. */
    public boolean isBoss() {
        return isBoss;
    }

    /** Trả về tên hiển thị của quái vật đã gắn tối đa một huy hiệu phân bậc. */
    public String getDisplayName() {
        if (name == null || name.isEmpty()) {
            return "";
        }
        String upper = name.toUpperCase();
        if (upper.contains("[MINI-BOSS]") || upper.contains("[BOSS]")) {
            return name;
        }
        return isBoss ? name + " [BOSS]" : name;
    }
}
