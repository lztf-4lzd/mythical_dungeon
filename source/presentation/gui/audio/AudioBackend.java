package source.presentation.gui.audio;

interface AudioBackend {

    void playSfx(String resourcePath, float volume);

    void playBgm(String resourcePath, float volume, boolean loop);

    void stopBgm();

    void setBgmVolume(float volume);
}
