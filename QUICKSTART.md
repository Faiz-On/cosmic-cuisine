# Quick Start Guide - Cosmic Cuisine

## Installation & Setup

### 1. Prerequisites
Ensure you have Java 8 or later installed:
```bash
java -version
```

If you need to install Java, download from: https://www.oracle.com/java/technologies/downloads/

### 2. Project Structure
The project is organized as follows:
```
d:\java project\
├── build.gradle              # Gradle build configuration
├── settings.gradle           # Gradle settings
├── README.md                # Full documentation
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── cosmicuisine/
│                   ├── CosmicCuisineGame.java       # Main game class
│                   ├── desktop/
│                   │   └── DesktopLauncher.java     # Desktop entry point
│                   ├── screen/
│                   │   ├── Screen.java              # Screen interface
│                   │   ├── MenuScreen.java          # Menu screen
│                   │   └── GameScreen.java          # Main game screen
│                   ├── entity/
│                   │   ├── Customer.java            # Alien customers
│                   │   ├── Order.java               # Customer orders
│                   │   └── WorkStation.java         # Kitchen stations
│                   ├── manager/
│                   │   ├── CustomerManager.java     # Customer management
│                   │   └── OrderManager.java        # Order management
│                   └── ui/
│                       ├── Button.java              # UI buttons
│                       └── ProgressBar.java         # Progress bars
```

## Building the Game

### Using Gradle Wrapper (Recommended - Windows)

Open PowerShell or Command Prompt in the project directory:

```bash
# Build the project
gradlew build

# Run the game
gradlew run
```

### Using Gradle (if installed globally)

```bash
# Build the project
gradle build

# Run the game
gradle run
```

## Playing the Game

### Main Menu
- Press **SPACE** to start the game
- Game window: 1280x720 pixels

### Gameplay
1. **Customers arrive** at the bottom of the screen
2. **Click on a customer** to select them
3. **Read their order** (food type is displayed)
4. **Click an empty work station** to assign the order
5. **Wait for preparation** (~5 seconds)
6. **Earn money** when orders complete
7. **Avoid timeouts** - serve customers before they get upset (20 seconds max)

### Controls
| Input | Action |
|-------|--------|
| Left Click | Select customer / Assign order to station |
| PAUSE Button | Pause/Resume game |
| SPACE | Resume from pause |

## Game Mechanics

### Scoring System
- **Base Reward**: $10 per completed order
- **Speed Bonus**: +$5 for fast service (within first 10 seconds)
- **Speed Penalty**: -$5 for slow service (after 10+ seconds)
- **Timeout**: -0 money (customer just leaves)

### Alien Species
| Name | Color | Special |
|------|-------|---------|
| Zephoid | Cyan | Fast eaters |
| Crystallian | Magenta | Medium pace |
| Nebulian | Yellow | Patient customers |

### Foods Available
- Stellar Steak
- Quantum Quiche
- Nebula Nuggets

### Work Stations
- 3 cooking stations available
- Each processes orders sequentially
- Energy bar shows station capacity
- Regenerates when not in use

## Troubleshooting

### "Command not found: gradlew"
Make sure you're in the correct directory:
```bash
cd "d:\java project"
```

### "Gradle build fails"
Clear the build cache:
```bash
gradlew clean build
```

### "Game won't start"
Check that LibGDX dependencies are downloading:
```bash
gradlew build --info
```

### "Low FPS or stuttering"
- Close other applications
- Run with `gradlew run` instead of IDE runner
- The game targets 60 FPS

## Development Tips

### To modify game difficulty
Edit [GameScreen.java](src/main/java/com/cosmicuisine/screen/GameScreen.java):
```java
customerSpawnRate = 0;  // Lower = more customers
maxGameTime = 180;      // Level duration in seconds
```

### To add new alien species
Edit [Customer.java](src/main/java/com/cosmicuisine/entity/Customer.java):
```java
private static final String[] ALIEN_NAMES = {"Species1", "Species2", ...};
private static final Color[] ALIEN_COLORS = {Color.RED, Color.BLUE, ...};
```

### To add more work stations
Edit [GameScreen.java](src/main/java/com/cosmicuisine/screen/GameScreen.java):
```java
for (int i = 0; i < 5; i++) {  // Change 3 to 5
    workStations.add(new WorkStation(100 + i * 350, 400, "Grill", i));
}
```

## Performance

- **Target**: 60 FPS
- **Resolution**: 1280x720 (fixed)
- **Memory Usage**: ~100-200 MB
- **Supported OS**: Windows, macOS, Linux

## Next Steps

1. **Play the game**: Run it and understand the mechanics
2. **Customize**: Modify difficulty and visuals
3. **Expand**: Add new features like power-ups, levels, or bosses
4. **Publish**: Package into executable

## Resources

- **LibGDX Wiki**: https://libgdx.com/wiki/
- **LibGDX API**: https://libgdx.com/wiki/start/java-api
- **GitHub**: https://github.com/libgdx/libgdx

## Support

If you encounter issues:
1. Check the README.md for detailed info
2. Verify all Java files are in correct directories
3. Ensure build.gradle is properly configured
4. Try `gradlew clean build` to rebuild

---

**Happy gaming! 🚀👽🍽️**
