# Sweet Smash

**App name for the presentation:** Sweet Smash

**Group members:**

* Rishit Srinivas
* Thel Nu Zaw
* Volodymyr Surin
* Sally Araujo

San Jose State University, CS 175 Mobile Device Development

Sweet Smash is a portrait Android puzzle game. Match candies on an 8 × 8 board and clear three levels before you run out of moves. This README is the map for grading and the guide to how the app works. The same report is also saved as [docs/Sweet-Smash-Final-Report.md](docs/Sweet-Smash-Final-Report.md).

## Source code

The source code is this repository. The Android project is the `app` module. The package is `edu.sjsu.android.candycrushknockoff`.

## APK

The installable debug build is [apk/SweetSmash.apk](apk/SweetSmash.apk).

It needs a touchscreen phone or emulator running **Android 10 (API 29) or newer**. No network connection is required to play. The app stays in portrait.

Install it with:

```bash
adb install -r apk/SweetSmash.apk
```

On a phone, copy the APK over and open it. Allow installation from the file manager if Android asks.

## Backlog

The backlog is this Google Sheet:

[https://docs.google.com/spreadsheets/d/1tFVvndIJnCWF6oZ-eGGGmX3-dqw42asaC0svgcg1Bm4/edit?usp=sharing](https://docs.google.com/spreadsheets/d/1tFVvndIJnCWF6oZ-eGGGmX3-dqw42asaC0svgcg1Bm4/edit?usp=sharing)

You must be signed in with an SJSU email address to open it.

## Final report

The final report below is also in [docs/Sweet-Smash-Final-Report.md](docs/Sweet-Smash-Final-Report.md). It has the app name, the group members, the hardware requirement, and the user guide.

### Hardware requirement

| Item | Requirement |
| :--- | :--- |
| Platform | Android |
| Minimum SDK | API 29 (Android 10) |
| Target SDK | API 37 |
| Device | Touchscreen phone or emulator |
| Orientation | Portrait |
| Internet | Not required for gameplay |

The screenshots were taken on a Pixel 3a emulator running API 37.

### How the app works

**Menu.** The app opens on the podium watercolor. Tap **Play** to start Level 1. Level 1 uses that same painting.

![Sweet Smash main menu](docs/screenshots/01-menu.jpg)

*Figure 1. Main menu.*

**Level 1.** The board is 8 × 8 and has six candy types. The bar shows the level, the score against the target, and the moves that are left. **Menu** goes back to the main menu. Level 1 needs 1,000 points in 20 moves.

![Level 1 board](docs/screenshots/02-level1.jpg)

*Figure 2. Level 1. Target 1,000, 20 moves. Same background as the menu.*

**A move.** Drag a candy onto a horizontal or vertical neighbor. A line of three or more identical candies is removed. Each candy is worth 60 points. The candies above fall, new candies drop from the top, and a chain scores again. A swap that does not match slides back and does not spend a move.

![Matched candies shrinking](docs/screenshots/03-pop.jpg)

*Figure 3. Matched candies shrink off the board.*

![Gaps after a match](docs/screenshots/03-fall.jpg)

*Figure 4. Gaps left by a match, before the candies fall and the board refills.*

**Later levels.** The score and the move count start over on each level. The best score stays saved. Each level has its own painting.

| Level | Target score | Moves | Background |
| :---: | :---: | :---: | :--- |
| 1 | 1,000 | 20 | Podium watercolor, same as the menu |
| 2 | 1,800 | 16 | Ivy-covered building |
| 3 | 2,700 | 15 | Campus quad, tower, and palm |

![Level 2](docs/screenshots/04-level2.jpg)

*Figure 5. Level 2, ivy-covered building. Target 1,800, 16 moves.*

![Level 3](docs/screenshots/04-level3.jpg)

*Figure 6. Level 3, campus watercolor. Target 2,700, 15 moves.*

**Clearing a level.** Level 1 and Level 2 end with **Level Clear!** **Next level** continues. **Main menu** leaves the game. Level 3 ends with **You Win!** **Play again** on that screen starts over at Level 1. If the moves run out first, the dialog says **You Lost!** and **Play again** retries that same level. The best score is stored on the device and is still there after the app closes.

![Level Clear](docs/screenshots/05-level-clear.jpg)

*Figure 7. Level Clear on Level 2. Next level opens Level 3.*

![You Win](docs/screenshots/06-you-win.jpg)

*Figure 8. You Win after Level 3, with the best score saved.*
