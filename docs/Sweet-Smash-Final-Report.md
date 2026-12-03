# Sweet Smash

## Final Project Report

Rishit Srinivas  
Thel Nu Zaw  
Volodymyr Surin  
Sally Araujo

**San Jose State University**  
**CS 175 Mobile Device Development**

## 1. Project Overview

Sweet Smash is an Android puzzle game inspired by Candy Crush. Players swap candies on an 8 × 8 board and match three or more of the same kind, in a row or a column, to reach a target score before they run out of moves.

The game has six candy types, three levels, match and fall animations, sound effects, background music, and a best score that is saved on the device. The menu and Level 1 share one watercolor. Level 2 and Level 3 each use a different watercolor.

## 2. System Requirements

* **Platform:** Android
* **Minimum SDK:** API 29 (Android 10)
* **Target SDK:** API 37
* **Device:** Touchscreen phone or emulator
* **Orientation:** Portrait
* **Internet connection:** Not required for gameplay

The screenshots in this report were taken on a Pixel 3a emulator running API 37.

## 3. User Guide

### 3.1 Getting Started

When the app opens, the main menu shows the Sweet Smash title over the podium watercolor and a **Play** button. Tap Play to start Level 1.

The game screen shows the current level, the score against that level's target, the moves that are left, and a **Menu** button that returns to the main menu. Level 1 uses the same painting as the menu. The goal is 1,000 points in 20 moves.

| ![Sweet Smash main menu](screenshots/01-menu.jpg) | ![Level 1 board](screenshots/02-level1.jpg) |
| :---: | :---: |
| *Figure 1. Sweet Smash main menu.* | *Figure 2. Level 1 board. The target is 1,000 points in 20 moves.* |

### 3.2 Game Mechanics

Drag a candy horizontally or vertically onto a neighbor to swap the two pieces. If the swap makes a line of three or more identical candies, those candies leave the board. Each cleared candy is worth 60 points. Candies above the gap fall down, and new candies drop in from the top. A chain reaction scores again. A swap that does not make a match slides back, and it does not spend a move.

| ![Matched candies shrinking](screenshots/03-pop.jpg) | ![Empty cells after a match](screenshots/03-fall.jpg) |
| :---: | :---: |
| *Figure 3. Matched candies shrink and leave the board.* | *Figure 4. The gaps stay open until the candies above fall and new candies fill the board.* |

### 3.3 Level Progression and Game Results

Each level has its own target, move limit, and background. The score and the move count start over when a new level begins. The best score stays on the device.

| Level | Target score | Moves | Background |
| :---: | :---: | :---: | :--- |
| 1 | 1,000 | 20 | Podium watercolor, the same painting as the menu |
| 2 | 1,800 | 16 | Ivy-covered building |
| 3 | 2,700 | 15 | Campus quad, tower, and palm |

Clearing Level 1 or Level 2 opens a **Level Clear!** dialog. **Next level** starts the following level. **Main menu** leaves the game. Clearing Level 3 opens **You Win!** **Play again** on that screen starts a new game at Level 1. Running out of moves opens **You Lost!** and **Play again** retries that same level. **Main menu** returns to the menu. The highest score is stored with SharedPreferences and is still there after the app is closed.

| ![Level 2 board](screenshots/04-level2.jpg) | ![Level 3 board](screenshots/04-level3.jpg) |
| :---: | :---: |
| *Figure 5. Level 2 uses the ivy-covered building. The target is 1,800 points in 16 moves.* | *Figure 6. Level 3 uses the campus watercolor. The target is 2,700 points in 15 moves.* |

| ![Level Clear dialog](screenshots/05-level-clear.jpg) | ![You Win dialog](screenshots/06-you-win.jpg) |
| :---: | :---: |
| *Figure 7. Clearing a level before the last one. Next level continues the game.* | *Figure 8. Clearing Level 3. The best score is saved on the device.* |

## 4. Technical Implementation

Sweet Smash is a Java app built in Android Studio. Game rules, the screen, sound, and saved scores are separate classes.

| Technology | Purpose |
| :--- | :--- |
| Activities and Intents | Menu, game screen, and the level number passed into the game |
| XML layouts | Menu, board, and result dialog |
| DialogFragment | Level Clear, You Win, and You Lost |
| MotionEvent | Swipe a candy onto a neighbor |
| AnimatorSet | Swap, pop, and fall animations |
| MediaPlayer and SoundPool | Background music and sound effects |
| SharedPreferences | Best score kept on the device |

## 5. Testing and Validation

Unit tests were run with `./gradlew test`. On a Pixel 3a emulator (API 37), a full game cleared Level 1, then Level 2, then Level 3. Level Clear advanced to the next painting and the next target. You Win saved a new best score of 2,820. The menu, both result dialogs, and all three backgrounds were checked against the screenshots in this report.
