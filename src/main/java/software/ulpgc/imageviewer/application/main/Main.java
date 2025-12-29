package software.ulpgc.imageviewer.application.main;

import software.ulpgc.imageviewer.application.gui.Desktop;
import software.ulpgc.imageviewer.application.gui.SwingImageDisplay;
import software.ulpgc.imageviewer.application.store.FileImageStore;
import software.ulpgc.imageviewer.architecture.command.NextCommand;
import software.ulpgc.imageviewer.architecture.command.PrevCommand;
import software.ulpgc.imageviewer.architecture.command.ZoomInCommand;
import software.ulpgc.imageviewer.architecture.command.ZoomOutCommand;
import software.ulpgc.imageviewer.architecture.io.ImageProvider;
import software.ulpgc.imageviewer.architecture.io.ImageStore;
import software.ulpgc.imageviewer.architecture.presenter.ImagePresenter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class Main {
    private static File root;

    public static void main(String[] args) throws IOException {
        root = new File("images");
        ImageStore store = new FileImageStore(root);
        ImageProvider imageProvider = ImageProvider.with(store.images());
        SwingImageDisplay imageDisplay = new SwingImageDisplay();
        ImagePresenter imagePresenter = new ImagePresenter(imageDisplay);
        imagePresenter.show(imageProvider.first(Main::readImage));
        Desktop.create(imageDisplay)
                .put("prev", new PrevCommand(imagePresenter))
                .put("next", new NextCommand(imagePresenter))
                .put("zoom_in", new ZoomInCommand(imagePresenter))
                .put("zoom_out", new ZoomOutCommand(imagePresenter))
                .setVisible(true);
    }

    private static byte[] readImage(String id) {
        try {
            return Files.readAllBytes(new File(root, id).toPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
