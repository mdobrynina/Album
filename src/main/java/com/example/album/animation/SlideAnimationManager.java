package com.example.album.animation;

import com.example.album.model.Slide;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.control.ComboBox;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import java.util.function.Supplier;

/**
 * Handles animation selection UI as well as playing transitions for a slide.
 */
public class SlideAnimationManager {

    private final ComboBox<SlideAnimationType> animationComboBox;
    private final ImageView imageView;
    private final Supplier<Slide> currentSlideSupplier;
    private final Runnable onAnimationChanged;

    public SlideAnimationManager(ComboBox<SlideAnimationType> animationComboBox,
                                 ImageView imageView,
                                 Supplier<Slide> currentSlideSupplier,
                                 Runnable onAnimationChanged) {
        this.animationComboBox = animationComboBox;
        this.imageView = imageView;
        this.currentSlideSupplier = currentSlideSupplier;
        this.onAnimationChanged = onAnimationChanged;
    }

    public void initializeSelector() {
        if (animationComboBox == null) {
            return;
        }
        animationComboBox.getItems().setAll(SlideAnimationType.values());
        animationComboBox.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null || currentSlideSupplier == null) {
                return;
            }
            Slide currentSlide = currentSlideSupplier.get();
            if (currentSlide == null) {
                return;
            }
            currentSlide.setAnimation(newValue.getId());
            if (onAnimationChanged != null) {
                onAnimationChanged.run();
            }
        });
    }

    public void updateSelector(Slide slide) {
        if (animationComboBox == null) {
            return;
        }
        if (slide == null) {
            animationComboBox.getSelectionModel().clearSelection();
            return;
        }
        SlideAnimationType type = SlideAnimationType.fromId(slide.getAnimation());
        animationComboBox.getSelectionModel().select(type);
    }

    public void playAnimation(Slide slide) {
        if (imageView == null || slide == null) {
            return;
        }
        SlideAnimationType type = SlideAnimationType.fromId(slide.getAnimation());
        switch (type) {
            case SLIDE -> playSlideTransition(false);
            case SLIDE_FADE -> playSlideTransition(true);
            default -> playFadeTransition();
        }
    }

    private void playFadeTransition() {
        FadeTransition ft = new FadeTransition(Duration.millis(500), imageView);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    private void playSlideTransition(boolean withFade) {
        TranslateTransition translate = new TranslateTransition(Duration.millis(500), imageView);
        translate.setFromX(-60);
        translate.setToX(0);
        if (withFade) {
            FadeTransition fade = new FadeTransition(Duration.millis(500), imageView);
            fade.setFromValue(0.0);
            fade.setToValue(1.0);
            ParallelTransition parallel = new ParallelTransition(translate, fade);
            parallel.play();
        } else {
            translate.play();
        }
    }
}
