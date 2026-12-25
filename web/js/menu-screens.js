// Port of the menu screens in com.cosmicuisine.screen

// Shared by every screen with a full-size picture behind it.
class BackgroundScreen {
  constructor(game, imagePath) {
    this.game = game;
    this.backgroundSprite = new Sprite(Textures.get(imagePath));
    this.backgroundSprite.setSize(SCREEN_WIDTH, SCREEN_HEIGHT);
  }
  dispose() {}
}

class TitleScreen extends BackgroundScreen {
  constructor(game) {
    super(game, 'assets/images/title_screen.png');
    this.buttonFont = new BitmapFont(0.60);

    const width = 150;
    const spacing = 20;
    const startX = (SCREEN_WIDTH - (width * 4 + spacing * 3)) / 2;
    const button = (i, label) => new Button(startX + (width + spacing) * i, 80, width, 50, label);
    this.playButton = button(0, 'PLAY');
    this.optionsButton = button(1, 'OPTIONS');
    this.creditsButton = button(2, 'CREDITS');
    this.quitButton = button(3, 'QUIT');
    this.buttons = [this.playButton, this.optionsButton, this.creditsButton, this.quitButton];
    game.playMenuMusic();
  }

  update() {
    const { x, y } = Input;
    this.buttons.forEach((b) => b.updateHover(x, y));

    if (Input.leftJustPressed()) {
      if (this.playButton.isClicked(x, y)) this.game.setScreen(new ModeSelectorScreen(this.game));
      else if (this.optionsButton.isClicked(x, y)) this.game.setScreen(new OptionsScreen(this.game));
      else if (this.creditsButton.isClicked(x, y)) this.game.setScreen(new CreditsScreen(this.game));
      else if (this.quitButton.isClicked(x, y)) this.game.exit();
    }
    this.game.checkCheatActivated();
  }

  render(batch, shapes) {
    batch.begin();
    this.backgroundSprite.draw();
    batch.end();
    this.buttons.forEach((b) => b.render(shapes, batch, this.buttonFont));
  }
}

class ModeSelectorScreen extends BackgroundScreen {
  constructor(game) {
    super(game, 'assets/images/bg1.png');
    this.titleFont = new BitmapFont(1.9);
    this.buttonFont = new BitmapFont(0.75);
    this.bodyFont = new BitmapFont(0.68);

    const width = SCREEN_WIDTH * 0.23;
    const height = SCREEN_HEIGHT * 0.12;
    const chefY = SCREEN_HEIGHT * 0.585;
    this.chefModeButton = new Button(5, chefY, width, height, 'CHEF MODE');
    this.inventoryModeButton = new Button(5, chefY - height - 10, width, height, 'INVENTORY MODE');
    this.backButton = new Button(SCREEN_WIDTH * 0.03, SCREEN_HEIGHT * 0.04, 180, 52, 'BACK');
    this.panel = { x: width + 10, y: SCREEN_HEIGHT * 0.08, w: SCREEN_WIDTH * 0.6, h: SCREEN_HEIGHT * 0.65 };
    game.playMenuMusic();
  }

  update() {
    const { x, y } = Input;
    this.chefModeButton.updateHover(x, y);
    this.inventoryModeButton.updateHover(x, y);
    this.backButton.updateHover(x, y);

    if (Input.leftJustPressed()) {
      if (this.chefModeButton.isClicked(x, y)) {
        this.game.setScreen(new LevelSelectorScreen(this.game));
        return;
      }
      if (this.inventoryModeButton.isClicked(x, y)) {
        this.game.stopMenuMusic();
        this.game.setScreen(new InventoryModeScreen(this.game));
        return;
      }
      if (this.backButton.isClicked(x, y)) {
        this.game.setScreen(new TitleScreen(this.game));
        return;
      }
    }
    if (Input.keyJustPressed('Escape')) this.game.setScreen(new TitleScreen(this.game));
    this.game.checkCheatActivated();
  }

