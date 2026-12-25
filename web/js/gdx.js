// Small stand-ins for the libGDX classes the game uses, drawn on a 2D canvas.
// Coordinates are y-up like libGDX, and flipped here when drawing.

const SCREEN_WIDTH = 1920;
const SCREEN_HEIGHT = 1080;

class Color {
  constructor(r, g, b, a = 1) {
    this.r = r; this.g = g; this.b = b; this.a = a;
  }
  css(alpha = this.a) {
    const c = (v) => Math.round(v * 255);
    return `rgba(${c(this.r)},${c(this.g)},${c(this.b)},${alpha})`;
  }
  static hex(h) {
    return new Color(((h >> 16) & 255) / 255, ((h >> 8) & 255) / 255, (h & 255) / 255, 1);
  }
}
Color.WHITE = Color.hex(0xffffff);
Color.BLACK = Color.hex(0x000000);
Color.LIGHT_GRAY = Color.hex(0xbfbfbf);
Color.DARK_GRAY = Color.hex(0x3f3f3f);
Color.CYAN = Color.hex(0x00ffff);
Color.SKY = Color.hex(0x87ceeb);
Color.GREEN = Color.hex(0x00ff00);
Color.LIME = Color.hex(0x32cd32);
Color.YELLOW = Color.hex(0xffff00);
Color.GOLDENROD = Color.hex(0xdaa520);
Color.ORANGE = Color.hex(0xffa500);
Color.RED = Color.hex(0xff0000);
Color.FIREBRICK = Color.hex(0xb22222);
Color.PURPLE = Color.hex(0xa020f0);

const MathUtils = {
  random: () => Math.random(),
  // whole number from 0 to max, both included
  randomInt: (max) => Math.floor(Math.random() * (max + 1)),
  randomRange: (min, max) => min + Math.random() * (max - min),
  clamp: (v, min, max) => Math.max(min, Math.min(max, v)),
  lerp: (from, to, t) => from + (to - from) * t,
};

// ---------- graphics ----------

const gl = {
  ctx: null,
  // libGDX's SpriteBatch switches blending off when it ends, so shapes ignore their alpha
  // unless the game switched blending on first. The game's look depends on this.
  blend: false,
  enableBlend() { this.blend = true; },
  clear(color) {
    this.ctx.fillStyle = color.css(1);
    this.ctx.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
  },
};

// Edges snap to whole pixels the way OpenGL fills them, so touching shapes leave no seam.
function pixelRect(x, y, w, h) {
  const edge = (v) => Math.ceil(v - 0.5);
  const left = edge(x);
  const top = edge(SCREEN_HEIGHT - y - h);
  return [left, top, edge(x + w) - left, edge(SCREEN_HEIGHT - y) - top];
}

// Every image is loaded once at startup and shared from here.
const Textures = {
  images: new Map(),
  load(paths, onProgress) {
    let done = 0;
    return Promise.all(paths.map((path) => new Promise((resolve, reject) => {
      const img = new Image();
      img.onload = () => {
        this.images.set(path, img);
        onProgress(++done / paths.length);
        resolve();
      };
      img.onerror = () => reject(new Error('Could not load ' + path));
      img.src = path;
    })));
  },
  get(path) {
    const img = this.images.get(path);
    if (!img) throw new Error('Texture was not preloaded: ' + path);
    return img;
  },
};

const WHITE_PIXEL = 'white-pixel';

class Sprite {
  constructor(texture) {
    this.texture = texture;
    this.x = 0; this.y = 0;
    this.width = texture.width; this.height = texture.height;
  }
  setPosition(x, y) { this.x = x; this.y = y; }
  setSize(w, h) { this.width = w; this.height = h; }
  contains(px, py) {
    return px >= this.x && px <= this.x + this.width && py >= this.y && py <= this.y + this.height;
  }
  draw() {
    gl.ctx.drawImage(this.texture, ...pixelRect(this.x, this.y, this.width, this.height));
  }
}

class SpriteBatch {
  constructor() { this.color = Color.WHITE; }
  begin() {}
  end() { gl.blend = false; }
  setColor(color) { this.color = color; }
  draw(texture, x, y, w, h) {
    const ctx = gl.ctx;
    const rect = pixelRect(x, y, w, h);
    if (texture === WHITE_PIXEL) {
      ctx.fillStyle = this.color.css();
      ctx.fillRect(...rect);
      return;
    }
    ctx.globalAlpha = this.color.a;
    ctx.drawImage(texture, ...rect);
    ctx.globalAlpha = 1;
  }
}

