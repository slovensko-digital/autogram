package digital.slovensko.autogram.ui.gui;

import digital.slovensko.autogram.core.UpdateChannel;
import digital.slovensko.autogram.core.Updater;
import digital.slovensko.autogram.util.OperatingSystem;
import javafx.application.HostServices;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.List;

import static digital.slovensko.autogram.ui.gui.TextHighlighter.code;
import static digital.slovensko.autogram.ui.gui.TextHighlighter.highlight;

public class UpdateController extends BaseController implements SuppressedFocusController {
    private final HostServices hostServices;
    // the part of the user guide about the repository Autogram is installed from
    private String guidePage;
    @FXML
    Node mainBox;
    @FXML
    TextFlow title;
    @FXML
    TextFlow textFlow;
    @FXML
    Text text;
    @FXML
    TextFlow moreInfo;
    @FXML
    Button storeButton;
    @FXML
    Button mainButton;
    @FXML
    Button closeButton;
    @FXML
    Button guideButton;
    @FXML
    Button cancelButton;

    public UpdateController(HostServices hostServices) {
        this.hostServices = hostServices;
    }

    @Override
    public void initialize() {
        highlight("Autogram").in(title);

        switch (UpdateChannel.current()) {
            // AUR helpers update the AUR packages together with the others
            case AUR -> showUpdateWithPackageManager("update.newVersion.aur.text", List.of("yay -Syu", "paru -Syu"),
                    "update.aur.help");
            // --refresh, so that dnf doesn't miss the new version in older metadata
            case COPR -> showUpdateWithPackageManager("update.newVersion.copr.text",
                    List.of("sudo dnf upgrade --refresh"), "update.copr.help");
            case DOWNLOAD -> {
                if (OperatingSystem.current() == OperatingSystem.WINDOWS) {
                    text.setText(i18n("update.newVersion.store.text"));
                    moreInfo.setManaged(true);
                    moreInfo.setVisible(true);
                    storeButton.setManaged(true);
                    storeButton.setVisible(true);
                    mainButton.setManaged(false);
                    mainButton.setVisible(false);
                }
            }
        }
    }

    /**
     * The package manager brings the new version and the user updates in the terminal or the software center, so
     * there's no primary action, only closing the window and the way to the guide
     */
    private void showUpdateWithPackageManager(String textKey, List<String> commands, String guideKey) {
        text.setText(i18n(textKey, commands.toArray()));
        commands.forEach(command -> code(command).in(textFlow));
        guidePage = i18n(guideKey);

        for (var hidden : List.of(mainButton, cancelButton)) {
            hidden.setManaged(false);
            hidden.setVisible(false);
        }
        for (var shown : List.of(closeButton, guideButton)) {
            shown.setManaged(true);
            shown.setVisible(true);
        }
    }

    public void storeAction(ActionEvent ignored) {
        hostServices.showDocument(Updater.MICROSOFT_STORE_URL);
    }

    public void downloadAction(ActionEvent ignored) {
        hostServices.showDocument(Updater.LATEST_RELEASE_URL);
    }

    public void guideAction(ActionEvent ignored) {
        GUIUtils.openDocs(hostServices, resources, guidePage);
    }

    public void onCancelButtonPressed(ActionEvent ignored) {
        GUIUtils.closeWindow(mainBox);
    }

    @Override
    public Node getNodeForLoosingFocus() {
        return mainBox;
    }
}
