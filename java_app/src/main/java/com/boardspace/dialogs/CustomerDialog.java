
package com.boardspace.dialogs;

import com.boardspace.models.Customer;
import com.boardspace.utils.AlertUtils;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

public final class CustomerDialog
        extends Dialog<Map<String, Object>> {

    private final TextField fullName = new TextField();
    private final TextField phone = new TextField();
    private final TextField email = new TextField();

    private Map<String, Object> result;

    public CustomerDialog(Customer customer) {

        boolean editing = customer != null;

        setTitle(editing
                ? "Редактирование клиента"
                : "Добавление клиента");

        setHeaderText(editing
                ? "Изменение данных клиента"
                : "Регистрация нового клиента");

        ButtonType save = new ButtonType(
                "Сохранить",
                ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancel = new ButtonType(
                "Отмена",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );

        getDialogPane().getButtonTypes()
                .addAll(save, cancel);

        fullName.setPromptText("Фамилия Имя Отчество");
        phone.setPromptText("+79991234567");
        email.setPromptText("example@mail.ru");

        if (editing) {

            fullName.setText(customer.fullName());
            phone.setText(customer.phone());

            email.setText(
                    customer.email() == null
                            ? ""
                            : customer.email()
            );
        }

        Label required = new Label(
                "* Обязательные поля"
        );

        required.setStyle(
                "-fx-text-fill: #64748B;"
        );

        VBox content = new VBox(
                10,
                new Label("ФИО *"),
                fullName,
                new Label("Телефон *"),
                phone,
                new Label("Электронная почта"),
                email,
                required
        );

        content.setPadding(new Insets(16));

        getDialogPane().setContent(content);
        getDialogPane().setPrefWidth(450);

        getDialogPane().lookupButton(save)
                .addEventFilter(
                        javafx.event.ActionEvent.ACTION,
                        event -> {

                            try {

                                result = collectData();

                            } catch (IllegalArgumentException ex) {

                                event.consume();

                                AlertUtils.warning(
                                        "Проверьте данные",
                                        ex.getMessage()
                                );
                            }
                        }
                );

        setResultConverter(button ->
                button == save ? result : null
        );
    }

    private Map<String, Object> collectData() {

        String name = fullName.getText().trim();

        String normalizedPhone = phone.getText()
                .trim()
                .replaceAll("[\\s()\\-]", "");

        String emailValue = email.getText().trim();

        if (name.isEmpty() || name.length() > 150) {

            throw new IllegalArgumentException(
                    "ФИО должно содержать от 1 до 150 символов"
            );
        }

        if (!normalizedPhone.matches("\\+[0-9]{10,15}")) {

            throw new IllegalArgumentException(
                    "Введите телефон в международном формате: +79991234567"
            );
        }

        if (!emailValue.isEmpty()) {

            if (emailValue.length() > 254
                    || !emailValue.matches(
                            "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
                    )) {

                throw new IllegalArgumentException(
                        "Введите корректный адрес электронной почты"
                );
            }
        }

        Map<String, Object> data = new HashMap<>();

        data.put("full_name", name);
        data.put("phone", normalizedPhone);

        data.put(
                "email",
                emailValue.isEmpty() ? null : emailValue
        );

        return data;
    }
}
