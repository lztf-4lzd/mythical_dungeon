package source.presentation.gui.asset;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.ImageIcon;

public interface AssetProvider {

    interface UiAsset {

        boolean hasSliceInsets();

        int computeImageSliceTop(int imageWidth);

        int computeImageSliceLeft(int imageWidth);

        int computeImageSliceBottom(int imageHeight);

        int computeImageSliceRight(int imageWidth);
    }

    BufferedImage getImage(String path);

    boolean isCached(String path);

    List<BufferedImage> loadSpriteSheet(String path, int frameWidth, int frameHeight);

    ImageIcon getScaledIcon(String path, int width, int height);

    BufferedImage scaleNearestNeighbor(BufferedImage src, int targetWidth, int targetHeight);

    BufferedImage createFallbackPlaceholder(int width, int height, Color color, String label);

    UiAsset getUiAsset(String assetId);

    boolean hasUiAsset(String assetId);

    BufferedImage getUiImage(String assetIdOrPath);

    BufferedImage getUiImage(String assetId, String state);

    static void setInstance(AssetProvider provider) {
        AssetRegistry.setInstance(provider);
    }
}
