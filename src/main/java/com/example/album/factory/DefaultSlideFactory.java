package com.example.album.factory;

import com.example.album.model.Slide;

public class DefaultSlideFactory implements SlideFactory {

    @Override
    public Slide createSlide(String imagePath) {
        Slide slide = new Slide(imagePath);
        slide.addTag("neutral");
        slide.setNote("");
        slide.setAnimation("FADE");
        return slide;
    }
}
