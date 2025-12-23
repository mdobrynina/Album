package com.example.album.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Slide {

    private String imagePath;
    private List<String> tags;
    private String note;
    private String animation;

    public Slide() {
        this("");
    }

    public Slide(String imagePath) {
        this.imagePath = imagePath;
        this.tags = new ArrayList<>();
        this.note = "";
        this.animation = "FADE";
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public List<String> getEmotionTags() {
        return getTags();
    }

    public List<String> getTags() {
        if (tags == null) {
            tags = new ArrayList<>();
        }
        return tags;
    }

    public void setEmotionTags(List<String> tags) {
        setTags(tags);
    }

    public void setTags(Collection<String> tags) {
        this.tags = new ArrayList<>();
        if (tags == null) {
            return;
        }
        for (String tag : tags) {
            if (tag != null && !tag.isBlank()) {
                this.tags.add(tag.trim());
            }
        }
    }

    public void addTag(String tag) {
        if (tag != null && !tag.isBlank()) {
            getTags().add(tag.trim());
        }
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getAnimation() {
        return animation;
    }

    public void setAnimation(String animation) {
        this.animation = animation;
    }
}
