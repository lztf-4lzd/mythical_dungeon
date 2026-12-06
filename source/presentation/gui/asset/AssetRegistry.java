package source.presentation.gui.asset;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.List;
import javax.swing.ImageIcon;

/**
 * Thanh ghi trung tâm và mặt tiền tĩnh (static facade) giúp các thành phần giao diện truy cập {@link AssetProvider}.
 * Người phụ trách: Thành viên 4 (UI Pixel & Custom Components)
 */
public final class AssetRegistry {

    /** Thể hiện bộ cung cấp tài nguyên đang hoạt động. */
    private static volatile AssetProvider instance;

    private AssetRegistry() {}

    /**
     * Thiết lập thể hiện {@link AssetProvider} đang hoạt động (thường gọi tại Composition Root).
     *
     * @param provider bộ cung cấp tài nguyên
     */
    static void setInstance(AssetProvider provider) {
        
        instance = provider;
    }

    /**
     * Lấy thể hiện {@link AssetProvider} đang hoạt động.
     *
     * @return thể hiện {@link AssetProvider} hiện hành
     */
    private static AssetProvider getInstance() {
        return instance;
    }

    /** Tải ảnh tĩnh theo đường dẫn. */
    public static BufferedImage getImage(String path) {
        
        AssetProvider p = getInstance();
        return p != null ? p.getImage(path) : null;
    }

    /** Kiểm tra ảnh tại đường dẫn đã nằm trong bộ nhớ đệm hay chưa. */
    public static boolean isCached(String path) {
        
        AssetProvider p = getInstance();
        return p != null && p.isCached(path);
    }

    /** Tải và cắt sprite sheet ngang thành danh sách các khung hình đồng nhất. */
    public static List<BufferedImage> loadSpriteSheet(String path, int frameWidth, int frameHeight) {
        
        AssetProvider p = getInstance();
        return p != null ? p.loadSpriteSheet(path, frameWidth, frameHeight) : Collections.emptyList();
        
    }

    /** Lấy biểu tượng đã co giãn bằng thuật toán nearest-neighbor. */
    public static ImageIcon getScaledIcon(String path, int width, int height) {
        
        AssetProvider p = getInstance();
        return p != null ? p.getScaledIcon(path, width, height) : null;
    }

    /** Co giãn ảnh nguồn sang kích thước đích bằng thuật toán nearest-neighbor. */
    public static BufferedImage scaleNearestNeighbor(BufferedImage src, int targetWidth, int targetHeight) {
        
        AssetProvider p = getInstance();
        return p != null ? p.scaleNearestNeighbor(src, targetWidth, targetHeight) : null;
        
    }

    /** Tạo mới một ảnh dự phòng an toàn khi thiếu tài nguyên. */
    public static BufferedImage createFallbackPlaceholder(int width, int height, Color color, String label) {
        AssetProvider p = getInstance();
        return p != null ? p.createFallbackPlaceholder(width, height, color, label) : null;
        
    }

    /** Tra cứu siêu dữ liệu tài nguyên UI theo mã định danh. */
    public static AssetProvider.UiAsset getUiAsset(String assetId) {
        AssetProvider p = getInstance();
        return p != null ? p.getUiAsset(assetId) : null;
    }

    /** Kiểm tra mã tài nguyên UI có trong manifest hay không. */
    public static boolean hasUiAsset(String assetId) {
        AssetProvider p = getInstance();
        return p != null && p.hasUiAsset(assetId);
        
    }

    /** Lấy ảnh của tài nguyên UI theo mã định danh hoặc đường dẫn. */
    public static BufferedImage getUiImage(String assetIdOrPath) {
        AssetProvider p = getInstance();
        return p != null ? p.getUiImage(assetIdOrPath) : null;
    }

    /** Lấy ảnh theo trạng thái cụ thể của tài nguyên UI. */
    public static BufferedImage getUiImage(String assetId, String state) {

        AssetProvider p = getInstance();
        return p != null ? p.getUiImage(assetId, state) : null;
    }
}
