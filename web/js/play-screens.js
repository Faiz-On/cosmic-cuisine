// Port of GameScreen (chef mode) and InventoryModeScreen

// The ESC menu, which both modes share.
class PauseMenu {
  constructor(game) {
    this.game = game;
    this.open = false;
    this.optionsOpen = false;
    this.optionsBtn = new RoundRectButton('OPTIONS');
    this.resumeBtn = new RoundRectButton('RESUME');
    this.quitBtn = new RoundRectButton('QUIT');

    const w = SCREEN_WIDTH * 0.30;
    const h = SCREEN_HEIGHT * 0.5;
    const x = (SCREEN_WIDTH - w) / 2;
    const y = (SCREEN_HEIGHT - h) / 2;
    this.panel = { x, y, w, h };
    const btnW = w * 0.66;
    const btnH = h * 0.12;
    [this.optionsBtn, this.resumeBtn, this.quitBtn].forEach((b, i) => {
      b.setBounds(x + (w - btnW) / 2, y + h * 0.65 - i * (btnH + h * 0.06), btnW, btnH);
    });
  }

  handleEscape() {
    if (this.optionsOpen) this.optionsOpen = false;
    else this.open = !this.open;
  }

  toggle() {
    this.open = !this.open;
    if (!this.open) this.optionsOpen = false;
  }

  render(shapes, batch, font) {
    const buttons = [this.resumeBtn, this.optionsBtn, this.quitBtn];
    buttons.forEach((b) => b.render(shapes, batch, font));
    buttons.forEach((b) => b.updateHover(Input.x, Input.y));

    if (Input.leftJustPressed()) {
      if (this.resumeBtn.isClicked(Input.x, Input.y)) this.open = false;
      else if (this.optionsBtn.isClicked(Input.x, Input.y)) this.optionsOpen = !this.optionsOpen;
      else if (this.quitBtn.isClicked(Input.x, Input.y)) this.game.setScreen(new TitleScreen(this.game));
    }
    if (this.optionsOpen) this.renderVolume(shapes, batch, font);
  }

  renderVolume(shapes, batch, font) {
    const { panel, game } = this;
    const x = panel.x + panel.w * 0.12;
    const y = panel.y + panel.h * 0.6 + 125;
    const w = panel.w * 0.76;
    const h = 16;
    shapes.begin(Filled);
    shapes.setColor(0.12, 0.12, 0.12, 1);
    shapes.rect(x, y, w, h);
    shapes.setColor(Color.CYAN);
    shapes.rect(x, y, w * game.masterVolume, h);
    shapes.setColor(Color.WHITE);
    shapes.circle(x + w * game.masterVolume, y + h / 2, 10);
    shapes.end();

    const mouseOn = Input.x >= x - 24 && Input.x <= x + w + 24 && Input.y >= y - 24 && Input.y <= y + h + 24;
    if (mouseOn && Input.leftPressed()) game.setMasterVolume((Input.x - x) / w);

    batch.begin();
    font.setColor(Color.WHITE);
    font.draw(`Volume: ${Math.round(game.masterVolume * 100)}%`, x, panel.y + panel.h * 0.78 + 100);
    batch.end();
  }
}

// ---------- chef mode ----------

const LEVEL_DURATION = 300;
const BGM_A2_VOLUME = 0.1;
const STOVE_COOK_TIME = 4;
const OVERCOOKED_TIME = 8;
const MAX_STOVE_ITEMS = 4;

function inRect(px, py, r) {
  return px >= r.x && px <= r.x + r.w && py >= r.y && py <= r.y + r.h;
}

