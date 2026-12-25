# Cosmic Cuisine

Run a burger restaurant in space. Cook for impatient aliens, stack their orders in the right order and serve them before they give up and leave.

Cosmic Cuisine is an object-oriented programming project written in Java with [libGDX](https://libgdx.com/). It also has a JavaScript version that runs in a browser.

![Title screen](docs/title.jpg)

## Play

**In a browser:** download the project and open `index.html`. There is nothing to install. You need a mouse with a right button.

**On desktop:** you need a JDK (17 or newer for Gradle 9) and [Gradle](https://gradle.org/install/). From the project folder, run:

```bash
gradle run
```

## Game modes

### Chef mode

![Chef mode](docs/chef-mode.jpg)

Customers arrive with one to three orders each. The green bar behind an order shows how long that customer will wait. You have 5 minutes to get through every customer, and finishing a level unlocks the next of the 5 levels. Later levels bring more customers, and more of them at once.

| To do this | Do this |
| --- | --- |
| Take a lower bun | Left-click the bread |
| Take an upper bun | Right-click the bread |
| Take cheese, a steak or a glass | Left-click it |
| Put something down, or add it to a stack | Left-click a counter |
| Pick up a whole stack | Left-click it |
| Take only the top item of a stack | Right-click it |
| Cook a steak | Left-click the stove while holding it (holds up to 4) |
| Fill a glass | Left-click the juice machine while holding an empty glass |
| Serve | Left-click the customer while holding the order |
| Throw away what you are holding | Left-click the bin |

A steak is raw at first, cooked after 4 seconds and overcooked after 8. Some customers want it raw or overcooked, so look closely at the picture.

<details>
<summary>All 16 orders</summary>

Ingredients are listed from bottom to top. Every burger starts with a lower bun and ends with an upper bun. Orders 1 to 8 are the common ones.

| Order | Picture | Between the buns |
| --- | --- | --- |
| 1 | <img src="assets/images/menu1.png" width="60" alt=""> | A filled glass, no burger |
| 2 | <img src="assets/images/menu2.png" width="60" alt=""> | Raw |
| 3 | <img src="assets/images/menu3.png" width="60" alt=""> | Cooked, cheese |
| 4 | <img src="assets/images/menu4.png" width="60" alt=""> | Overcooked, cheese |
| 5 | <img src="assets/images/menu5.png" width="60" alt=""> | Overcooked |
| 6 | <img src="assets/images/menu6.png" width="60" alt=""> | Cooked |
| 7 | <img src="assets/images/menu7.png" width="60" alt=""> | Raw, overcooked |
| 8 | <img src="assets/images/menu8.png" width="60" alt=""> | Raw, cheese |
| 9 | <img src="assets/images/menu9.png" width="60" alt=""> | Raw, overcooked, raw |
| 10 | <img src="assets/images/menu10.png" width="60" alt=""> | Overcooked, raw, overcooked, cheese |
| 11 | <img src="assets/images/menu11.png" width="60" alt=""> | Overcooked, cooked, overcooked, cheese |
| 12 | <img src="assets/images/menu12.png" width="60" alt=""> | Overcooked, cooked |
| 13 | <img src="assets/images/menu13.png" width="60" alt=""> | Overcooked, cooked, raw |
| 14 | <img src="assets/images/menu14.png" width="60" alt=""> | Raw, cooked, raw, cheese |
| 15 | <img src="assets/images/menu15.png" width="60" alt=""> | Cooked, raw, cooked |
| 16 | <img src="assets/images/menu16.png" width="60" alt=""> | Cooked, raw, cooked, cheese |

</details>

### Inventory mode

Catch falling food in a bucket that follows your mouse. Every 6 to 10 seconds gravity can switch between normal, strong and zero.

### Keys

- `Esc` opens the pause menu, which also has a volume slider.
- `Ctrl + D` shows the hitboxes in chef mode.
- `F11` toggles full screen.
- There is a secret code that unlocks every level. The hint is on the How to Play screen.

## How the code is organised

| Java package (`src/main/java/com/cosmicuisine/`) | What it does | Web version (`web/js/`) |
| --- | --- | --- |
| `CosmicCuisineGame`, `desktop/` | Start-up, current screen, volume, unlocked levels | `game.js` |
| `screen/` | Title, menus, both game modes, results | `menu-screens.js`, `play-screens.js` |
| `manager/` | Customer arrivals, orders and recipes | `managers.js` |
| `entity/`, `item/` | Customers, ingredients and stacks | `entities.js` |
| `ui/` | Buttons | `ui.js` |
| libGDX | Drawing, text, input, sound | `gdx.js`, `font2.js` |

Both versions use the same images, fonts and music from `assets/`. Their code is separate, so a gameplay change in Java also has to be made in `web/js/`.

## Build and share

| Goal | How |
| --- | --- |
| Compile the Java game | `gradle build` |
| Make a zip others can run (they need Java) | `gradle distZip`, then look in `build/distributions/` |
| Put the web version online | Upload `index.html`, `web/` and `assets/` together to a static host such as GitHub Pages or itch.io |

If images or fonts don't load when you run the Java game from an IDE, set the working directory to the project folder.

## Credits

- Developed by Muhammad Faizan Ali
- Music by Hans Zimmer and Caretaker
- Graphics generated with gpt-image-2 and nano-banana, with backgrounds removed using [remove.bg](https://www.remove.bg)
- Built with libGDX and LWJGL 3
