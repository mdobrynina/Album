package com.example.album.collection;

import com.example.album.model.Slide;

import java.util.Collection;

public class SlideCollectionBuilder {

    private final SlideCollection collection;

    public SlideCollectionBuilder(String name) {
        this.collection = new SlideCollection(name);
    }

    public SlideCollectionBuilder addSlide(Slide slide) {
        collection.addSlide(slide);
        return this;
    }

    public SlideCollectionBuilder addSlide(String imagePath, Collection<String> tags, String note) {
        Slide slide = new Slide(imagePath);
        slide.setTags(tags);
        slide.setNote(note);
        collection.addSlide(slide);
        return this;
    }

    public SlideCollection build() {
        return collection;
    }
}