const Filled = 'filled';
const Line = 'line';

class ShapeRenderer {
  constructor() { this.type = Filled; this.color = Color.WHITE; }
  begin(type) { this.type = type; }
  end() {}
  setColor(r, g, b, a) {
    this.color = r instanceof Color ? r : new Color(r, g, b, a);
  }
  style() { return this.color.css(gl.blend ? this.color.a : 1); }

  rect(x, y, w, h) {
    const ctx = gl.ctx;
    const [l, t, pw, ph] = pixelRect(x, y, w, h);
    if (this.type === Filled) {
      ctx.fillStyle = this.style();
      ctx.fillRect(l, t, pw, ph);
    } else {
      ctx.strokeStyle = this.style();
      ctx.lineWidth = 1;
      ctx.strokeRect(l + 0.5, t - 0.5, pw, ph);
    }
  }

  // points: [[x, y], ...]
  polygon(points) {
    const ctx = gl.ctx;
    ctx.beginPath();
    points.forEach(([x, y], i) => {
      if (i === 0) ctx.moveTo(x, SCREEN_HEIGHT - y);
      else ctx.lineTo(x, SCREEN_HEIGHT - y);
    });
    ctx.closePath();
    if (this.type === Filled) {
      ctx.fillStyle = this.style();
      ctx.fill();
    } else {
      ctx.strokeStyle = this.style();
      ctx.lineWidth = 1;
      ctx.stroke();
    }
  }

  circle(x, y, radius) {
    // same number of sides as libGDX picks
    const segments = Math.max(1, Math.trunc(6 * Math.cbrt(radius)));
    const points = [];
    for (let i = 0; i < segments; i++) {
      const a = (i / segments) * Math.PI * 2;
      points.push([x + Math.cos(a) * radius, y + Math.sin(a) * radius]);
    }
    this.polygon(points);
  }

  // thick line, only ever used horizontally or vertically in this game
  rectLine(x1, y1, x2, y2, width) {
    const half = width / 2;
    if (y1 === y2) this.rect(Math.min(x1, x2), y1 - half, Math.abs(x2 - x1), width);
    else this.rect(x1 - half, Math.min(y1, y2), width, Math.abs(y2 - y1));
  }
}

// ---------- text ----------

// Layout follows libGDX's BitmapFont and GlyphLayout so text lands on the same pixels.
class BitmapFont {
  constructor(scale) {
    this.scale = scale;
    this.color = Color.WHITE;
    this.rawCapHeight = FONT2.glyphs['M'.charCodeAt(0)][3] - FONT2.pad.top - FONT2.pad.bottom;
  }
  setScale(scale) { this.scale = scale; }
  setColor(color) { this.color = color; }
  get capHeight() { return this.rawCapHeight * this.scale; }
  get ascent() { return (FONT2.base - this.rawCapHeight) * this.scale; }

  // calls visit(glyph, penX) for each character and returns the width of the text
  layoutText(text, visit) {
    const s = this.scale;
    let pen = 0;
    let max = 0;
    let prev = -1;
    let prevAdvance = 0;
    for (const ch of text) {
      const id = ch.charCodeAt(0);
      const glyph = FONT2.glyphs[id] || FONT2.glyphs[0];
      if (prev === -1) pen = -glyph[4] * s - FONT2.pad.left;
      else pen += (prevAdvance + (FONT2.kernings[prev + ',' + id] || 0)) * s;
      if (visit) visit(glyph, pen);
      const isSpace = id === 32;
      const width = isSpace ? FONT2.pad.left + glyph[6] + FONT2.pad.right : glyph[2];
      const xoffset = isSpace ? -FONT2.pad.left : glyph[4];
      max = Math.max(max, pen + (width + xoffset) * s - FONT2.pad.right);
      prev = id;
      prevAdvance = glyph[6];
    }
    return Math.max(pen, max);
  }

  measure(text) {
    return { width: this.layoutText(text, null), height: this.capHeight };
  }

  draw(text, x, y) {
    const s = this.scale;
    const atlas = BitmapFont.tinted(this.color);
    const baseY = y + this.ascent;
    this.layoutText(text, (glyph, pen) => {
      const [gx, gy, gw, gh, xoffset, yoffset] = glyph;
      if (gw === 0 || gh === 0) return;
      const w = Math.round(gw * s);
      const h = Math.round(gh * s);
      const dx = Math.round(x + pen + xoffset * s);
      const dy = Math.round(baseY - (gh + yoffset) * s);
      gl.ctx.drawImage(atlas, gx, gy, gw, gh, dx, SCREEN_HEIGHT - dy - h, w, h);
    });
  }

