// Port of com.cosmicuisine.item, com.cosmicuisine.entity and CounterSlot

class Edible {
  constructor(imagePath, width, height, canStack) {
    this.sprite = new Sprite(Textures.get(imagePath));
    this.sprite.setSize(width, height);
    this.canStack = canStack;
  }
  setPosition(x, y) { this.sprite.setPosition(x, y); }
}

class Steak extends Edible {
  constructor() { super('assets/images/steak.png', SCREEN_WIDTH * 0.07, SCREEN_HEIGHT * 0.05, true); }
}
class CookedSteak extends Edible {
  constructor() { super('assets/images/cookedSteak.png', SCREEN_WIDTH * 0.07, SCREEN_HEIGHT * 0.05, true); }
}
class OvercookedSteak extends Edible {
  constructor() { super('assets/images/overcookedSteak.png', SCREEN_WIDTH * 0.07, SCREEN_HEIGHT * 0.05, true); }
}
class Cheese extends Edible {
  constructor() { super('assets/images/cheese.png', SCREEN_WIDTH * 0.10, SCREEN_HEIGHT * 0.07, true); }
}
class LowerBun extends Edible {
  constructor() { super('assets/images/lowerBun.png', SCREEN_WIDTH * 0.08, SCREEN_HEIGHT * 0.08, true); }
}
class UpperBun extends Edible {
  constructor() { super('assets/images/upperBun.png', SCREEN_WIDTH * 0.08, SCREEN_HEIGHT * 0.08, true); }
}
class EmptyGlass extends Edible {
  constructor() { super('assets/images/emptyGlass.png', 100, 100, false); }
}
class FilledGlass extends Edible {
  constructor() { super('assets/images/filledGlass.png', 100, 100, false); }
}

const VERTICAL_GAP_COMPENSATION = 35;
const MIN_VERTICAL_STEP = 4;

class IngredientStack {
  constructor(first) {
    this.ingredients = [];
    this.x = 0;
    this.y = 0;
    if (first) this.add(first);
  }

  get size() { return this.ingredients.length; }
  isEmpty() { return this.size === 0; }
  peekTop() { return this.isEmpty() ? null : this.ingredients[this.size - 1]; }
  canStack() { return !this.isEmpty() && this.peekTop().canStack; }

  add(edible) {
    this.ingredients.push(edible);
    this.relayout();
  }

  addAll(other) {
    this.ingredients.push(...other.ingredients);
    this.relayout();
  }

  removeTop() {
    const removed = this.ingredients.pop();
    this.relayout();
    return removed;
  }

  setPosition(x, y) {
    this.x = x;
    this.y = y;
    this.relayout();
  }

  static step(edible) {
    return Math.max(MIN_VERTICAL_STEP, edible.sprite.height - VERTICAL_GAP_COMPENSATION);
  }

  relayout() {
    let currentY = this.y;
    for (const edible of this.ingredients) {
      edible.setPosition(this.x, currentY);
      currentY += IngredientStack.step(edible);
    }
  }

  getRenderWidth() {
    return Math.max(0, ...this.ingredients.map((e) => e.sprite.width));
  }

  getRenderHeight() {
    return this.ingredients.reduce(
      (total, e, i) => total + (i === 0 ? e.sprite.height : IngredientStack.step(e)), 0);
  }
}

class CounterSlot {
  constructor() {
    this.setBounds(0, 0, 0, 0);
    this.entity = null;
  }

  setBounds(x, y, width, height) {
    this.x = x; this.y = y; this.width = width; this.height = height;
  }

  contains(px, py) {
    return px >= this.x && px <= this.x + this.width && py >= this.y && py <= this.y + this.height;
  }

  isEmpty() { return this.entity === null || this.entity.isEmpty(); }

  setEntity(entity) {
    this.entity = entity;
    entity.setPosition(this.x, this.y);
  }

  takeEntity() {
    const current = this.entity;
    this.entity = null;
    return current;
  }
}

class Customer {
  // sprite can be null, see CustomerManager.spawnCustomer
  constructor(x, y, customerType, sprite, orderIds, maxWaitTime) {
    this.x = x;
    this.y = y;
    this.customerType = customerType;
    this.sprite = sprite;
    this.orderIds = [...orderIds];
    this.maxWaitTime = maxWaitTime;
    this.waitTime = 0;
    if (sprite) sprite.setPosition(x, y);
  }

  update(deltaTime) { this.waitTime += deltaTime; }
  contains(px, py) { return this.sprite !== null && this.sprite.contains(px, py); }
  isTimedOut() { return this.waitTime >= this.maxWaitTime; }

  // returns true while the customer still has orders left
  removeServedOrder(menuId) {
    this.orderIds.splice(this.orderIds.indexOf(menuId), 1);
    return this.orderIds.length > 0;
  }
}
