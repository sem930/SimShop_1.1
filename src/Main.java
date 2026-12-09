import model.SimShopModel;
import presenter.SimShopPresenter;
import view.SimShopFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimShopModel model = new SimShopModel();
            SimShopFrame view = new SimShopFrame();
            SimShopPresenter presenter = new SimShopPresenter(model, view);

            view.setListener(presenter);
            view.setVisible(true);
        });
    }
}
