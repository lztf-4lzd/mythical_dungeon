package source.app;

import source.presentation.gui.app.GameApp;
import source.presentation.gui.asset.AssetLoader;
import source.presentation.gui.asset.AssetProvider;

import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        AssetProvider.setInstance(createAssetProvider());
        GameApp.launch();
    }

    private static AssetProvider createAssetProvider() {
        return new AssetProvider() {
            @Override
            public BufferedImage getImage(String path) {
                return AssetLoader.getImage(path);
            }

            @Override
            public boolean isCached(String path) {
                return AssetLoader.isImageCached(path);
            }

            @Override
            public List<BufferedImage> loadSpriteSheet(String path, int frameWidth, int frameHeight) {
                return AssetLoader.loadSpriteSheet(path, frameWidth, frameHeight);
            }

            @Override
            public ImageIcon getScaledIcon(String path, int width, int height) {
                return AssetLoader.getScaledIcon(path, width, height);
            }

            @Override
            public BufferedImage scaleNearestNeighbor(BufferedImage src, int targetWidth, int targetHeight) {
                return AssetLoader.scaleNearestNeighbor(src, targetWidth, targetHeight);
            }

            @Override
            public BufferedImage createFallbackPlaceholder(int width, int height, Color color, String label) {
                return AssetLoader.createFallbackPlaceholder(width, height, color, label);
            }

            @Override
            public UiAsset getUiAsset(String assetId) {
                AssetLoader.UiAsset raw = AssetLoader.getUiAsset(assetId);
                if (raw == null) {
                    return null;
                }
                return new UiAsset() {
                    @Override
                    public boolean hasSliceInsets() {
                        return raw.hasSliceInsets();
                    }

                    @Override
                    public int computeImageSliceTop(int imageWidth) {
                        return raw.computeImageSliceTop(imageWidth);
                    }

                    @Override
                    public int computeImageSliceLeft(int imageWidth) {
                        return raw.computeImageSliceLeft(imageWidth);
                    }

                    @Override
                    public int computeImageSliceBottom(int imageHeight) {
                        return raw.computeImageSliceBottom(imageHeight);
                    }

                    @Override
                    public int computeImageSliceRight(int imageWidth) {
                        return raw.computeImageSliceRight(imageWidth);
                    }
                };
            }

            @Override
            public boolean hasUiAsset(String assetId) {
                return AssetLoader.hasUiAsset(assetId);
            }

            @Override
            public BufferedImage getUiImage(String assetIdOrPath) {
                return AssetLoader.getUiImage(assetIdOrPath);
            }

            @Override
            public BufferedImage getUiImage(String assetId, String state) {
                return AssetLoader.getUiImage(assetId, state);
            }
        };
    }
}
