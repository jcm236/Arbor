package dev.jcm.arbor.overlay;

public interface OverlayHandle {
    void close();

    boolean isOpen();
}