  render(batch, shapes) {
    const { panel } = this;
    batch.begin();
    this.backgroundSprite.draw();
    batch.end();

    shapes.begin(Filled);
    gl.enableBlend();
    shapes.setColor(0.18, 0.12, 0.08, 0.75);
    shapes.rect(panel.x, panel.y, panel.w, panel.h);
    for (const b of [this.chefModeButton, this.inventoryModeButton]) {
      if (b.isClicked(Input.x, Input.y)) {
        shapes.setColor(0.2, 0.5, 0.95, 0.12);
        shapes.rect(b.x - 8, b.y - 8, b.width + 16, b.height + 16);
      }
    }
    shapes.end();

    batch.begin();
    this.titleFont.setColor(Color.CYAN);
    this.titleFont.draw('SELECT MODE', (SCREEN_WIDTH - this.titleFont.measure('SELECT MODE').width) / 2, SCREEN_HEIGHT * 0.92);

    let lines = ['Hover over a mode to see its description.'];
    if (this.chefModeButton.hovered) {
      lines = ['Classic restaurant levels.', 'Serve customers and unlock stages.'];
    } else if (this.inventoryModeButton.hovered) {
      lines = ['Catch falling food in a bucket.', 'Gravity shifts between strong, normal, and zero.'];
    }
    this.bodyFont.setColor(Color.WHITE);
    lines.forEach((line, i) => this.bodyFont.draw(line, panel.x + 32, panel.y + panel.h - 32 - i * 40));
    batch.end();

    this.chefModeButton.render(shapes, batch, this.buttonFont);
    this.inventoryModeButton.render(shapes, batch, this.buttonFont);
    this.backButton.render(shapes, batch, this.bodyFont);
  }
}

class LevelSelectorScreen extends BackgroundScreen {
  constructor(game) {
    super(game, 'assets/images/bg1.png');
    this.titleFont = new BitmapFont(1.8);
    this.textFont = new BitmapFont(0.75);
    this.backButton = new Button(SCREEN_WIDTH * 0.03, SCREEN_HEIGHT * 0.04, 180, 52, 'BACK');
    this.levelButtons = [];
    for (let i = 0; i < MAX_LEVELS; i++) {
      const button = new RoundButton(0, 0, 0, { label: String(i + 1), imagePath: 'assets/images/planet.png' });
      button.setLabelScale(1.5);
      this.levelButtons.push(button);
    }
    this.layoutUi();
    game.playMenuMusic();
  }

  // runs every frame because a hovered RoundButton grows its own radius
  layoutUi() {
    const diameter = SCREEN_WIDTH * 0.08;
    const gap = SCREEN_WIDTH * 0.035;
    const startX = (SCREEN_WIDTH - (diameter * MAX_LEVELS + gap * (MAX_LEVELS - 1))) / 2;
    this.levelButtons.forEach((b, i) => {
      b.setPosition(startX + diameter / 2 + i * (diameter + gap), SCREEN_HEIGHT * 0.47);
      b.setRadius(diameter / 2);
    });
  }

  update() {
    this.layoutUi();
    const { x, y } = Input;
    this.backButton.updateHover(x, y);
    this.levelButtons.forEach((b, i) => {
      b.setEnabled(i + 1 <= this.game.highestUnlockedLevel);
      b.updateHover(x, y);
    });

    if (Input.leftJustPressed()) {
      if (this.backButton.isClicked(x, y)) {
        this.game.setScreen(new ModeSelectorScreen(this.game));
        return;
      }
      const level = this.levelButtons.findIndex((b) => b.isClicked(x, y)) + 1;
      if (level > 0) {
        this.game.setScreen(new GameScreen(this.game, level));
        return;
      }
    }
    if (Input.keyJustPressed('Escape')) this.game.setScreen(new ModeSelectorScreen(this.game));
    this.game.checkCheatActivated();
  }

