// Port of CosmicCuisineGame, plus the start-up that DesktopLauncher does on desktop

const MAX_LEVELS = 5;
const CHEAT_CODE = 'opensesame';
const FRAME_MS = 1000 / 60;

class CosmicCuisineGame {
  constructor() {
    this.batch = new SpriteBatch();
    this.shapes = new ShapeRenderer();
    this.highestUnlockedLevel = 1;
    this.masterVolume = 1;
    this.musicVolume = 1;
    this.sfxVolume = 1;
    this.menuMusic = new Music('assets/music/Intersteller.mp3');
    this.cheatBuffer = '';
    this.running = true;
    this.currentScreen = new TitleScreen(this);
  }

  frame(deltaTime) {
    gl.clear(new Color(0.05, 0.05, 0.15));
    this.currentScreen.update(deltaTime);
    this.currentScreen.render(this.batch, this.shapes);
    Input.endFrame();
  }

  setScreen(screen) {
    this.currentScreen.dispose();
    this.currentScreen = screen;
  }

  unlockLevel(level) {
    this.highestUnlockedLevel = Math.max(this.highestUnlockedLevel, Math.min(level, MAX_LEVELS));
  }

  setMasterVolume(v) {
    this.masterVolume = MathUtils.clamp(v, 0, 1);
    this.updateMenuMusicVolume();
  }

  setMusicVolume(v) {
    this.musicVolume = MathUtils.clamp(v, 0, 1);
    this.updateMenuMusicVolume();
  }

  setSfxVolume(v) { this.sfxVolume = MathUtils.clamp(v, 0, 1); }

  checkCheatActivated() {
    for (const code of Input.justKeys) {
      if (/^Key[A-Z]$/.test(code)) this.cheatBuffer += code[3].toLowerCase();
    }
    this.cheatBuffer = this.cheatBuffer.slice(-CHEAT_CODE.length);
    if (this.cheatBuffer === CHEAT_CODE) {
      this.unlockLevel(MAX_LEVELS);
      this.cheatBuffer = '';
    }
  }

  playMenuMusic() {
    this.updateMenuMusicVolume();
    if (!this.menuMusic.isPlaying()) this.menuMusic.play();
  }

  stopMenuMusic() { this.menuMusic.stop(); }

  updateMenuMusicVolume() { this.menuMusic.setVolume(this.masterVolume * this.musicVolume); }

  // a page can't close its own tab, so QUIT stops the game and offers a restart
  exit() {
    this.running = false;
    this.stopMenuMusic();
    showMessage('Thanks for playing!', 'Play again', () => location.reload());
  }
}

function showMessage(text, buttonLabel, onClick) {
  const box = document.getElementById('message');
  box.querySelector('p').textContent = text;
  const button = box.querySelector('button');
  button.hidden = !buttonLabel;
  if (buttonLabel) {
    button.textContent = buttonLabel;
    button.onclick = onClick;
  }
  box.hidden = false;
}

const IMAGE_PATHS = [
  'assets/font2.png',
  'assets/images/levelbg.jpeg',
  ...['title_screen', 'bg1', 'planet', 'bucket', 'glasses', 'cheeseStack', 'bunStack', 'steakStack',
    'steak', 'cookedSteak', 'overcookedSteak', 'cheese', 'lowerBun', 'upperBun', 'emptyGlass', 'filledGlass',
    'plorp', 'glorp', 'ylorp'].map((name) => `assets/images/${name}.png`),
  ...Object.keys(RECIPES).map((id) => `assets/images/menu${id}.png`),
];

async function main() {
  const canvas = document.getElementById('game');
  gl.ctx = canvas.getContext('2d', { alpha: false });
  gl.ctx.imageSmoothingEnabled = false; // libGDX's default texture filter

  showMessage('Loading...');
  try {
    await Textures.load(IMAGE_PATHS, (done) => showMessage(`Loading... ${Math.round(done * 100)}%`));
  } catch (e) {
    showMessage(e.message, 'Try again', () => location.reload());
    return;
  }
  document.getElementById('message').hidden = true;

  Input.attach(canvas);
  Music.attach();
  const game = new CosmicCuisineGame();
  window.game = game; // handy in the browser console

  let last = performance.now();
  let due = last;
  function loop(now) {
    if (!game.running) return;
    requestAnimationFrame(loop);
    // hold 60 FPS like the desktop version, also on faster monitors
    if (now < due - 1) return;
    due = Math.max(due + FRAME_MS, now - FRAME_MS);
    // the cap keeps a level from skipping ahead after the tab was in the background
    const deltaTime = Math.min(Math.max(now - last, 0) / 1000, 0.1);
    last = now;
    game.frame(deltaTime);
  }
  requestAnimationFrame(loop);
}

main();
