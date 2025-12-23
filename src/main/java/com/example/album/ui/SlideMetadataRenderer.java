package com.example.album.ui;

import com.example.album.model.Slide;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.FlowPane;

import java.util.List;

public class SlideMetadataRenderer {

    private static final String TAG_BADGE_STYLE = "-fx-background-color: #eef2f7; "
            + "-fx-text-fill: #344055; "
            + "-fx-padding: 4 10; "
            + "-fx-background-radius: 14; "
            + "-fx-border-radius: 14; "
            + "-fx-border-color: #d6dfe9;";
    private static final String TAG_BADGE_PLACEHOLDER_STYLE = "-fx-background-color: transparent; "
            + "-fx-text-fill: #9aa0ac; "
            + "-fx-border-color: #d6dfe9; "
            + "-fx-border-style: segments(4, 6); "
            + "-fx-border-radius: 14; "
            + "-fx-padding: 4 10;";
    private static final String NOTE_PLACEHOLDER_TEXT = "Заметка отсутствует";

    private final ListView<String> tagsListView;
    private final FlowPane tagsBadgePane;
    private final Label noteDisplayLabel;

    public SlideMetadataRenderer(ListView<String> tagsListView,
                                 FlowPane tagsBadgePane,
                                 Label noteDisplayLabel) {
        this.tagsListView = tagsListView;
        this.tagsBadgePane = tagsBadgePane;
        this.noteDisplayLabel = noteDisplayLabel;
    }

    public void updateTags(Slide slide) {
        updateTagList(slide);
        updateTagBadges(slide);
    }

    public void updateNote(Slide slide) {
        if (noteDisplayLabel == null) {
            return;
        }
        if (slide == null) {
            noteDisplayLabel.setText("");
            noteDisplayLabel.setManaged(false);
            noteDisplayLabel.setVisible(false);
            return;
        }
        noteDisplayLabel.setManaged(true);
        noteDisplayLabel.setVisible(true);
        String note = slide.getNote();
        if (note == null || note.isBlank()) {
            noteDisplayLabel.setText(NOTE_PLACEHOLDER_TEXT);
        } else {
            noteDisplayLabel.setText(note);
        }
    }

    private void updateTagList(Slide slide) {
        if (tagsListView == null) {
            return;
        }
        tagsListView.getSelectionModel().clearSelection();
        tagsListView.getItems().clear();
        if (slide == null) {
            return;
        }
        tagsListView.getItems().addAll(slide.getTags());
    }

    private void updateTagBadges(Slide slide) {
        if (tagsBadgePane == null) {
            return;
        }
        tagsBadgePane.getChildren().clear();
        if (slide == null) {
            tagsBadgePane.setManaged(false);
            tagsBadgePane.setVisible(false);
            return;
        }
        tagsBadgePane.setManaged(true);
        tagsBadgePane.setVisible(true);

        List<String> tags = slide.getTags();
        if (tags == null || tags.isEmpty()) {
            tagsBadgePane.getChildren().add(createTagBadgeLabel("Теги не назначены", true));
            return;
        }
        for (String tag : tags) {
            if (tag == null) {
                continue;
            }
            String normalized = tag.trim();
            if (normalized.isEmpty()) {
                continue;
            }
            tagsBadgePane.getChildren().add(createTagBadgeLabel("#" + normalized, false));
        }
        if (tagsBadgePane.getChildren().isEmpty()) {
            tagsBadgePane.getChildren().add(createTagBadgeLabel("Теги не назначены", true));
        }
    }

    private Label createTagBadgeLabel(String text, boolean placeholder) {
        Label label = new Label(text);
        label.setStyle(placeholder ? TAG_BADGE_PLACEHOLDER_STYLE : TAG_BADGE_STYLE);
        return label;
    }
}
