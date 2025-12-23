package com.example.album.animation;

/**
 * Describes supported animation types for slide transitions.
 */
public enum SlideAnimationType {
    FADE("FADE", "Плавное появление"),
    SLIDE("SLIDE", "Выдвижение слева"),
    SLIDE_FADE("SLIDE_FADE", "Выдвижение + плавное появление");

    private final String id;
    private final String title;

    SlideAnimationType(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String getId() {
        return id;
    }

    @Override
    public String toString() {
        return title;
    }

    public static SlideAnimationType fromId(String id) {
        if (id != null) {
            for (SlideAnimationType type : values()) {
                if (type.id.equalsIgnoreCase(id)) {
                    return type;
                }
            }
        }
        return FADE;
    }
}