  render(batch, shapes) {
    this.layoutUi();
    const centered = (font, text, y) => font.draw(text, (SCREEN_WIDTH - font.measure(text).width) / 2, y);

    batch.begin();
    this.backgroundSprite.draw();
    this.titleFont.setColor(Color.CYAN);
    centered(this.titleFont, 'SELECT LEVEL', SCREEN_HEIGHT * 0.93);
    this.textFont.setColor(Color.WHITE);
    centered(this.textFont, 'Beat a level to unlock the next one.', SCREEN_HEIGHT * 0.84);
    centered(this.textFont, `Unlocked: ${this.game.highestUnlockedLevel}/${MAX_LEVELS}`, SCREEN_HEIGHT * 0.79);
    batch.end();

    this.levelButtons.forEach((b) => b.render(shapes, batch, this.textFont));
    this.backButton.render(shapes, batch, this.textFont);
  }
}

class Slider {
  constructor(x, y, width, height) {
    this.x = x; this.y = y; this.width = width; this.height = height;
  }
  isHovered(mx, my) {
    return mx >= this.x - 20 && mx <= this.x + this.width + 20 && my >= this.y - 20 && my <= this.y + this.height + 20;
  }
  valueFromMouse(mx) { return MathUtils.clamp((mx - this.x) / this.width, 0, 1); }
  render(shapes, value, fillColor) {
    shapes.begin(Filled);
    shapes.setColor(0.14, 0.14, 0.18, 1);
    shapes.rect(this.x, this.y, this.width, this.height);
    shapes.setColor(fillColor);
    shapes.rect(this.x, this.y, this.width * value, this.height);
    shapes.setColor(Color.WHITE);
    shapes.circle(this.x + this.width * value, this.y + this.height / 2, 12);
    shapes.end();
  }
}

class OptionsScreen extends BackgroundScreen {
  constructor(game) {
    super(game, 'assets/images/bg1.png');
    this.titleFont = new BitmapFont(1.9);
    this.labelFont = new BitmapFont(0.82);

    const panelWidth = SCREEN_WIDTH * 0.56;
    const panelHeight = SCREEN_HEIGHT * 0.52;
    const panelX = (SCREEN_WIDTH - panelWidth) / 2;
    const panelY = SCREEN_HEIGHT * 0.23;
    this.left = panelX + panelWidth * 0.12;
    this.labelTop = panelY + panelHeight * 0.77;
    const sliderTop = panelY + panelHeight * 0.65;
    const slider = (row) => new Slider(this.left, sliderTop - 92 * row, panelWidth * 0.76, 18);
    this.masterSlider = slider(0);
    this.musicSlider = slider(1);
    this.sfxSlider = slider(2);

    this.backButton = new Button(SCREEN_WIDTH * 0.03, SCREEN_HEIGHT * 0.04, 180, 52, 'BACK');
    this.howToPlayButton = new Button(this.left, panelY + panelHeight * 0.08, panelWidth * 0.32, 96, 'HOW TO PLAY');
    game.playMenuMusic();
  }

  update() {
    const { x, y } = Input;
    const { game } = this;
    this.backButton.updateHover(x, y);
    this.howToPlayButton.updateHover(x, y);

    if (Input.leftPressed()) {
      if (this.masterSlider.isHovered(x, y)) game.setMasterVolume(this.masterSlider.valueFromMouse(x));
      else if (this.musicSlider.isHovered(x, y)) game.setMusicVolume(this.musicSlider.valueFromMouse(x));
      else if (this.sfxSlider.isHovered(x, y)) game.setSfxVolume(this.sfxSlider.valueFromMouse(x));
    }
    if (Input.leftJustPressed() && this.backButton.isClicked(x, y)) game.setScreen(new TitleScreen(game));
    if (Input.leftJustPressed() && this.howToPlayButton.isClicked(x, y)) game.setScreen(new TutorialScreen(game));
    if (Input.keyJustPressed('Escape')) game.setScreen(new TitleScreen(game));
  }

