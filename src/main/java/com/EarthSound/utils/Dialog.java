package com.EarthSound.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * This class is used to show different Dialog popups to the user (GUI)
 */
public class Dialog {
    public static void showError(final String title, final String header, final String description) {
        showDialog(AlertType.ERROR, title, header, description);
    }

    public static void showWarning(final String title, final String header, final String description) {
        showDialog(AlertType.WARNING, title, header, description);
    }

    public static void showInformation(final String title, final String header, final String description) {
        showDialog(AlertType.INFORMATION, title, header, description);
    }

    public static boolean showConfirmation(final String title, final String header, final String description) {
        return showDialogBoolean(title, header, description);
    }

    /**
     * This dialog shows a textfield and return the text that user puts in
     * @param title title of the dialog
     * @param header the content of the dialog
     * @param description the description of the dialog
     * @return null if closed or press Cancel, otherwhise the string that user input
     */
    public static String showDialogString(final String title, final String header, final String description, final String defaultValue){
        final TextInputDialog dialog = new TextInputDialog(defaultValue);
        Tools.addCssAndIcon((Stage) dialog.getDialogPane().getScene().getWindow());
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.setContentText(description);
        final Optional<String> result = dialog.showAndWait();
        return result.orElse(null);
    }



    private static void showDialog(final AlertType type, final String title, final String header, final String description) {
        final Alert alert = new Alert(type);
        Tools.addCssAndIcon((Stage) alert.getDialogPane().getScene().getWindow());
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(description);
        alert.showAndWait();
    }

    private static boolean showDialogBoolean(final String title, final String header, final String description) {
        final Alert alert = new Alert(AlertType.CONFIRMATION);
        Tools.addCssAndIcon((Stage) alert.getDialogPane().getScene().getWindow());
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(description);
        alert.showAndWait();
        return alert.getResult().getButtonData().isDefaultButton();
    }
}
