package com.example.album;

import com.example.album.animation.SlideAnimationManager;
import com.example.album.animation.SlideAnimationType;
import com.example.album.builder.Builder;
import com.example.album.builder.Indicator;
import com.example.album.builder.SimpleIndicatorBuilder;
import com.example.album.collection.SlideCollection;
import com.example.album.collection.SlideCollectionBuilder;
import com.example.album.collection.SlideCollectionRepository;
import com.example.album.factory.DefaultSlideFactory;
import com.example.album.factory.SlideFactory;
import com.example.album.iterator.Iterator;
import com.example.album.iterator.SlideShow;
import com.example.album.model.Slide;
import com.example.album.storage.SlideStorageService;
import com.example.album.ui.SlideMetadataRenderer;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HelloController {

    private static final Path DEFAULT_COLLECTIONS_FILE = Path.of("src", "main", "resources", "config.json");
    private static final Path COLLECTIONS_DIRECTORY = Path.of("src", "main", "resources", "collections");
    private static final Path SLIDES_DIRECTORY = Path.of("src", "main", "resources", "slides");
    private static final DateTimeFormatter COLLECTION_FILE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static final Duration SLIDESHOW_PLAYBACK_INTERVAL = Duration.seconds(3);

    @FXML
    private ImageView imageView;

    @FXML
    private Label noteDisplayLabel;
    
    @FXML
    private FlowPane tagsBadgePane;

    @FXML
    private Button btnPrev;

    @FXML
    private Button btnNext;

    @FXML
    private Button btnPlay;

    @FXML
    private Button btnPause;

    @FXML
    private VBox indicatorBox;

    @FXML
    private TextArea noteArea;

    @FXML
    private TextField tagsField;

    @FXML
    private ListView<String> tagsListView;

    @FXML
    private Button btnSaveCollection;

    @FXML
    private Button btnLoadCollection;

    @FXML
    private Button btnAddTag;

    @FXML
    private Button btnAddNote;

    @FXML
    private Button btnRemoveTag;

    @FXML
    private Button btnDeleteNote;

    @FXML
    private ComboBox<SlideAnimationType> animationComboBox;

    @FXML
    private Button btnAddSlide;

    @FXML
    private Button btnRemoveSlide;

    private SlideShow slideShow;
    private Iterator iterator;
    private Slide currentSlide;
    private int currentIndex = 1;

    private final SlideCollectionRepository collectionRepository = new SlideCollectionRepository();
    private final SlideFactory slideFactory = new DefaultSlideFactory();
    private List<SlideCollection> collections = new ArrayList<>();
    private Path collectionsFile = DEFAULT_COLLECTIONS_FILE;
    private Path selectedSaveDirectory = COLLECTIONS_DIRECTORY;

    private MediaPlayer mediaPlayer;
    private Timeline slidePlaybackTimeline;
    private final SlideStorageService slideStorageService = new SlideStorageService(SLIDES_DIRECTORY);
    private SlideMetadataRenderer metadataRenderer;
    private SlideAnimationManager slideAnimationManager;

    public void initialize() {
        if (tagsListView != null) {
            tagsListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        }
        metadataRenderer = new SlideMetadataRenderer(tagsListView, tagsBadgePane, noteDisplayLabel);
        slideAnimationManager = new SlideAnimationManager(
                animationComboBox,
                imageView,
                () -> currentSlide,
                this::persistCollections);
        slideAnimationManager.initializeSelector();
        setupSlidePlaybackTimeline();
        selectedSaveDirectory = ensureCollectionsDirectoryExists();
        loadCollections();
        refreshSlides();
        wireActions();
        startBackgroundMusic();
    }

    private void setupSlidePlaybackTimeline() {
        slidePlaybackTimeline = new Timeline(
                new KeyFrame(SLIDESHOW_PLAYBACK_INTERVAL, e -> advanceToNextSlide(true)));
        slidePlaybackTimeline.setCycleCount(Timeline.INDEFINITE);
    }

    private void showSlide(Slide slide) {
        if (slide == null) {
            return;
        }

        Image image = loadSlideImage(slide);
        if (image == null) {
            System.out.println("НЕ НАЙДЕН РЕСУРС: " + slide.getImagePath());
            return;
        }

        imageView.setImage(image);

        if (metadataRenderer != null) {
            metadataRenderer.updateTags(slide);
            metadataRenderer.updateNote(slide);
        }
        setInputState(true);

        noteArea.setText(slide.getNote());
        tagsField.clear();

        if (slideAnimationManager != null) {
            slideAnimationManager.updateSelector(slide);
            slideAnimationManager.playAnimation(slide);
        }
    }

    private Image loadSlideImage(Slide slide) {
        if (slide == null) {
            return null;
        }
        String imagePath = slide.getImagePath();
        if (imagePath == null || imagePath.isBlank()) {
            return null;
        }
        Image image = loadImageFromResources(imagePath);
        if (image != null) {
            return image;
        }
        if (imagePath.startsWith("http://") || imagePath.startsWith("https://") || imagePath.startsWith("file:")) {
            try {
                return new Image(imagePath);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
        Path fsPath = Path.of(imagePath);
        if (Files.exists(fsPath)) {
            return new Image(fsPath.toUri().toString());
        }
        return null;
    }

    private Image loadImageFromResources(String imagePath) {
        var stream = getClass().getResourceAsStream(imagePath);
        if (stream != null) {
            return new Image(stream);
        }
        if (imagePath != null && imagePath.startsWith("/slides/")) {
            String fileName = imagePath.substring("/slides/".length());
            Path localPath = SLIDES_DIRECTORY.resolve(fileName);
            if (Files.exists(localPath)) {
                return new Image(localPath.toUri().toString());
            }
        }
        return null;
    }

    private void wireActions() {
        btnNext.setOnAction(e -> navigateNext());
        btnPrev.setOnAction(e -> navigatePrev());
        btnSaveCollection.setOnAction(e -> saveCollectionSnapshot());
        btnLoadCollection.setOnAction(e -> chooseCollectionFile());
        btnAddTag.setOnAction(e -> addTagFromInput());
        btnAddNote.setOnAction(e -> addNoteFromInput());
        if (btnRemoveTag != null) {
            btnRemoveTag.setOnAction(e -> removeSelectedTags());
        }
        if (btnDeleteNote != null) {
            btnDeleteNote.setOnAction(e -> deleteNote());
        }
        if (btnAddSlide != null) {
            btnAddSlide.setOnAction(e -> addSlideFromDisk());
        }
        if (btnRemoveSlide != null) {
            btnRemoveSlide.setOnAction(e -> removeCurrentSlideFromCollections());
        }
        if (btnPlay != null) {
            btnPlay.setOnAction(e -> startSlidePlayback());
        }
        if (btnPause != null) {
            btnPause.setOnAction(e -> pauseSlidePlayback());
        }
    }

    private void navigateNext() {
        advanceToNextSlide(false);
    }

    private void advanceToNextSlide(boolean wrapAround) {
        if (iterator == null || slideShow == null || slideShow.size() == 0) {
            return;
        }
        Slide slide;
        if (iterator.hasNext()) {
            slide = (Slide) iterator.next();
            if (currentIndex < slideShow.size()) {
                currentIndex++;
            }
        } else if (wrapAround) {
            slide = (Slide) iterator.first();
            currentIndex = 1;
        } else {
            return;
        }
        displaySlide(slide);
    }

    private void navigatePrev() {
        if (iterator == null) {
            return;
        }
        Slide slide = (Slide) iterator.prev();
        if (slide != null) {
            if (currentIndex > 1) {
                currentIndex--;
            }
            displaySlide(slide);
        }
    }

    private void displaySlide(Slide slide) {
        if (slide == null) {
            return;
        }
        currentSlide = slide;
        showSlide(slide);
        updateIndicator();
        updateNavigationButtons();
    }

    private void addTagFromInput() {
        if (currentSlide == null) {
            return;
        }
        String input = tagsField.getText();
        if (input == null || input.isBlank()) {
            return;
        }
        currentSlide.addTag(input.trim());
        tagsField.clear();
        if (metadataRenderer != null) {
            metadataRenderer.updateTags(currentSlide);
        }
        persistCollections();
    }

    private void addNoteFromInput() {
        if (currentSlide == null) {
            return;
        }
        String text = noteArea.getText();
        currentSlide.setNote(text != null ? text : "");
        if (metadataRenderer != null) {
            metadataRenderer.updateNote(currentSlide);
        }
        persistCollections();
    }

    private void removeSelectedTags() {
        if (currentSlide == null || tagsListView == null) {
            return;
        }
        List<String> selected = new ArrayList<>(tagsListView.getSelectionModel().getSelectedItems());
        if (selected.isEmpty()) {
            return;
        }
        currentSlide.getTags().removeAll(selected);
        tagsListView.getSelectionModel().clearSelection();
        if (metadataRenderer != null) {
            metadataRenderer.updateTags(currentSlide);
        }
        persistCollections();
    }

    private void deleteNote() {
        if (currentSlide == null) {
            return;
        }
        currentSlide.setNote("");
        if (noteArea != null) {
            noteArea.clear();
        }
        if (metadataRenderer != null) {
            metadataRenderer.updateNote(currentSlide);
        }
        persistCollections();
    }

    private void addSlideFromDisk() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Добавление слайда");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Изображения", "*.jpg", "*.jpeg", "*.png", "*.bmp", "*.gif"));
        File initialDir = getInitialSlidesDirectory();
        if (initialDir != null && initialDir.exists()) {
            fileChooser.setInitialDirectory(initialDir);
        }
        Window window = getWindow();
        List<File> files = fileChooser.showOpenMultipleDialog(window);
        if (files == null || files.isEmpty()) {
            return;
        }
        SlideCollection target = determineTargetCollectionForEdit();
        boolean added = false;
        for (File file : files) {
            if (file == null || !file.exists()) {
                continue;
            }
            String resourcePath = slideStorageService.storeSlideImage(file);
            if (resourcePath == null) {
                continue;
            }
            Slide slide = slideFactory.createSlide(resourcePath);
            target.addSlide(slide);
            added = true;
        }
        if (added) {
            persistCollections();
            refreshSlides();
        }
    }

    private void removeCurrentSlideFromCollections() {
        if (currentSlide == null || collections == null || collections.isEmpty()) {
            return;
        }
        boolean removed = false;
        for (SlideCollection collection : collections) {
            if (collection.getSlides().remove(currentSlide)) {
                removed = true;
                break;
            }
        }
        if (removed) {
            persistCollections();
            refreshSlides();
        }
    }

    private SlideCollection determineTargetCollectionForEdit() {
        SlideCollection target = findCollectionContainingSlide(currentSlide);
        if (target != null) {
            return target;
        }
        if (collections == null) {
            collections = new ArrayList<>();
        }
        if (collections.isEmpty()) {
            SlideCollection collection = new SlideCollection("Новая коллекция");
            collections.add(collection);
            return collection;
        }
        return collections.get(0);
    }

    private SlideCollection findCollectionContainingSlide(Slide slide) {
        if (collections == null || slide == null) {
            return null;
        }
        for (SlideCollection collection : collections) {
            if (collection.getSlides().contains(slide)) {
                return collection;
            }
        }
        return null;
    }

    // ===== Builder: индикатор =====
    private void updateIndicator() {
        if (indicatorBox == null) {
            return;
        }

        Builder builder = new SimpleIndicatorBuilder();
        builder.setCurrent(currentIndex);
        builder.setTotal(slideShow != null ? slideShow.size() : 0);

        Indicator indicator = builder.build();
        indicatorBox.getChildren().setAll(indicator.getPane());
    }

    private boolean hasSlides() {
        return slideShow != null && slideShow.size() > 0;
    }

    private void updateNavigationButtons() {
        boolean hasSlides = hasSlides();
        btnPrev.setDisable(!hasSlides || currentIndex <= 1);
        btnNext.setDisable(!hasSlides || currentIndex >= slideShow.size());
    }

    private void startSlidePlayback() {
        if (!hasSlides()) {
            return;
        }
        if (slidePlaybackTimeline == null) {
            setupSlidePlaybackTimeline();
        }
        slidePlaybackTimeline.play();
        updatePlaybackButtons();
    }

    private void pauseSlidePlayback() {
        if (slidePlaybackTimeline == null) {
            return;
        }
        slidePlaybackTimeline.pause();
        updatePlaybackButtons();
    }

    private void stopSlidePlayback() {
        if (slidePlaybackTimeline != null) {
            slidePlaybackTimeline.stop();
        }
        updatePlaybackButtons();
    }

    private void updatePlaybackButtons() {
        boolean slidesAvailable = hasSlides();
        boolean playing = slidePlaybackTimeline != null
                && slidePlaybackTimeline.getStatus() == Animation.Status.RUNNING;
        if (btnPlay != null) {
            btnPlay.setDisable(!slidesAvailable || playing);
        }
        if (btnPause != null) {
            btnPause.setDisable(!slidesAvailable || !playing);
        }
    }

    private void handleEmptySlides() {
        currentSlide = null;
        currentIndex = 0;
        stopSlidePlayback();
        if (imageView != null) {
            imageView.setImage(null);
        }
        if (metadataRenderer != null) {
            metadataRenderer.updateTags(null);
            metadataRenderer.updateNote(null);
        }
        if (noteArea != null) {
            noteArea.clear();
        }
        if (tagsField != null) {
            tagsField.clear();
        }
        if (slideAnimationManager != null) {
            slideAnimationManager.updateSelector(null);
        }
        setInputState(false);
    }

    private void setInputState(boolean enabled) {
        if (noteArea != null) {
            noteArea.setDisable(!enabled);
        }
        if (tagsField != null) {
            tagsField.setDisable(!enabled);
        }
        if (btnAddTag != null) {
            btnAddTag.setDisable(!enabled);
        }
        if (btnAddNote != null) {
            btnAddNote.setDisable(!enabled);
        }
        if (tagsListView != null) {
            tagsListView.setDisable(!enabled);
        }
        if (btnRemoveTag != null) {
            btnRemoveTag.setDisable(!enabled);
        }
        if (btnDeleteNote != null) {
            btnDeleteNote.setDisable(!enabled);
        }
        if (btnRemoveSlide != null) {
            btnRemoveSlide.setDisable(!enabled);
        }
        if (animationComboBox != null) {
            animationComboBox.setDisable(!enabled);
        }
    }

    private void loadCollections() {
        List<SlideCollection> loaded = collectionRepository.load(collectionsFile);
        collections = new ArrayList<>(loaded);
        boolean shouldCreateDefault = collections.isEmpty()
                && collectionsFile != null
                && Files.notExists(collectionsFile);
        if (shouldCreateDefault) {
            SlideCollection defaultCollection = createDefaultCollection();
            collections.add(defaultCollection);
            persistCollections();
        }
    }

    private SlideCollection createDefaultCollection() {
        SlideCollectionBuilder builder = new SlideCollectionBuilder("Демо коллекция");

        Slide slideOne = slideFactory.createSlide("/slides/test1.jpg");
        slideOne.setTags(List.of("family", "smile"));
        slideOne.setNote("Пример заметки к первому слайду");
        builder.addSlide(slideOne);

        Slide slideTwo = slideFactory.createSlide("/slides/test2.jpg");
        slideTwo.setTags(List.of("travel", "friends"));
        slideTwo.setNote("Пример заметки ко второму слайду");
        builder.addSlide(slideTwo);

        return builder.build();
    }

    private void refreshSlides() {
        populateSlideShow();
        iterator = slideShow.getIterator();

        if (slideShow.size() == 0) {
            handleEmptySlides();
        } else {
            currentIndex = 1;
            currentSlide = (Slide) iterator.first();
            if (currentSlide != null) {
                showSlide(currentSlide);
            }
            setInputState(true);
        }

        updateIndicator();
        updateNavigationButtons();
        updatePlaybackButtons();
    }

    private void populateSlideShow() {
        slideShow = new SlideShow();
        if (collections == null || collections.isEmpty()) {
            return;
        }
        for (SlideCollection collection : collections) {
            for (Slide slide : collection.getSlides()) {
                slideShow.addSlide(slide);
            }
        }
    }

    private void persistCollections() {
        if (collectionsFile == null) {
            return;
        }
        slideStorageService.ensureSlidesStored(collections);
        collectionRepository.save(collectionsFile, collections);
    }

    private void saveCollectionSnapshot() {
        if (collections == null || collections.isEmpty()) {
            return;
        }
        Path exportPath = chooseExportPath();
        if (exportPath == null) {
            return;
        }
        slideStorageService.ensureSlidesStored(collections);
        collectionRepository.save(exportPath, collections);
        System.out.println("Коллекция сохранена: " + exportPath.toAbsolutePath());
        clearWorkspace();
    }

    private String buildExportFileName() {
        String baseName = "collection";
        if (collections != null && collections.size() == 1) {
            String candidate = collections.get(0).getName();
            if (candidate != null && !candidate.isBlank()) {
                baseName = candidate;
            }
        }
        String timestamp = LocalDateTime.now().format(COLLECTION_FILE_FORMAT);
        return baseName + "-" + timestamp + ".json";
    }

    private void clearWorkspace() {
        if (collections != null) {
            collections.clear();
        }
        persistCollections();
        refreshSlides();
    }

    private Path chooseExportPath() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранение коллекции");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON файлы", "*.json"));
        fileChooser.setInitialFileName(buildExportFileName());

        File initialDir = getInitialSaveDirectory();
        if (initialDir != null) {
            fileChooser.setInitialDirectory(initialDir);
        }

        Window window = getWindow();
        File destination = fileChooser.showSaveDialog(window);
        if (destination == null) {
            return null;
        }

        Path exportPath = destination.toPath();
        if (!exportPath.getFileName().toString().toLowerCase().endsWith(".json")) {
            exportPath = exportPath.resolveSibling(exportPath.getFileName() + ".json");
        }
        if (exportPath.getParent() != null) {
            selectedSaveDirectory = exportPath.getParent();
        }
        return exportPath;
    }

    private File getInitialSaveDirectory() {
        Path directory = selectedSaveDirectory != null ? selectedSaveDirectory : ensureCollectionsDirectoryExists();
        if (directory != null && Files.exists(directory)) {
            return directory.toFile();
        }
        return null;
    }

    private Path ensureCollectionsDirectoryExists() {
        try {
            Files.createDirectories(COLLECTIONS_DIRECTORY);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return COLLECTIONS_DIRECTORY;
    }

    private void chooseCollectionFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выбор файла коллекции");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON файлы", "*.json"));

        File initialDir = getInitialDirectory();
        if (initialDir != null) {
            fileChooser.setInitialDirectory(initialDir);
        }

        Window window = getWindow();
        File selected = fileChooser.showOpenDialog(window);
        if (selected != null) {
            collectionsFile = selected.toPath();
            loadCollections();
            refreshSlides();
        }
    }

    private File getInitialDirectory() {
        Path directory = ensureCollectionsDirectoryExists();
        if (Files.exists(directory)) {
            return directory.toFile();
        }
        if (collectionsFile != null) {
            Path parent = collectionsFile.toAbsolutePath().getParent();
            if (parent != null && Files.exists(parent)) {
                return parent.toFile();
            }
        }
        return null;
    }

    private File getInitialSlidesDirectory() {
        if (SLIDES_DIRECTORY != null && Files.exists(SLIDES_DIRECTORY)) {
            return SLIDES_DIRECTORY.toFile();
        }
        return null;
    }

    private Window getWindow() {
        if (btnLoadCollection != null && btnLoadCollection.getScene() != null) {
            return btnLoadCollection.getScene().getWindow();
        }
        return null;
    }

    private void startBackgroundMusic() {
        var musicUrl = getClass().getResource("/music/music.mp3");
        if (musicUrl != null) {
            Media media = new Media(musicUrl.toExternalForm());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            mediaPlayer.play();
        }
    }

}
