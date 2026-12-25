// Port of com.cosmicuisine.manager

const FREQUENT_MENU_WEIGHT = 0.75;

// menus 1-8 are the frequent ones, 9-16 the rare ones. Recipes go from bottom to top.
const RECIPES = {
  1: [FilledGlass],
  2: [LowerBun, Steak, UpperBun],
  3: [LowerBun, CookedSteak, Cheese, UpperBun],
  4: [LowerBun, OvercookedSteak, Cheese, UpperBun],
  5: [LowerBun, OvercookedSteak, UpperBun],
  6: [LowerBun, CookedSteak, UpperBun],
  7: [LowerBun, Steak, OvercookedSteak, UpperBun],
  8: [LowerBun, Steak, Cheese, UpperBun],
  9: [LowerBun, Steak, OvercookedSteak, Steak, UpperBun],
  10: [LowerBun, OvercookedSteak, Steak, OvercookedSteak, Cheese, UpperBun],
  11: [LowerBun, OvercookedSteak, CookedSteak, OvercookedSteak, Cheese, UpperBun],
  12: [LowerBun, OvercookedSteak, CookedSteak, UpperBun],
  13: [LowerBun, OvercookedSteak, CookedSteak, Steak, UpperBun],
  14: [LowerBun, Steak, CookedSteak, Steak, Cheese, UpperBun],
  15: [LowerBun, CookedSteak, Steak, CookedSteak, UpperBun],
  16: [LowerBun, CookedSteak, Steak, CookedSteak, Cheese, UpperBun],
};

class OrderManager {
  createRandomOrderIds() {
    const roll = MathUtils.randomInt(99);
    const orderCount = roll < 50 ? 1 : roll < 90 ? 2 : 3;
    const orderIds = [];
    for (let i = 0; i < orderCount; i++) orderIds.push(this.pickRandomMenuId(orderIds));
    return orderIds;
  }

  pickRandomMenuId(excludedIds) {
    const first = MathUtils.random() < FREQUENT_MENU_WEIGHT ? 1 : 9;
    const available = [];
    for (let id = first; id < first + 8; id++) {
      if (!excludedIds.includes(id)) available.push(id);
    }
    return available[MathUtils.randomInt(available.length - 1)];
  }

  matchesRecipe(stack, recipe) {
    return stack.size === recipe.length && stack.ingredients.every((e, i) => e instanceof recipe[i]);
  }

  findMatchingMenuId(stack, possibleMenuIds) {
    const match = possibleMenuIds.find((id) => this.matchesRecipe(stack, RECIPES[id]));
    return match === undefined ? null : match;
  }

  getMenuTexture(menuId) { return Textures.get(`assets/images/menu${menuId}.png`); }
}

class CustomerManager {
  constructor(maxCustomer) {
    this.maxCustomer = maxCustomer;
    this.customers = [];
    this.customerTextures = {
      0: Textures.get('assets/images/plorp.png'),
      1: Textures.get('assets/images/glorp.png'),
      2: Textures.get('assets/images/ylorp.png'),
    };
    this.spawnSound = new Sound('assets/music/spawns.mp3');
    this.disappointedSound = new Sound('assets/music/disappointed.mp3');
    this.lastCustomerTimer = 0;
    this.secondTimer = 0;
  }

  update(deltaTime, orderManager, maxCustomersPerLevel, totalCustomersSpawned, sfxVolume) {
    if (this.customers.length < this.maxCustomer) this.lastCustomerTimer += deltaTime;
    this.secondTimer += deltaTime;

    for (let i = this.customers.length - 1; i >= 0; i--) {
      this.customers[i].update(deltaTime);
      if (this.customers[i].isTimedOut()) {
        this.customers.splice(i, 1);
        this.lastCustomerTimer = 0;
        this.disappointedSound.play(sfxVolume);
      }
    }

    if (this.customers.length >= this.maxCustomer || totalCustomersSpawned >= maxCustomersPerLevel) return;

    // one spawn roll per second
    while (this.secondTimer >= 1) {
      this.secondTimer -= 1;
      if (this.lastCustomerTimer >= 5 || MathUtils.random() < 0.2) {
        this.spawnCustomer(orderManager, sfxVolume);
        break;
      }
    }
  }