class GameScreen extends BackgroundScreen {
  constructor(game, levelNumber) {
    super(game, 'assets/images/levelbg.jpeg');
    this.levelNumber = levelNumber;
    this.maxCustomersPerLevel = Math.round(MathUtils.lerp(6, 10, (levelNumber - 1) / 9));
    this.orderManager = new OrderManager();
    this.customerManager = new CustomerManager(Math.round(MathUtils.lerp(2, 6, (levelNumber - 1) / 9)));
    this.elapsedTime = 0;
    this.totalCustomersSpawned = 0;
    this.customersSatisfied = 0;
    this.previousCustomerCount = 0;
    this.heldEntity = null;
    this.stoveItems = []; // { edible, cookTime }
    this.debugLines = false;

    game.stopMenuMusic();
    this.bgm = new Music('assets/music/A2.mp3');
    this.updateBgmVolume();
    this.bgm.play();
    this.satisfiedSound = new Sound('assets/music/satisfied.mp3');

    this.smallFont = new BitmapFont(0.60);
    this.menuButton = new RoundButton(0, 0, 0, { iconMenu: true });
    this.menu = new PauseMenu(game);

    const sprite = (name, x, y, w, h) => {
      const s = new Sprite(Textures.get(`assets/images/${name}.png`));
      s.setSize(SCREEN_WIDTH * w, SCREEN_HEIGHT * h);
      s.setPosition(x, y);
      return s;
    };
    this.glassesSprite = sprite('glasses', SCREEN_WIDTH - 550, 220, 0.12, 0.21);
    this.cheeseStackSprite = sprite('cheeseStack', 0, 200, 0.06, 0.1);
    this.bunStackSprite = sprite('bunStack', 110, 300, 0.08, 0.11);
    this.steakStackSprite = sprite('steakStack', SCREEN_WIDTH - 210, 320, 0.08, 0.11);

    const menuRadius = SCREEN_HEIGHT * 0.03;
    const clockRadius = menuRadius * 1.82;
    this.clock = {
      x: SCREEN_WIDTH * 0.06 + menuRadius + clockRadius * 1.35,
      y: SCREEN_HEIGHT * 0.915,
      radius: clockRadius,
    };

    const binW = SCREEN_WIDTH * 0.08 - 30;
    this.bin = { x: SCREEN_WIDTH - 3 * binW + 20, y: 0, w: binW, h: 150 };
    this.juicer = { x: SCREEN_WIDTH * 0.750 - 75, y: SCREEN_HEIGHT * 0.5 - 100, w: 150, h: 225 };

    const slotW = SCREEN_WIDTH * 0.12;
    const slotH = SCREEN_HEIGHT * 0.14;
    const gap = SCREEN_WIDTH * 0.015;
    this.stove = { x: SCREEN_WIDTH * 0.215, y: SCREEN_HEIGHT * 0.28, w: slotW * 1.3, h: slotH * 1.67 };

    // two counters by two, the upper row sits 25px to the right
    const startX = (SCREEN_WIDTH - (slotW * 2 + gap)) / 2 + 50;
    const startY = (SCREEN_HEIGHT - (slotH * 2 + gap)) / 2 - 80;
    this.counterSlots = [[25, 1], [slotW + gap + 25, 1], [0, 0], [slotW + gap, 0]].map(([dx, row]) => {
      const slot = new CounterSlot();
      slot.setBounds(startX + dx, startY + row * (slotH + gap), slotW, slotH);
      return slot;
    });
    this.layoutMenuButton();
  }

  // runs every frame because a hovered RoundButton grows its own radius
  layoutMenuButton() {
    this.menuButton.setPosition(SCREEN_WIDTH * 0.06, SCREEN_HEIGHT * 0.915);
    this.menuButton.setRadius(SCREEN_HEIGHT * 0.03);
  }

  updateBgmVolume() {
    this.bgm.setVolume(this.game.masterVolume * this.game.musicVolume * BGM_A2_VOLUME);
  }

  sfxVolume() { return this.game.masterVolume * this.game.sfxVolume; }

  layoutCounterEntity(slot) {
    const { entity } = slot;
    entity.setPosition(
      slot.x + (slot.width - entity.getRenderWidth()) / 2,
      slot.y + (slot.height - entity.getRenderHeight()) / 2);
  }

  getCounterSlotAt(x, y) {
    return this.counterSlots.find((slot) => slot.contains(x, y)) || null;
  }

  getCounterSlotByEntityHit(x, y) {
    return this.counterSlots.find((slot) =>
      slot.entity !== null && slot.entity.ingredients.some((e) => e.sprite.contains(x, y))) || null;
  }

  placeHeldEntityOnSlot(slot) {
    if (slot.isEmpty()) {
      slot.setEntity(this.heldEntity);
    } else if (slot.entity.canStack() && this.heldEntity.canStack()) {
      slot.entity.addAll(this.heldEntity);
    } else {
      return;
    }
    this.layoutCounterEntity(slot);
    this.heldEntity = null;
  }

