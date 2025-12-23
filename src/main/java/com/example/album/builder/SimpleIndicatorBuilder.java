package com.example.album.builder;

import javafx.scene.text.Text;

public class SimpleIndicatorBuilder implements Builder {

    private Indicator indicator = new Indicator();

    @Override
    public void setTotal(int total) {
        Text totalText = new Text("Всего: " + total);
        totalText.setY(15);
        indicator.add(totalText);
    }

    @Override
    public void setCurrent(int current) {
        Text currentText = new Text("Текущий: " + current);
        currentText.setY(30);
        indicator.add(currentText);
    }

    @Override
    public Indicator build() {
        return indicator;
    }
}