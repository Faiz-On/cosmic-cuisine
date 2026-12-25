// Port of com.cosmicuisine.ui

class Button {
  constructor(x, y, width, height, label) {
    this.setBounds(x, y, width, height);
    this.label = label;
    this.hovered = false;
    this.enabled = true;
  }

  setBounds(x, y, width, height) {
    this.x = x; this.y = y; this.width = width; this.height = height;
  }

  isClicked(mx, my) {
    return this.enabled && mx >= this.x && mx <= this.x + this.width && my >= this.y && my <= this.y + this.height;
  }

  updateHover(mx, my) { this.hovered = this.isClicked(mx, my); }

  render(shapes, batch, font) {
    const { x, y, width, height } = this;
    shapes.begin(Filled);
    shapes.setColor(!this.enabled ? new Color(0.18, 0.18, 0.22, 1)
      : this.hovered ? Color.CYAN : new Color(0.15, 0.96, 0.76, 0.8));
    shapes.rect(x, y, width, height);

    shapes.setColor(this.enabled ? Color.WHITE : Color.DARK_GRAY);
    shapes.rectLine(x, y, x + width, y, 5);
    shapes.rectLine(x + width, y, x + width, y + height, 5);
    shapes.rectLine(x + width, y + height, x, y + height, 5);
    shapes.rectLine(x, y + height, x, y, 5);
    shapes.end();

    batch.begin();
    font.setColor(!this.enabled ? Color.LIGHT_GRAY : this.hovered ? Color.GOLDENROD : new Color(0, 0.30, 0.42, 1));
    const originalScale = font.scale;
    if (this.hovered) font.setScale(originalScale * 1.15);
    const layout = font.measure(this.label);
    font.draw(this.label, x + (width - layout.width) / 2, y + (height + layout.height) / 2);
    font.setScale(originalScale);
    batch.end();
  }
}

class RoundButton {
  constructor(x, y, radius, { label = null, iconMenu = false, imagePath = null } = {}) {
    this.x = x; this.y = y; this.radius = radius;
    this.label = label;
    this.iconMenu = iconMenu;
    this.backgroundTexture = imagePath ? Textures.get(imagePath) : null;
    this.hovered = false;
    this.enabled = true;
    this.labelScale = 1;
    this.hoverScaleMultiplier = 1.12;
  }

  setPosition(x, y) { this.x = x; this.y = y; }
  setRadius(r) { this.radius = r; }
  setLabelScale(scale) { this.labelScale = Math.max(0.01, scale); }

  isClicked(mx, my) {
    const dx = mx - this.x;
    const dy = my - this.y;
    return this.enabled && dx * dx + dy * dy <= this.radius * this.radius;
  }

  updateHover(mx, my) { this.hovered = this.isClicked(mx, my); }

  setEnabled(v) {
    this.enabled = v;
    if (!v) this.hovered = false;
  }

  render(shapes, batch, font) {
    if (this.hovered) this.setRadius(this.radius * this.hoverScaleMultiplier);
    const { x, y, radius } = this;

    if (this.backgroundTexture) {
      batch.begin();
      batch.setColor(!this.enabled ? new Color(1, 1, 1, 0.45) : Color.WHITE);
      batch.draw(this.backgroundTexture, x - radius, y - radius, radius * 2, radius * 2);
      batch.setColor(Color.WHITE);
      batch.end();
    }

    shapes.begin(Filled);
    if (!this.backgroundTexture) {
      shapes.setColor(!this.enabled ? new Color(0.18, 0.18, 0.22, 1)
        : this.hovered ? new Color(0.2, 0.6, 1, 1) : new Color(0.12, 0.5, 0.38, 0.9));
      shapes.circle(x, y, radius);
    }
    if (this.iconMenu) {
      const barWidth = radius * 0.95;
      const barHeight = Math.max(4, radius * 0.14);
      const barX = x - barWidth / 2;
      const barY = y + radius * 0.30;
      shapes.setColor(Color.WHITE);
      shapes.rect(barX, barY, barWidth, barHeight);
      shapes.rect(barX, barY - radius * 0.32, barWidth, barHeight);
      shapes.rect(barX, barY - radius * 0.64, barWidth, barHeight);
    }
    shapes.end();

    shapes.begin(Line);
    shapes.setColor(this.enabled ? Color.GOLDENROD : Color.DARK_GRAY);
    shapes.circle(x, y, radius);
    shapes.end();

    if (!this.iconMenu && this.label !== null) {
      batch.begin();
      font.setColor(!this.enabled ? Color.DARK_GRAY : this.hovered ? Color.GOLDENROD : Color.BLACK);
      const originalScale = font.scale;
      font.setScale(originalScale * this.labelScale * (this.hovered ? this.hoverScaleMultiplier : 1));
      const layout = font.measure(this.label);
      font.draw(this.label, x - layout.width / 2, y + layout.height / 2);
      font.setScale(originalScale);
      batch.end();
    }
  }
}

class RoundRectButton {
  constructor(label) {
    this.setBounds(0, 0, 0, 0);
    this.label = label;
    this.hovered = false;
  }

  setBounds(x, y, width, height) {
    this.x = x; this.y = y; this.width = width; this.height = height;
    this.radius = Math.min(width, height) * 0.2;
  }

  isClicked(mx, my) {
    return mx >= this.x && mx <= this.x + this.width && my >= this.y && my <= this.y + this.height;
  }

  updateHover(mx, my) { this.hovered = this.isClicked(mx, my); }

  render(shapes, batch, font) {
    const { x, y, width, height, radius } = this;
    const corners = () => {
      shapes.circle(x + radius, y + radius, radius);
      shapes.circle(x + width - radius, y + radius, radius);
      shapes.circle(x + radius, y + height - radius, radius);
      shapes.circle(x + width - radius, y + height - radius, radius);
    };

    shapes.begin(Filled);
    shapes.setColor(this.hovered ? new Color(0.2, 0.6, 1, 1) : new Color(0.12, 0.5, 0.38, 0.9));
    shapes.rect(x + radius, y, width - 2 * radius, height);
    shapes.rect(x, y + radius, radius, height - 2 * radius);
    shapes.rect(x + width - radius, y + radius, radius, height - 2 * radius);
    corners();
    shapes.end();

    shapes.begin(Line);
    shapes.setColor(Color.WHITE);
    shapes.rect(x + radius, y, width - 2 * radius, height);
    corners();
    shapes.end();

    batch.begin();
    font.setColor(this.hovered ? Color.YELLOW : Color.WHITE);
    const originalScale = font.scale;
    if (this.hovered) font.setScale(originalScale * 1.1);
    const layout = font.measure(this.label);
    font.draw(this.label, x + (width - layout.width) / 2, y + (height + layout.height) / 2);
    font.setScale(originalScale);
    batch.end();
  }
}