  pickupFromSlot(slot, splitTop) {
    if (slot.isEmpty()) return false;
    if (!splitTop || slot.entity.size <= 1) {
      this.heldEntity = slot.takeEntity();
      return true;
    }
    this.heldEntity = new IngredientStack(slot.entity.removeTop());
    this.layoutCounterEntity(slot);
    return true;
  }

  startStoveCooking() {
    const items = this.heldEntity.ingredients;
    // only raw and cooked steaks can go on the stove
    if (!items.every((e) => e instanceof Steak || e instanceof CookedSteak)) return;
    if (this.stoveItems.length + items.length > MAX_STOVE_ITEMS) return;
    items.forEach((edible) => this.stoveItems.push({ edible, cookTime: 0 }));
    this.heldEntity = null;
    this.layoutStoveItems();
  }

  layoutStoveItems() {
    this.stoveItems.forEach((item, i) => item.edible.setPosition(this.stove.x + 12, this.stove.y + 12 + i * 50));
  }

  updateStoveCooking(deltaTime) {
    let changed = false;
    for (const item of this.stoveItems) {
      item.cookTime += deltaTime;
      if (item.cookTime >= OVERCOOKED_TIME) {
        if (!(item.edible instanceof OvercookedSteak)) {
          item.edible = new OvercookedSteak();
          changed = true;
        }
      } else if (item.cookTime >= STOVE_COOK_TIME && item.edible instanceof Steak) {
        item.edible = new CookedSteak();
        changed = true;
      }
    }
    if (changed) this.layoutStoveItems();
  }

  update(deltaTime) {
    this.layoutMenuButton();

    if (!this.menu.open) {
      this.elapsedTime += deltaTime;
      if (this.elapsedTime >= LEVEL_DURATION) {
        this.elapsedTime = LEVEL_DURATION;
        this.finishLevel(false);
        return;
      }

      this.customerManager.update(deltaTime, this.orderManager, this.maxCustomersPerLevel,
        this.totalCustomersSpawned, this.sfxVolume());
      const count = this.customerManager.customers.length;
      if (count > this.previousCustomerCount) this.totalCustomersSpawned += count - this.previousCustomerCount;
      this.previousCustomerCount = count;

      // same as the Java game: the level ends when the last customer arrives, not when they are served
      if (this.totalCustomersSpawned >= this.maxCustomersPerLevel) {
        this.finishLevel(true);
        return;
      }
    }

    const { x, y } = Input;
    const leftClicked = Input.leftJustPressed();
    this.menuButton.updateHover(x, y);

    if (!this.menu.open) {
      this.updateStoveCooking(deltaTime);
      if (leftClicked) this.handleLeftClick(x, y);
      if (Input.rightJustPressed() && this.heldEntity === null) this.handleRightClick(x, y);
    }

    if (this.heldEntity) {
      const { sprite } = this.heldEntity.peekTop();
      this.heldEntity.setPosition(x - sprite.width / 2, y - sprite.height / 2);
    }

    if (Input.keyJustPressed('Escape')) this.menu.handleEscape();
    const ctrl = Input.keyPressed('ControlLeft') || Input.keyPressed('ControlRight');
    if (ctrl && Input.keyJustPressed('KeyD')) this.debugLines = !this.debugLines;
    if (leftClicked && this.menuButton.isClicked(x, y)) this.menu.toggle();
    if (leftClicked && inRect(x, y, this.bin)) this.heldEntity = null;
  }

