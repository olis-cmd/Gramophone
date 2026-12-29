# Gramophone upgrade work

## Implemented in this working copy

### Search quality
- Centralized library search ranking is used by the in-app search screen, Android search suggestions, and Media3 library search.
- Search supports multiple words across title, artist, and album metadata. Every query word must match, but words can match different metadata fields.
- Search matching is case-insensitive and ignores accents and punctuation.
- Title matches rank ahead of artist and album matches; equal-ranked items retain their original library order.
- Added unit tests for ranking, stable ordering, multi-word matching, accent/punctuation handling, and empty queries.

### Search interface
- Added a clear-search control that appears only while the search field contains text.
- Added the keyboard Search action to close the keyboard and dismiss focus.
- Preserved the existing search screen and adapter architecture.

### Build configuration
- Added `package.properties` with `releaseType=SelfBuilt`, required by this project's self-built package configuration.

## Verification status

- XML parsing passed for the edited search layout and strings resource.
- The updated Kotlin search implementation compiled against a minimal Media3 metadata stub.
- Full Gradle unit tests and Android build have **not** run: the Gradle wrapper needs to download Gradle 9.4.1, but network access to `services.gradle.org` was unavailable in the build environment.

## Required dependency setup

The exported ZIP does not include the three Git submodules. In a Git checkout, run:

```bash
git submodule update --init --recursive
```

The required submodules are `media3`, `hificore/src/main/cpp/libusb-cmake`, and `hificore/src/main/cpp/farbot`. Keep the project's custom Media3 fork; do not replace it with the standard Maven Media3 artifacts.

### Accessibility and player controls (batch 3)
- Added accessible state descriptions for shuffle (on/off), repeat (off/queue/current song), and favorite (added/not in favorites).
- State descriptions update when playback state changes and when the current track's favorite metadata changes.
- Marked the current track title as an accessibility heading in the full player so screen-reader users can navigate the player more easily.
- Added English strings for these control states.

### Batch 3 verification
- Parsed the edited full-player layout and strings XML successfully.
- Checked that the new string resource names are unique.
- Full Android/Gradle build remains unverified because the required Git submodules and Gradle distribution are not available in this environment.