  render(batch, shapes) {
    const { game } = this;
    batch.begin();
    this.backgroundSprite.draw();
    this.titleFont.setColor(Color.CYAN);
    this.titleFont.draw('OPTIONS', (SCREEN_WIDTH - this.titleFont.measure('OPTIONS').width) / 2, SCREEN_HEIGHT * 0.92);

    this.labelFont.setColor(Color.WHITE);
    const percent = (v) => Math.round(v * 100) + '%';
    this.labelFont.draw('Master Volume: ' + percent(game.masterVolume), this.left, this.labelTop);
    this.labelFont.draw('Music Volume: ' + percent(game.musicVolume), this.left, this.labelTop - 92);
    this.labelFont.draw('SFX Volume: ' + percent(game.sfxVolume), this.left, this.labelTop - 184);
    batch.end();

    this.masterSlider.render(shapes, game.masterVolume, Color.SKY);
    this.musicSlider.render(shapes, game.musicVolume, Color.CYAN);
    this.sfxSlider.render(shapes, game.sfxVolume, Color.ORANGE);
    this.backButton.render(shapes, batch, this.labelFont);
    this.howToPlayButton.render(shapes, batch, this.labelFont);
  }
}

const TUTORIAL_LINES = [
  'Press ESC to open the in-game menu during a level.',
  'Press Ctrl + D to enable debug mode which displays hitboxes.',
  "A secret cheat code to unlock all levels is also given. Hope you've read Ali baba and the 40 thieves :)",
  'CHEF MODE',
  'Use mouse to pick up and place ingredients on counters and stove.',
  'Right-click to split stacks. Left-click to pick/place.',
  'Right-click the bun stack to get upper bun and Left-click it to get lower bun.',
  "Use the electromagnetic radiation stove to cook steak. Make sure not to overcook it, you won't find many customers for that.",
  'Serve alien customers by dragging the correct dish to their character.',
  'Serve the required number of customers before clock runs out.',
  'INVENTORY MODE',
  'The bucket moves with your mouse. Catch as many ingredients as you can.',
];

class TutorialScreen extends BackgroundScreen {
  constructor(game) {
    super(game, 'assets/images/bg1.png');
    this.titleFont = new BitmapFont(1.8);
    this.textFont = new BitmapFont(0.75);
    this.backButton = new Button(50, 50, 150, 50, 'BACK');
    game.playMenuMusic();
  }

  update() {
    this.backButton.updateHover(Input.x, Input.y);
    const back = Input.leftJustPressed() && this.backButton.isClicked(Input.x, Input.y);
    if (back || Input.keyJustPressed('Escape')) this.game.setScreen(new OptionsScreen(this.game));
  }

  render(batch, shapes) {
    batch.begin();
    this.backgroundSprite.draw();
    this.titleFont.setColor(Color.CYAN);
    this.titleFont.draw('HOW TO PLAY', 60, SCREEN_HEIGHT - 60);
    this.textFont.setColor(Color.WHITE);
    TUTORIAL_LINES.forEach((line, i) => {
      this.textFont.draw(line, 80, SCREEN_HEIGHT - 200 - i * (this.textFont.capHeight + 20));
    });
    batch.end();
    this.backButton.render(shapes, batch, this.textFont);
  }
}

// [text, gap below, colour, uses the title font]
const CREDIT_LINES = [
  ['CREDITS', 34, Color.CYAN, true],
  ['', 38, Color.WHITE, false],
  ['COSMIC CUISINE', 32, Color.CYAN, true],
  ['A Space Restaurant Management Game', 28, Color.WHITE, false],
  ['Developed with LibGDX', 44, Color.WHITE, false],
  ['DEVELOPER', 36, Color.CYAN, false],
  ['Muhammad Faizan Ali', 40, Color.GREEN, false],
  ['MUSIC COMPOSER', 36, Color.CYAN, false],
  ['Hans Zimmer', 36, Color.WHITE, false],
  ['Caretaker', 52, Color.WHITE, false],
  ['Graphics generated using gpt-image-2 and nano-banana AI Image models', 36, Color.WHITE, false],
  ['Huge thanks to the creator of www.remove.bg for making my life easier', 36, Color.WHITE, false],
  ['SPECIAL THANKS', 38, Color.CYAN, false],
  ['LibGDX Framework & Community', 28, Color.WHITE, false],
  ['LWJGL3 - Lightweight Java Game Library', 28, Color.WHITE, false],
  ['Thank you for playing!', 28, Color.WHITE, false],
];

