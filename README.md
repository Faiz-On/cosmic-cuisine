# Cosmic Cuisine - Space Restaurant Management Game

A casual time-management game built with LibGDX where you manage a futuristic restaurant serving extraterrestrial customers!

## Game Overview

**Cosmic Cuisine** is an original space-themed restaurant management game where you must:
- Serve extraterrestrial customers from different alien species (Zephoids, Crystallians, Nebulians)
- Manage orders and prepare food at different work stations
- Balance customer satisfaction with kitchen efficiency
- Earn money and increase your score
- Handle time pressure as orders must be completed before customers get upset

## Core Gameplay Mechanics

### Customers
- Different alien species arrive with food orders
- Each customer has a maximum wait time (20 seconds)
- If you don't fulfill their order in time, they leave upset
- Faster service = higher rewards!

### Orders
- Click on a customer to see their order
- Send orders to available work stations
- Each order takes ~5 seconds to prepare
- Completion rewards depend on customer wait time

### Work Stations
- 3 food preparation stations available
- Each station has energy that regenerates when not in use
- Stations handle specific food types
- Monitor energy levels to avoid overwork

### Resources
- **Money**: Earned by completing orders
- **Score**: Points for satisfied customers
- **Time**: Each level lasts 3 minutes (can be adjusted)

## How to Play

### Starting the Game
1. Press **SPACE** on the menu screen to start
2. The game begins with customers arriving at your restaurant

### During Gameplay
1. **Click on a customer** to select them and see their order
2. **Click on a work station** (while a customer is selected) to send the order to that station
3. **Watch the timer** - orders complete in about 5 seconds
4. **Monitor wait times** - customers get upset if they wait too long
5. **Press ESC or click PAUSE** to pause the game

### Scoring
- Base reward: $10 per order
- Bonus: +$5 if served quickly (before 50% of max wait time)
- Penalty: -$5 if customer waits too long
- Bonus multiplier: Serve customers faster for bigger rewards!

## Building and Running

### Prerequisites
- Java 8 or higher
- Gradle (or use `./gradlew` on Windows)

### Build the Project
```bash
gradle build
```

### Run the Game
```bash
gradle run
```

Or use the DesktopLauncher directly:
```bash
gradle run --main=com.cosmicuisine.desktop.DesktopLauncher
```

## Project Structure

```
src/main/java/com/cosmicuisine/
├── CosmicCuisineGame.java          # Main game class
├── desktop/
│   └── DesktopLauncher.java        # Entry point for desktop
├── screen/
│   ├── Screen.java                 # Screen interface
│   ├── MenuScreen.java             # Main menu
│   └── GameScreen.java             # Main gameplay screen
├── entity/
│   ├── Customer.java               # Alien customer entity
│   ├── Order.java                  # Order entity
│   └── WorkStation.java            # Kitchen work station
├── manager/
│   ├── CustomerManager.java        # Manages customers
│   └── OrderManager.java           # Manages orders
└── ui/
    ├── Button.java                 # UI button component
    └── ProgressBar.java            # Progress bar component
```

## Features

- **3 Alien Species**: Zephoids (cyan), Crystallians (magenta), Nebulians (yellow)
- **Customizable Orders**: Each alien prefers different foods
- **Real-time Gameplay**: Fast-paced time management
- **Work Station Management**: Monitor and manage kitchen resources
- **Pause System**: Take a break anytime
- **Score Tracking**: Compete for high scores

## Customization

You can easily customize the game:

### Adjust Difficulty
In `GameScreen.java`:
- Change `customerSpawnRate` for harder/easier waves
- Adjust `maxGameTime` for longer/shorter levels
- Modify `maxWaitTime` in Customer class

### Add More Food Types
In `Customer.java`:
- Expand `ALIEN_FOODS` array
- Add more food options to the restaurant

### Add More Work Stations
In `GameScreen.java`:
- Create additional `WorkStation` objects in the constructor

## Future Enhancements

Possible features to add:
- Multiple levels with increasing difficulty
- Upgrades and unlockables
- Power-ups and special events
- Sound effects and music
- Animations
- Achievement system
- Leaderboards

## Controls

| Key/Action | Function |
|----------|----------|
| SPACE | Start game / Continue after pause |
| Left Click | Select customer / Assign order |
| PAUSE Button | Pause/Resume game |
| ESC | Return to menu |

## Credits

Created with LibGDX - A Java game development framework
- Website: https://libgdx.com/
- Documentation: https://libgdx.com/wiki/

## License

This is an original game concept created as a game development demonstration.

---

Enjoy managing your Cosmic Cuisine restaurant! 🚀🍽️
