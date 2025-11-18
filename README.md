# MCQQuiz

Multiple-choice quiz app built with Jetpack Compose. Focused on clear state management, remote data loading, and an engaging streak mechanic.

## Data Source
Questions are fetched at launch from a public gist (no bundled JSON). A retry button appears if the remote request fails. If parsing yields no valid items, a built-in fallback set (10 questions) is used so the quiz always works offline.

Remote URL:
```
https://gist.githubusercontent.com/dr-samrat/53846277a8fcb034e482906ccc0d12b2/raw
```
Only the first 10 parsed questions are used.

## Core Quiz Flow
1. Splash/Loading: Circular progress indicator while questions load.
2. Question Screen: Shows title, streak flames, optional streak message, question counter + progress bar, question text, four options, and Skip.
3. Answer Reveal: Selecting an option immediately reveals correct/incorrect colors; auto-advances after 2 seconds.
4. Skipping: Swipe right OR press Skip (disabled once an answer is revealed) to move to next question without affecting streak.
5. Streak: Correct answers increment current streak. Wrong answers reset to 0. Highest streak tracked across the session.
6. Finish: After the 10th question, results screen shows summary stats with a Restart button (which refetches remote data).

## Streak Logic & Icons
- Four flame icons rendered in a row (first and last anchored at ends with equal spacing between).
- Inactive flame icon color: white (per user directive).
- Active flame icon color: red/orange (#FF6A3D) vector asset.
- Activation starts only when streak ≥ 3. Mapping:
  - Streak 0–2: 0 active flames.
  - Streak 3: 1 active flame.
  - Streak 4: 2 active flames.
  - Streak 5: 3 active flames.
  - Streak ≥6: all 4 active flames.
- Streak message appears above the question counter when streak ≥ 3:
  ```
  3 questions streak achieved!!
  ```
  Hidden instantly upon a wrong answer (streak reset).

## Color Palette (Dark Theme)
| Component | Color |
|-----------|-------|
| Screen Background | Black (#000000) |
| Title "Quiz" | White (#FFFFFF) |
| Active Flame Icon | Red/Orange (#FF6A3D) |
| Inactive Flame Icon | White (#FFFFFF) |
| Streak Message Text | White (#FFFFFF) |
| Question Counter ("Question X of 10") | White (#FFFFFF) |
| Progress Bar (filled) | White (#FFFFFF) |
| Progress Bar (track) | Grey (#3A3F44) |
| Question Text | White (#FFFFFF) |
| Selected Option Background (Correct) | Green (#35A853) |
| Selected Option Background (Wrong) | Red (#B8251A) |
| Selected Option Text | White (#FFFFFF) |
| Unselected Option Background | Dark Grey (#252A2E) |
| Unselected Option Text | Light Grey (#B0B5BA) |
| Skip Button Background | Dark Grey (#252A2E) |
| Skip Button Text | White (#FFFFFF) |

## Option Interaction
- Before selection: Neutral dark background, light grey text.
- After selection: Correct option turns green; user's incorrect selection turns red; remaining options keep neutral background.
- Haptic feedback triggered on selection.
- Auto-advance enforced (2 second delay) to keep pacing brisk.

## Gestures
- Swipe right (horizontal drag with sufficient distance) on unanswered question to trigger Skip.

## Architecture
```
QuizRepository  // Networking + JSON parsing
        ↓
QuizViewModel   // State machine, streak & timing logic
        ↓
QuizUiState     // Sealed interface representing Loading, Active, Finished, Error
        ↓
Composable Screens (QuizScreen, ResultScreen)
        ↓
Reusable UI Components (OptionChip, StreakIcons, FullWidthProgress)
```
Clear separation of data, state, and presentation. All UI driven by immutable state objects exposed via StateFlow.

## Accessibility & UX
- High contrast dark theme; large tap targets (≥46dp height) for options.
- Content descriptions announce correctness when revealed.
- Minimal motion and clear color signaling for success/error states.
- Consistent spacing & alignment; extra vertical spacing above title and between key groups.

## Error Handling
- If remote load fails or returns empty after parsing, an error message with Retry button appears.
- Restart refetches remote data (does not reuse stale list).

## Build & Run
```bash
./gradlew assembleDebug
```
Open in Android Studio & Run. Requires network for fresh question set; falls back gracefully if offline.

## Restart Behavior
Restart fully resets: current index, counts, streaks, and triggers a fresh remote fetch.

## Future Enhancements
- Animated flame ignition (scale / glow) when new flame activates.
- Snackbar / accessibility announcement for streak milestones.
- Persist highest streak across sessions (DataStore).
- Local caching of fetched JSON to reduce cold starts.
- Internationalization: move all strings into `strings.xml`.
- Unit tests for parsing and streak state transitions.
- UI tests for gesture skip & auto-advance timing.