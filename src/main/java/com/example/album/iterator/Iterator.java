package com.example.album.iterator;

public interface Iterator {
    boolean hasNext();
    Object next();
    boolean hasPrev();
    Object prev();
    Object first();
    Object last();
}