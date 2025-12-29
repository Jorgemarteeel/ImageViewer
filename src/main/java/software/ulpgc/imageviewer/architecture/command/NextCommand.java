package software.ulpgc.imageviewer.architecture.command;

import software.ulpgc.imageviewer.architecture.presenter.ImagePresenter;

public class NextCommand implements Command {
    private final ImagePresenter imagePresenter;

    public NextCommand(ImagePresenter imagePresenter) {
        this.imagePresenter = imagePresenter;
    }

    @Override
    public void execute() {
        imagePresenter.show(imagePresenter.image().next());
    }


}