  handleLeftClick(x, y) {
    let handled = false;

    if (this.heldEntity === null && this.glassesSprite.contains(x, y)) {
      this.heldEntity = new IngredientStack(new EmptyGlass());
      handled = true;
    }

    if (this.heldEntity !== null && inRect(x, y, this.juicer) && this.heldEntity.peekTop() instanceof EmptyGlass) {
      this.heldEntity = new IngredientStack(new FilledGlass());
    }

    if (this.heldEntity === null) {
      const slot = this.getCounterSlotByEntityHit(x, y) || this.getCounterSlotAt(x, y);
      if (slot) {
        handled = this.pickupFromSlot(slot, false);
      } else if (inRect(x, y, this.stove)) {
        const item = this.stoveItems.findLast((i) => i.edible.sprite.contains(x, y));
        if (item) {
          this.stoveItems.splice(this.stoveItems.indexOf(item), 1);
          this.heldEntity = new IngredientStack(item.edible);
          this.layoutStoveItems();
          handled = true;
        }
      } else {
        const source = [
          [this.steakStackSprite, Steak],
          [this.cheeseStackSprite, Cheese],
          [this.bunStackSprite, LowerBun],
        ].find(([sprite]) => sprite.contains(x, y));
        if (source) {
          this.heldEntity = new IngredientStack(new source[1]());
          handled = true;
        }
      }
    }

    // put down whatever was already in hand
    if (this.heldEntity === null || handled) return;
    if (this.customerManager.getCustomerAt(x, y)) {
      const before = this.customerManager.customers.length;
      if (this.customerManager.tryServeCustomer(x, y, this.heldEntity, this.orderManager)) {
        if (this.customerManager.customers.length < before) {
          this.customersSatisfied++;
          this.satisfiedSound.play(this.sfxVolume());
        }
        this.heldEntity = null;
      }
    } else if (inRect(x, y, this.stove)) {
      this.startStoveCooking();
    } else {
      const slot = this.getCounterSlotAt(x, y);
      if (slot) this.placeHeldEntityOnSlot(slot);
    }
  }

  handleRightClick(x, y) {
    const slot = this.getCounterSlotAt(x, y);
    if (slot) this.pickupFromSlot(slot, true);
    else if (this.bunStackSprite.contains(x, y)) this.heldEntity = new IngredientStack(new UpperBun());
  }

  finishLevel(levelCompleted) {
    if (levelCompleted) this.game.unlockLevel(this.levelNumber + 1);
    this.game.setScreen(new LevelCompleteScreen(this.game, this.elapsedTime, this.totalCustomersSpawned,
      this.customersSatisfied, levelCompleted));
  }

  render(batch, shapes) {
    this.layoutMenuButton();
    this.updateBgmVolume();

    batch.begin();
    this.backgroundSprite.draw();
    this.glassesSprite.draw();
    this.cheeseStackSprite.draw();
    this.bunStackSprite.draw();
    this.steakStackSprite.draw();
    for (const slot of this.counterSlots) {
      if (slot.entity) slot.entity.ingredients.forEach((e) => e.sprite.draw());
    }
    this.stoveItems.forEach((item) => item.edible.sprite.draw());
    this.customerManager.render(batch, this.orderManager);
    if (this.heldEntity) this.heldEntity.ingredients.forEach((e) => e.sprite.draw());
    batch.end();

    if (this.debugLines) this.renderDebugLines(shapes);
    this.menuButton.render(shapes, batch, this.smallFont);
    this.renderClock(shapes);

    if (this.menu.open) {
      const { panel } = this.menu;
      gl.enableBlend();
      shapes.begin(Filled);
      shapes.setColor(0.25, 0.12, 0.05, 0.50);
      shapes.rect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
      shapes.setColor(0.18, 0.12, 0.08, 0.25);
      shapes.rect(panel.x, panel.y, panel.w, panel.h);
      shapes.end();
      this.menu.render(shapes, batch, this.smallFont);
    }
  }

  renderClock(shapes) {
    const { x, y, radius } = this.clock;
    const progress = MathUtils.clamp(this.elapsedTime / LEVEL_DURATION, 0, 1);

    shapes.begin(Filled);
    shapes.setColor(0.06, 0.06, 0.08, 0.88);
    shapes.circle(x, y, radius);
    if (progress > 0) {
      shapes.setColor(LEVEL_DURATION - this.elapsedTime <= 10 ? Color.RED : Color.GREEN);
      const segments = Math.max(30, Math.trunc(progress * 90));
      const points = [[x, y]];
      for (let i = 0; i <= segments; i++) {
        const a = Math.PI / 2 - (i / segments) * progress * Math.PI * 2;
        points.push([x + radius * Math.cos(a), y + radius * Math.sin(a)]);
      }
      shapes.polygon(points);
    }
    shapes.end();

    shapes.begin(Line);
    shapes.setColor(Color.WHITE);
    shapes.circle(x, y, radius);
    shapes.end();
    gl.blend = false; // Java opens and closes a SpriteBatch here
  }

