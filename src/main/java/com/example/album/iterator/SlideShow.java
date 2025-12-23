package com.example.album.iterator;

import com.example.album.model.Slide;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SlideShow implements Aggregate {

    private List<Slide> slides = new ArrayList<>();

    public void addSlide(Slide slide) {
        if (slide != null) {
            slides.add(slide);
        }
    }

    public int size() {
        return slides.size();
    }

    public void swap(int i, int j) {
        Collections.swap(slides, i, j);
    }

    @Override
    public Iterator getIterator() {
        return new SlideIterator();
    }

    private class SlideIterator implements Iterator {

        private int index = 0;

        private boolean hasSlides() {
            return !slides.isEmpty();
        }

        @Override
        public boolean hasNext() {
            return index < slides.size() - 1;
        }

        @Override
        public Object next() {
            if (!hasSlides()) {
                return null;
            }
            if (hasNext()) {
                index++;
            }
            return slides.get(index);
        }

        @Override
        public boolean hasPrev() {
            return index > 0;
        }

        @Override
        public Object prev() {
            if (!hasSlides()) {
                return null;
            }
            if (hasPrev()) {
                index--;
            }
            return slides.get(index);
        }

        @Override
        public Object first() {
            if (!hasSlides()) {
                return null;
            }
            index = 0;
            return slides.get(index);
        }

        @Override
        public Object last() {
            if (!hasSlides()) {
                return null;
            }
            index = slides.size() - 1;
            return slides.get(index);
        }
    }
}
