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

private static AssetProvider getInstance() {
    return instance;
}

public static BufferedImage getImage(String path) {
    AssetProvider provider = getInstance();
    return provider != null ? provider.getImage(path) : null;
}

public static boolean isCached(String path) {
    AssetProvider provider = getInstance();
    return provider != null && provider.isCached(path);
}

public static List<BufferedImage> loadSpriteSheet(
        String path, int frameWidth, int frameHeight) {
    AssetProvider provider = getInstance();
    return provider != null
            ? provider.loadSpriteSheet(path, frameWidth, frameHeight)
            : Collections.emptyList();
}

public static ImageIcon getScaledIcon(String path, int width, int height) {
    AssetProvider provider = getInstance();
    return provider != null ? provider.getScaledIcon(path, width, height) : null;
}

public static BufferedImage scaleNearestNeighbor(
        BufferedImage source, int targetWidth, int targetHeight) {
    AssetProvider provider = getInstance();
    return provider != null
            ? provider.scaleNearestNeighbor(source, targetWidth, targetHeight)
            : null;
}

public static BufferedImage createFallbackPlaceholder(
        int width, int height, Color color, String label) {
    AssetProvider provider = getInstance();
    return provider != null
            ? provider.createFallbackPlaceholder(width, height, color, label)
            : null;
}