  renderDebugLines(shapes) {
    const outline = (color, r) => {
      shapes.setColor(color);
      shapes.rect(r.x, r.y, r.w === undefined ? r.width : r.w, r.h === undefined ? r.height : r.h);
    };
    shapes.begin(Line);
    outline(Color.YELLOW, this.juicer);
    outline(Color.ORANGE, this.stove);
    this.counterSlots.forEach((slot) => outline(Color.SKY, slot));
    outline(Color.FIREBRICK, this.bin);
    outline(Color.ORANGE, this.cheeseStackSprite);
    outline(Color.LIME, this.bunStackSprite);
    outline(Color.PURPLE, this.steakStackSprite);
    shapes.end();
  }

  dispose() {
    this.bgm.stop();
    this.satisfiedSound.dispose();
    this.customerManager.dispose();
  }
}

// ---------- inventory mode ----------

const EVENT_DURATION_MIN = 6;
const EVENT_DURATION_MAX = 10;
const SPAWN_INTERVAL_MIN = 0.55;
const SPAWN_INTERVAL_MAX = 1.1;

const FOOD_KINDS = [
  ['steak', SCREEN_WIDTH * 0.07, SCREEN_HEIGHT * 0.05],
  ['cookedSteak', SCREEN_WIDTH * 0.07, SCREEN_HEIGHT * 0.05],
  ['overcookedSteak', SCREEN_WIDTH * 0.07, SCREEN_HEIGHT * 0.05],
  ['cheese', SCREEN_WIDTH * 0.10, SCREEN_HEIGHT * 0.07],
  ['lowerBun', SCREEN_WIDTH * 0.08, SCREEN_HEIGHT * 0.08],
  ['upperBun', SCREEN_WIDTH * 0.08, SCREEN_HEIGHT * 0.08],
  ['emptyGlass', 100, 100],
];

class InventoryModeScreen extends BackgroundScreen {
  constructor(game) {
    super(game, 'assets/images/bg1.png');
    this.hudFont = new BitmapFont(0.84);
    this.smallFont = new BitmapFont(0.64);
    this.backButton = new Button(SCREEN_WIDTH * 0.03, SCREEN_HEIGHT * 0.04, 180, 52, 'BACK');
    this.menuButton = new RoundButton(0, 0, 0, { iconMenu: true });
    this.menu = new PauseMenu(game);
    this.bucketSprite = new Sprite(Textures.get('assets/images/bucket.png'));
    this.bucketSprite.setSize(SCREEN_WIDTH * 0.15, SCREEN_HEIGHT * 0.20);
    this.bucketSprite.setPosition(0, SCREEN_HEIGHT * 0.05);
    this.fallingFoods = [];
    this.gravityMode = 'NORMAL';
    this.caughtCount = 0;
    this.missedCount = 0;
    this.layoutMenuButton();
    this.pickNewGravityMode();

    this.bgm = new Music('assets/music/A3.mp3');
    this.updateBgmVolume();
    this.bgm.play();
  }

  layoutMenuButton() {
    this.menuButton.setPosition(SCREEN_WIDTH * 0.04, SCREEN_HEIGHT * 0.915);
    this.menuButton.setRadius(SCREEN_HEIGHT * 0.03);
  }

  updateBgmVolume() {
    this.bgm.setVolume(this.game.masterVolume * this.game.musicVolume * 0.25);
  }

  update(deltaTime) {
    this.layoutMenuButton();
    this.updateBgmVolume();

    const { x, y } = Input;
    const leftClicked = Input.leftJustPressed();
    this.backButton.updateHover(x, y);
    this.menuButton.updateHover(x, y);

    if (leftClicked && this.backButton.isClicked(x, y)) {
      this.game.setScreen(new ModeSelectorScreen(this.game));
      return;
    }
    if (Input.keyJustPressed('Escape')) {
      this.menu.handleEscape();
      return;
    }
    this.game.checkCheatActivated();
    if (leftClicked && this.menuButton.isClicked(x, y)) this.menu.toggle();
    if (this.menu.open) return;

    const bucket = this.bucketSprite;
    bucket.x = MathUtils.clamp(x - bucket.width / 2, 0, SCREEN_WIDTH - bucket.width);

    this.gravityTimer -= deltaTime;
    if (this.gravityTimer <= 0) this.pickNewGravityMode();

    this.spawnTimer -= deltaTime;
    if (this.spawnTimer <= 0) {
      this.spawnFood();
      this.spawnTimer = this.getSpawnInterval();
    }
    this.updateFoods(deltaTime);
  }

