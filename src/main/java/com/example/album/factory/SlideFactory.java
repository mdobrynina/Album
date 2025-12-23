package com.example.album.factory;

import com.example.album.model.Slide;

public interface SlideFactory {
    Slide createSlide(String imagePath);
}