package com.boardspace.controllers;

import com.boardspace.models.Page;
import com.boardspace.views.PlaceholderView;

import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public final class NavigationController {

    private final StackPane contentArea;

    private final Map<Page, Supplier<Node>> factories =
            new EnumMap<>(Page.class);

    private Page currentPage;

    public NavigationController(
            StackPane contentArea
    ) {

        this.contentArea = contentArea;

        for (Page page : Page.values()) {

            register(
                    page,
                    () -> new PlaceholderView(page)
            );
        }
    }

    public void register(
            Page page,
            Supplier<Node> factory
    ) {

        factories.put(page, factory);
    }

    public void navigate(Page page) {

        Supplier<Node> factory =
                factories.get(page);

        if (factory == null) {

            throw new IllegalArgumentException(
                    "Неизвестный раздел: " + page
            );
        }

        Node view = factory.get();

        contentArea.getChildren().setAll(
                view
        );

        currentPage = page;
    }

    public Page getCurrentPage() {

        return currentPage;
    }

    public void refresh() {

        if (currentPage != null) {

            navigate(currentPage);
        }
    }
}