  pickNewGravityMode() {
    this.gravityTimer = MathUtils.randomRange(EVENT_DURATION_MIN, EVENT_DURATION_MAX);
    if (this.caughtCount === 0 && this.missedCount === 0) {
      // the first mode is always normal gravity
      this.gravityMode = 'NORMAL';
      this.spawnTimer = this.getSpawnInterval();
      return;
    }
    const roll = MathUtils.randomInt(100);
    this.gravityMode = roll < 25 ? 'ZERO' : roll < 60 ? 'STRONG' : 'NORMAL';
  }

  getSpawnInterval() {
    switch (this.gravityMode) {
      case 'ZERO': return MathUtils.randomRange(SPAWN_INTERVAL_MAX, SPAWN_INTERVAL_MAX + 0.45);
      case 'STRONG': return MathUtils.randomRange(SPAWN_INTERVAL_MIN, 0.85);
      default: return MathUtils.randomRange(0.75, SPAWN_INTERVAL_MAX);
    }
  }

  spawnFood() {
    const [name, width, height] = FOOD_KINDS[MathUtils.randomInt(FOOD_KINDS.length - 1)];
    const food = new Sprite(Textures.get(`assets/images/${name}.png`));
    food.setSize(width, height);
    food.setPosition(MathUtils.randomRange(40, SCREEN_WIDTH - width - 40), SCREEN_HEIGHT + 20);
    switch (this.gravityMode) {
      case 'ZERO':
        food.vy = MathUtils.randomRange(45, 85);
        food.gravity = 0;
        food.vx = MathUtils.randomRange(-90, 90);
        break;
      case 'STRONG':
        food.vy = MathUtils.randomRange(130, 190);
        food.gravity = MathUtils.randomRange(800, 980);
        food.vx = MathUtils.randomRange(-35, 35);
        break;
      default:
        food.vy = MathUtils.randomRange(95, 140);
        food.gravity = MathUtils.randomRange(420, 560);
        food.vx = MathUtils.randomRange(-55, 55);
    }
    this.fallingFoods.push(food);
  }

  updateFoods(deltaTime) {
    const bucket = this.bucketSprite;
    this.fallingFoods = this.fallingFoods.filter((food) => {
      if (this.gravityMode === 'ZERO') {
        // food floats sideways and stops falling
        food.x += food.vx * deltaTime;
        food.vx *= 0.998;
      } else {
        food.vy += food.gravity * deltaTime;
        food.y -= food.vy * deltaTime;
        food.x += food.vx * deltaTime;
      }

      if (food.x < 0) {
        food.x = 0;
        food.vx = Math.abs(food.vx) * 0.7;
      } else if (food.x + food.width > SCREEN_WIDTH) {
        food.x = SCREEN_WIDTH - food.width;
        food.vx = -Math.abs(food.vx) * 0.7;
      }

      const caught = food.x < bucket.x + bucket.width && food.x + food.width > bucket.x
        && food.y < bucket.y + bucket.height && food.y + food.height > bucket.y;
      if (caught) {
        this.caughtCount++;
        return false;
      }
      if (food.y + food.height < 0) {
        this.missedCount++;
        return false;
      }
      return true;
    });
  }

  render(batch, shapes) {
    this.layoutMenuButton();

    batch.begin();
    this.backgroundSprite.draw();
    this.fallingFoods.forEach((food) => food.draw());
    this.bucketSprite.draw();
    this.hudFont.setColor(Color.WHITE);
    this.hudFont.draw('Caught: ' + this.caughtCount, 125, SCREEN_HEIGHT - 50);
    this.hudFont.draw('Missed: ' + this.missedCount, 125, SCREEN_HEIGHT - 100);
    this.hudFont.draw('Gravity: ' + this.gravityMode, SCREEN_WIDTH - 480, SCREEN_HEIGHT - 50);
    this.hudFont.draw(`Next shift in ${Math.max(0, this.gravityTimer).toFixed(1)}s`, SCREEN_WIDTH - 480, SCREEN_HEIGHT - 100);
    batch.end();

    this.backButton.render(shapes, batch, this.smallFont);
    this.menuButton.render(shapes, batch, this.smallFont);
    if (this.menu.open) {
      gl.enableBlend();
      this.menu.render(shapes, batch, this.smallFont);
    }
  }

  dispose() { this.bgm.stop(); }
}
