# CISC682 IA08

## Doodler

An app to doodle. Built using Jetpack Compose for Android

### Video Demo

[https://youtu.be/cz9gdlmvCS0](https://youtu.be/cz9gdlmvCS0)

### Features

#### Required

-   Toolbar
    -   Brush Size
    -   Color Picker
    -   Clear Canvas
-   Canvas

#### Extra Features

-   Erase mode
-   Color picker buttons get larger when selected
-   An outline of the brush is shown when drawing

#### Unfinished features

-   Gap bridging (quick motions leave gaps in the stroke)
-   Undo feature
-   Background color selection
    -   Some prerequisites were completed
    -   The eraser uses a "background color" variable which is never set
    -   The color picker UI was componentized for use in a background selection UI

### Building

This project targets Android SDK 36, but supports SDKs as low as 26.

1. Download Android Studio
2. Clone the repository `https://github.com/mcmerdith/CISC682-IA08-doodle.git`
3. Download the Android SDK 
4. Load and import the project (this may take a while)
5. Run the application

### External Dependencies

No external dependencies are used in this project.

Only the Android and Compose libraries are required.

### External Sources

- [Jetpack Compose Documentation](https://developer.android.com/develop/ui/compose/documentation)
- [Jetpack Compose API Reference](https://developer.android.com/reference/kotlin/androidx/compose/runtime/package-summary)
- No additional external sources were used in making this project
