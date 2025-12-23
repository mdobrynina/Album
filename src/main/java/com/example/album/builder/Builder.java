package com.example.album.builder;

public interface Builder {

    void setTotal(int total);
    void setCurrent(int current);
    Indicator build();
}