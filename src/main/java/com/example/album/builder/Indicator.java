package com.example.album.builder;

import javafx.scene.layout.Pane;
import javafx.scene.text.Text;

public class Indicator {

    private Pane pane = new Pane();

    public void add(Text text) {
        pane.getChildren().add(text);
    }

    public Pane getPane() {
        return pane;
    }
}