  // the font image recoloured, kept so each colour is only made once
  static tinted(color) {
    const key = color.css();
    let atlas = BitmapFont.atlases.get(key);
    if (!atlas) {
      const img = Textures.get('assets/font2.png');
      atlas = document.createElement('canvas');
      atlas.width = img.width;
      atlas.height = img.height;
      const c = atlas.getContext('2d');
      c.drawImage(img, 0, 0);
      c.globalCompositeOperation = 'source-in';
      c.fillStyle = key;
      c.fillRect(0, 0, atlas.width, atlas.height);
      BitmapFont.atlases.set(key, atlas);
    }
    return atlas;
  }
}
BitmapFont.atlases = new Map();

// ---------- input ----------

const Input = {
  x: 0,
  y: 0, // y-up
  buttons: new Set(),
  justButtons: new Set(),
  keys: new Set(),
  justKeys: new Set(),

  attach(canvas) {
    const move = (e) => {
      const r = canvas.getBoundingClientRect();
      this.x = Math.floor((e.clientX - r.left) * SCREEN_WIDTH / r.width);
      this.y = SCREEN_HEIGHT - Math.floor((e.clientY - r.top) * SCREEN_HEIGHT / r.height);
    };
    window.addEventListener('mousemove', move);
    window.addEventListener('mousedown', (e) => {
      move(e);
      this.buttons.add(e.button);
      this.justButtons.add(e.button);
    });
    window.addEventListener('mouseup', (e) => {
      move(e);
      this.buttons.delete(e.button);
    });
    window.addEventListener('contextmenu', (e) => e.preventDefault());
    window.addEventListener('keydown', (e) => {
      // Ctrl+D is the debug toggle, so stop the browser from bookmarking the page
      if (e.ctrlKey && e.code === 'KeyD') e.preventDefault();
      if (!e.repeat) this.justKeys.add(e.code);
      this.keys.add(e.code);
    });
    window.addEventListener('keyup', (e) => this.keys.delete(e.code));
    window.addEventListener('blur', () => {
      this.buttons.clear();
      this.keys.clear();
    });
  },

  leftPressed() { return this.buttons.has(0); },
  leftJustPressed() { return this.justButtons.has(0); },
  rightJustPressed() { return this.justButtons.has(2); },
  keyPressed(code) { return this.keys.has(code); },
  keyJustPressed(code) { return this.justKeys.has(code); },
  endFrame() {
    this.justButtons.clear();
    this.justKeys.clear();
  },
};

// ---------- audio ----------

class Music {
  constructor(path) {
    this.audio = new Audio(path);
    this.audio.loop = true;
    this.playing = false;
  }
  setVolume(v) { this.audio.volume = MathUtils.clamp(v, 0, 1); }
  isPlaying() { return this.playing; }
  play() {
    this.playing = true;
    Music.active.add(this);
    this.resume();
  }
  resume() {
    // rejected until the player's first click or key press, Music.attach then tries again
    if (!document.hidden && this.audio.paused) this.audio.play().catch(() => {});
  }
  stop() {
    this.playing = false;
    Music.active.delete(this);
    this.audio.pause();
    this.audio.currentTime = 0;
  }
  static attach() {
    const resumeAll = () => Music.active.forEach((m) => m.resume());
    for (const type of ['mousedown', 'mouseup', 'keydown']) window.addEventListener(type, resumeAll);
    document.addEventListener('visibilitychange', () => {
      if (document.hidden) Music.active.forEach((m) => m.audio.pause());
      else resumeAll();
    });
  }
}
Music.active = new Set();

class Sound {
  constructor(path) {
    this.audio = new Audio(path);
    this.audio.preload = 'auto';
    this.voices = new Set();
  }
  play(volume) {
    const voice = this.audio.cloneNode();
    voice.volume = MathUtils.clamp(volume, 0, 1);
    voice.onended = () => this.voices.delete(voice);
    this.voices.add(voice);
    voice.play().catch(() => this.voices.delete(voice));
  }
  dispose() {
    this.voices.forEach((v) => v.pause());
    this.voices.clear();
  }
}
