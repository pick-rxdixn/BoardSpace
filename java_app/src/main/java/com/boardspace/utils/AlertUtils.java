
package com.boardspace.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public final class AlertUtils {

    private AlertUtils() {
    }

    public static void info(
            String title,
            String message
    ) {
        show(
                Alert.AlertType.INFORMATION,
                title,
                message
        );
    }

    public static void error(
            String title,
            String message
    ) {
        show(
                Alert.AlertType.ERROR,
                title,
                message
        );
    }

    public static void error(Throwable exception) {

        error(
                "Ошибка",
                exception == null
                        || exception.getMessage() == null
                        ? "Произошла неизвестная ошибка"
                        : exception.getMessage()
        );
    }

    public static void warning(
            String title,
            String message
    ) {
        show(
                Alert.AlertType.WARNING,
                title,
                message
        );
    }

    public static boolean confirm(
            String title,
            String message
    ) {

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        ButtonType yes = new ButtonType(
                "Подтвердить",
                javafx.scene.control.ButtonBar
                        .ButtonData.OK_DONE
        );

        ButtonType no = new ButtonType(
                "Отмена",
                javafx.scene.control.ButtonBar
                        .ButtonData.CANCEL_CLOSE
        );

        alert.getButtonTypes().setAll(yes, no);

        return alert.showAndWait()
                .filter(yes::equals)
                .isPresent();
    }

    private static void show(
            Alert.AlertType type,
            String title,
            String message
    ) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
