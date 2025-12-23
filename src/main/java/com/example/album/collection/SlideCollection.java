package com.example.album.collection;

import com.example.album.model.Slide;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SlideCollection {

    private String name;
    private List<Slide> slides;

    public SlideCollection() {
        this("");
    }

    public SlideCollection(String name) {
        this.name = name;
        this.slides = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Slide> getSlides() {
        return slides;
    }

    public void setSlides(List<Slide> slides) {
        if (slides == null) {
            this.slides = new ArrayList<>();
        } else {
            this.slides = new ArrayList<>(slides);
        }
    }

    public void addSlide(Slide slide) {
        if (slide != null) {
            slides.add(slide);
        }
    }

    public boolean isEmpty() {
        return slides.isEmpty();
    }

    public List<Slide> getUnmodifiableSlides() {
        return Collections.unmodifiableList(slides);
    }
}