class CreditsScreen extends BackgroundScreen {
  constructor(game) {
    super(game, 'assets/images/bg1.png');
    this.titleFont = new BitmapFont(1.8);
    this.textFont = new BitmapFont(0.75);
    this.backButton = new Button(50, 50, 150, 50, 'BACK');
    this.scrollOffset = 0;
    game.playMenuMusic();
  }

  update(deltaTime) {
    this.scrollOffset -= 50 * deltaTime;
    this.backButton.updateHover(Input.x, Input.y);
    const back = Input.leftJustPressed() && this.backButton.isClicked(Input.x, Input.y);
    if (back || Input.keyJustPressed('Escape')) this.game.setScreen(new TitleScreen(this.game));
  }

  render(batch, shapes) {
    const fontOf = (line) => (line[3] ? this.titleFont : this.textFont);
    batch.begin();
    this.backgroundSprite.draw();

    const totalHeight = CREDIT_LINES.reduce((sum, line) => sum + fontOf(line).capHeight + line[1], 0);
    let y = (SCREEN_HEIGHT + totalHeight) / 2 - this.scrollOffset - 40;
    for (const line of CREDIT_LINES) {
      const font = fontOf(line);
      font.setColor(line[2]);
      font.draw(line[0], (SCREEN_WIDTH - font.measure(line[0]).width) / 2, y);
      y -= font.capHeight + line[1];
    }
    batch.end();
    this.backButton.render(shapes, batch, this.textFont);
  }
}

class LevelCompleteScreen extends BackgroundScreen {
  constructor(game, completionTime, totalCustomers, customersSatisfied, levelComplete) {
    super(game, 'assets/images/bg1.png');
    this.completionTime = completionTime;
    this.totalCustomers = totalCustomers;
    this.customersSatisfied = customersSatisfied;
    this.satisfactionRate = totalCustomers > 0 ? (customersSatisfied * 100) / totalCustomers : 0;
    this.levelComplete = levelComplete;
    this.titleFont = new BitmapFont(1.9);
    this.textFont = new BitmapFont(0.68);
    this.continueButton = new RoundRectButton('CONTINUE');
    const width = SCREEN_WIDTH * 0.18;
    this.continueButton.setBounds((SCREEN_WIDTH - width) / 2, SCREEN_HEIGHT * 0.12, width, 58);
    game.playMenuMusic();
  }

  update() {
    this.continueButton.updateHover(Input.x, Input.y);
    const clicked = Input.leftJustPressed() && this.continueButton.isClicked(Input.x, Input.y);
    if (clicked || Input.keyJustPressed('Escape')) this.game.setScreen(new LevelSelectorScreen(this.game));
  }

  render(batch, shapes) {
    batch.begin();
    this.backgroundSprite.draw();
    const title = this.levelComplete ? 'LEVEL COMPLETED !' : 'TIME UP!';
    this.titleFont.setColor(this.levelComplete ? Color.GREEN : Color.RED);
    this.titleFont.draw(title, (SCREEN_WIDTH - this.titleFont.measure(title).width) / 2, SCREEN_HEIGHT * 0.76);

    this.textFont.setColor(Color.WHITE);
    [
      `Completion Time: ${this.completionTime.toFixed(1)}s`,
      `Total Customers: ${this.totalCustomers}`,
      `Customers Satisfied: ${this.customersSatisfied}`,
      `Satisfiability Rate: ${this.satisfactionRate.toFixed(1)}%`,
    ].forEach((line, i) => this.textFont.draw(line, SCREEN_WIDTH * 0.28, SCREEN_HEIGHT * 0.62 - 42 * i));
    batch.end();

    this.continueButton.render(shapes, batch, this.textFont);
  }
}
