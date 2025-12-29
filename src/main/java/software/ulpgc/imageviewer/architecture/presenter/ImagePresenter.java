package software.ulpgc.imageviewer.architecture.presenter;

import software.ulpgc.imageviewer.architecture.model.Image;
import software.ulpgc.imageviewer.architecture.view.ImageDisplay;
import software.ulpgc.imageviewer.architecture.view.ImageDisplay.Paint;

public class ImagePresenter {
    private final ImageDisplay display;
    private Image image;
    private double scale = 1.0;
    public ImagePresenter(ImageDisplay display) {
        this.display = display;

        this.display.on((ImageDisplay.Shift) offset -> {
            display.paint(
                    new Paint(image.bitmap(), offset, scale),
                    new Paint(
                            offset < 0 ? image.next().bitmap() : image.previous().bitmap(),
                            offset < 0 ? display.width() + offset : offset - display.width(),
                            scale
                    )
            );
        });

        this.display.on((ImageDisplay.Released) offset -> {
            if (Math.abs(offset) * 2 > display.width()) {
                image = offset < 0 ? image.next() : image.previous();
                scale = 1.0;
            }
            display.paint(new Paint(image.bitmap(), 0, scale));
        });

        this.display.on((ImageDisplay.Zoom) amount -> {
            if (amount < 0) zoomIn();
            else zoomOut();
        });
    }

    public void show(Image image) {
        this.image = image;
        this.scale = 1.0;
        display.paint(new Paint(image.bitmap(), 0, scale));
    }

    public void zoomIn() {
        scale = Math.min(scale + 0.1, 3.0);
        display.paint(new Paint(image.bitmap(), 0, scale));
    }

    public void zoomOut() {
        scale = Math.max(scale - 0.1, 1.0);
        display.paint(new Paint(image.bitmap(), 0, scale));
    }

    public Image image() {
        return image;
    }
}