  getCustomerAt(x, y) {
    for (let i = this.customers.length - 1; i >= 0; i--) {
      if (this.customers[i].contains(x, y)) return this.customers[i];
    }
    return null;
  }

  tryServeCustomer(x, y, heldEntity, orderManager) {
    const customer = this.getCustomerAt(x, y);
    if (!customer) return false;
    const menuId = orderManager.findMatchingMenuId(heldEntity, customer.orderIds);
    if (menuId === null) return false;

    if (!customer.removeServedOrder(menuId)) {
      this.customers.splice(this.customers.indexOf(customer), 1);
    }
    this.lastCustomerTimer = 0;
    return true;
  }

  spawnCustomer(orderManager, sfxVolume) {
    // Same as the Java game: type 3 has no texture, so about 1 customer in 9 is invisible
    // and can't be served, while type 0 (plorp) never appears.
    const roll = MathUtils.randomInt(100);
    const customerType = roll < 50 ? 1 : roll < 90 ? 2 : 3;
    const orderIds = orderManager.createRandomOrderIds();

    const texture = this.customerTextures[customerType];
    const sprite = texture ? new Sprite(texture) : null;
    const spriteWidth = SCREEN_WIDTH * 0.06;
    const spriteHeight = SCREEN_HEIGHT * 0.13;
    if (sprite) sprite.setSize(spriteWidth, spriteHeight);

    let x = 200;
    let y = SCREEN_HEIGHT * 0.6;
    for (let i = 0; i < 25; i++) {
      const candidateX = MathUtils.randomRange(200, SCREEN_WIDTH - 200 - spriteWidth);
      const candidateY = MathUtils.randomRange(SCREEN_HEIGHT * 0.6, SCREEN_HEIGHT - 50 - spriteHeight);
      if (!this.isSpawnOccupied(candidateX, candidateY)) {
        x = candidateX;
        y = candidateY;
        break;
      }
    }

    const baseWaitTime = customerType === 0 ? 15 : customerType === 1 ? 25 : 35;
    const maxWaitTime = baseWaitTime * Math.max(1, orderIds.length);
    this.customers.push(new Customer(x, y, customerType, sprite, orderIds, maxWaitTime));
    this.spawnSound.play(sfxVolume);
    this.secondTimer = 0;
  }

  isSpawnOccupied(x, y) {
    return this.customers.some((customer) => {
      if (Math.hypot(customer.x - x, customer.y - y) < 100) return true;
      if (!customer.sprite) return false;
      const b = this.bubbleBounds(customer);
      return x >= b.x && x <= b.x + b.width && y >= b.y && y <= b.y + b.height;
    });
  }

  bubbleBounds(customer) {
    const { sprite, orderIds } = customer;
    const width = orderIds.length * 100 + (orderIds.length + 1) * 8;
    const height = 80 + 8 * 2;
    return {
      x: Math.min(SCREEN_WIDTH - width - 20, sprite.x + sprite.width + 18),
      y: Math.min(SCREEN_HEIGHT - height - 20, sprite.y + sprite.height - height * 0.2),
      width,
      height,
    };
  }

  render(batch, orderManager) {
    for (const customer of this.customers) {
      if (!customer.sprite) continue;
      customer.sprite.draw();
      this.renderOrderBubble(batch, customer, orderManager);
    }
  }

  renderOrderBubble(batch, customer, orderManager) {
    const b = this.bubbleBounds(customer);
    const progress = 1 - MathUtils.clamp(customer.waitTime / customer.maxWaitTime, 0, 1);

    batch.setColor(Color.WHITE);
    batch.draw(WHITE_PIXEL, b.x, b.y, b.width, b.height);
    // green part shrinks as the customer loses patience
    batch.setColor(new Color(0, 1, 0, 0.88));
    batch.draw(WHITE_PIXEL, b.x, b.y, b.width * progress, b.height);

    batch.setColor(Color.WHITE);
    customer.orderIds.forEach((id, i) => {
      batch.draw(orderManager.getMenuTexture(id), b.x + 8 + i * 108, b.y + 8, 100, 80);
    });
  }

  dispose() {
    this.spawnSound.dispose();
    this.disappointedSound.dispose();
  }
}
