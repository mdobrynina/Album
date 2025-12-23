# Album
----------------

## Описание  
Album — это JavaFX-приложение для создания цифрового фотоальбома с поддержкой заметок, тегов и анимаций показа. Пользователь загружает снимки, добавляет к каждому описание и набор ключевых слов, выбирает тип появления (Fade, Slide, Slide+Fade) и может проигрывать подборку вручную или в автоматическом режиме с музыкальным сопровождением. Приложение упаковывает изображения в общую коллекцию и сохраняет её в JSON, демонстрируя применение паттернов Builder, Factory и Iterator.

---

## Технологический стек  
- Java 21  
- JavaFX 21 (Controls, FXML, Media)  
- Maven + javafx-maven-plugin  
- Gson 2.10.1 (сериализация коллекций)  

---

## Ссылка на репозиторий и демо  
[GitHub репозиторий](https://github.com/kirillpustovojt/Album)  
Видео-демо добавлю позднее.

---

## Основные возможности  
- Листание альбома слайдов с плавными анимациями, индикатором текущего/общего номера и кнопками Prev/Next.  
- Режим автопроигрывания (шаг 3 секунды) и управление воспроизведением Play/Pause, плюс фоновая музыка при наличии `src/main/resources/music/music.mp3`.  
- Добавление тегов через текстовое поле, множественное удаление из `ListView` и отображение тегов в виде бейджей в `FlowPane`.  
- Редактор заметок: текст вводится в `TextArea`, мгновенно синхронизируется с выбранным слайдом и отображается отдельной подписью.  
- Импорт изображений с диска: файлы копируются в `src/main/resources/slides`, получают уникальное имя и создаются через фабрику с дефолтным тегом/анимацией.  
- Экспорт и импорт коллекций в формате JSON с помощью `FileChooser`, сохранение снапшотов с таймстампом и очистка рабочего пространства после удачного экспорта.  
- Удаление текущего кадра из коллекции, повторное использование готовых подборок из `src/main/resources/collections`, хранение служебной конфигурации в `config.json`.  

---

## Архитектура  
- **Пакет `model`**: доменная сущность `Slide` (путь к файлу, список тегов, заметка, тип анимации).  
- **Пакет `collection`**: `SlideCollection` и `SlideCollectionBuilder` хранят и конструируют подборки, `SlideCollectionRepository` отвечает за JSON-персистентность и работу с файловой системой.  
- **Пакет `factory`**: `SlideFactory` и `DefaultSlideFactory` создают слайды с базовыми атрибутами при импорте изображений.  
- **Пакет `iterator`**: `SlideShow` агрегирует все кадры, предоставляет итератор с навигацией `next/prev/first/last` и операцию `swap` для перестановок.  
- **Пакет `builder`**: `Builder`, `SimpleIndicatorBuilder` и `Indicator` формируют визуальный счётчик текущего и общего количества кадров во `VBox`.  
- **`HelloController`**: основная логика — загрузка коллекций, показ слайдов, настройка анимаций, теги/заметки, импорты/экспорты, автоплей через `Timeline` и запуск фоновой музыки.  
- **`HelloApplication` + `hello-view.fxml`**: точка входа JavaFX и декларативное описание интерфейса (Canvas не используется, центральная часть — `ImageView`, справа — панель управления).  
- **Ресурсы `src/main/resources/slides|collections|config.json`**: папки хранения исходников изображений и сохранённых наборов.  

---

## Диаграмма классов

```mermaid
classDiagram
    class HelloApplication {
        +start(Stage)
    }
    class HelloController {
        -SlideShow slideShow
        -SlideCollectionRepository collectionRepository
        -SlideStorageService slideStorageService
        -SlideFactory slideFactory
        -Builder indicatorBuilder
        +initialize()
        +addSlideFromDisk()
        +saveCollectionSnapshot()
        +persistCollections()
    }
    class Slide {
        +String imagePath
        +List~String~ tags
        +String note
        +String animation
    }
    class SlideCollection {
        +String name
        +List~Slide~ slides
        +addSlide(Slide)
        +isEmpty() boolean
    }
    class SlideCollectionBuilder {
        -SlideCollection collection
        +addSlide(Slide) SlideCollectionBuilder
        +build() SlideCollection
    }
    class SlideCollectionRepository {
        +load(Path) List~SlideCollection~
        +save(Path, List~SlideCollection~)
    }
    class SlideStorageService {
        +ensureSlidesStored(List~SlideCollection~)
        +storeSlideImage(File) String
    }
    class SlideFactory {
        <<interface>>
        +createSlide(String) Slide
    }
    class DefaultSlideFactory
    class SlideShow {
        +addSlide(Slide)
        +swap(int, int)
        +getIterator() Iterator
    }
    class Iterator {
        <<interface>>
        +hasNext() boolean
        +next() Object
        +hasPrev() boolean
        +prev() Object
        +first() Object
        +last() Object
    }
    class Aggregate {
        <<interface>>
        +getIterator() Iterator
    }
    class Builder {
        <<interface>>
        +setTotal(int)
        +setCurrent(int)
        +build() Indicator
    }
    class SimpleIndicatorBuilder
    class Indicator {
        +getPane() Pane
    }

    HelloApplication --> HelloController
    HelloController --> SlideShow
    HelloController --> SlideCollectionRepository
    HelloController --> SlideStorageService
    HelloController --> SlideFactory
    HelloController --> Builder
    HelloController --> SlideCollection
    HelloController --> Slide
    HelloController --> SlideCollectionBuilder
    SlideCollectionRepository --> SlideCollection
    SlideCollection o--> Slide
    SlideCollectionBuilder --> SlideCollection
    SlideFactory <|.. DefaultSlideFactory
    SlideStorageService --> Slide
    SlideShow --> Slide
    SlideShow ..|> Aggregate
    SlideShow --> Iterator
    Builder <|.. SimpleIndicatorBuilder
    SimpleIndicatorBuilder --> Indicator
```

---

## Установка и запуск

1. Установите JDK 21 и убедитесь, что `JAVA_HOME` указывает на него.  
2. Клонируйте репозиторий:  
   ```bash
   git clone https://github.com/kirillpustovojt/Album.git
   ```  
3. Перейдите в папку проекта:  
   ```bash
   cd Album
   ```  
4. Соберите зависимости (опционально):  
   ```bash
   mvn clean install
   ```  
5. Запустите JavaFX-приложение:  
   ```bash
   mvn javafx:run
   ```  

---

## Использование

1. При первом запуске загружается `config.json`. При необходимости выберите другую подборку кнопкой **«Загрузить коллекцию»**.  
2. Навигируйте между кадрами кнопками **Prev/Next**; индикатор показывает текущий номер.  
3. Включите автопроигрывание кнопкой **Play** (шаг 3 секунды), остановите **Pause**; музыка играет автоматически из `music.mp3`, если файл присутствует.  
4. Выберите анимацию в комбобоксе справа — настройка сохраняется в коллекции.  
5. Добавляйте новые изображения через **«Добавить слайд»**: можно выбрать несколько файлов, они будут скопированы в `src/main/resources/slides`.  
6. Теги вводите в поле под списком тегов и сохраните **«Добавить тег»**; множественное удаление выполняйте через выделение в `ListView`.  
7. Вводите заметку в `TextArea` и нажмите **«Добавить заметку»**, чтобы сохранить. Кнопка **«Удалить заметку»** очищает поле.  
8. Удалите ненужный кадр кнопкой **«Удалить текущий слайд»**.  
9. Сохраните текущую подборку в отдельный JSON через **«Сохранить коллекцию»** — файл будет назван `collection-YYYYMMDD-HHmmss.json`, после чего рабочее пространство очищается. Для продолжения загрузите нужный файл обратно.  

---

## Особенности реализации

- Персистентность реализована через `SlideCollectionRepository`, который хранит данные в JSON, создаёт каталоги при необходимости и использует Gson с prettify-форматом.  
- Импорт изображений проверяет, находятся ли файлы уже в `slides`; при необходимости копирует их с уникальным именем и нормализует путь в ресурсный вид `/slides/<file>`.  
- `DefaultSlideFactory` задаёт стартовый тег `neutral`, пустую заметку и анимацию `FADE`, что упрощает начальную настройку.  
- Автопроигрывание построено на `Timeline` и `KeyFrame`, так что любое изменение `SLIDESHOW_PLAYBACK_INTERVAL` моментально влияет на воспроизведение.  
- Индикация текущего/общего номера строится через паттерн Builder (`SimpleIndicatorBuilder` -> `Indicator`).  
- Отрисовка тегов реализует мягкие бейджи и плейсхолдер при пустом списке, чтобы пользователь понимал, что теги ещё не назначены.  
- Поддержка фоновой музыки использует JavaFX MediaPlayer с циклическим воспроизведением.  

---

## Зависимости

- Java 21  
- JavaFX Controls/FXML/Media 21  
- Maven 3.x + javafx-maven-plugin 0.0.8  
- Gson 2.10.1  

---

## Ограничения и известные проблемы

- После экспорта коллекции рабочая область очищается — чтобы продолжить работу с тем же набором, нужно вручную загрузить созданный JSON.  
- Фоновая музыка не входит в репозиторий: для её активации скопируйте файл `music.mp3` в `src/main/resources/music`.  
- Автопроигрывание фиксировано на 3 секундах и пока не конфигурируется из интерфейса.  
- Импортированные JSON-файлы не валидируются — неверный формат приведёт к пустой коллекции без сообщения об ошибке.  
- Автоматизированные тесты отсутствуют; проверка функционала выполняется через ручное тестирование GUI.  

---

## Контакты и поддержка

Возникающие вопросы и предложения удобнее всего оставлять в разделе Issues репозитория. Обратная связь приветствуется!

---

## Скриншоты

![](src/main/resources/slides/test1.jpg)

*Пример изображения, входящего в демо-коллекцию; добавьте собственные скриншоты интерфейса в каталог `docs/` при необходимости.*
