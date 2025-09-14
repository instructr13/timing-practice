import com.krab.lazy.*;

import java.time.Instant;

static final float AVERAGE_FACTOR = 0.0075f;
float averageFps = 0;
float averageLatencyMs = 0;

final CurrentFrame frame = new CurrentFrame();
final ComponentsRegistry registry = new ComponentsRegistry(this);

final TimingState timingState = new TimingState();

LazyGui gui;

void setup() {
  size(600, 250, P2D);
  windowTitle("Timing Practice");
  frameRate(1000);

  gui = new LazyGui(this, new LazyGuiSettings()
      .setStartGuiHidden(true)
      .setLoadLatestSaveOnStartup(false)
      .setHideBuiltInFolders(true)
      .setAutosaveOnExit(false)
      .setThemePreset("light")
      .setMainFontSize(14)
      .setSideFontSize(14)
      .setSketchNameOverride("settings") // Only this window
  );

  // Disable certain hotkeys
  gui.toggleSet("options/hotkeys/h: hide\\/show gui", false);
  gui.toggleSet("options/hotkeys/d: close windows", false);
  gui.toggleSet("options/hotkeys/i: screenshot", false);

  registry.registerResource(new AnimationManager(frame));
  registry.registerResource(new ButtonRenderer());
  registry.registerResource(new Metronome());

  registry.register(new ActionsComponents(new Point(30, 20), timingState, gui));
  registry.register(new MainStats(new Point(width / 2, 64), timingState));
  registry.register(new MetronomeProgress(new Point(width / 2, 130), 16));
  registry.register(new OffsetStats(new Point(width / 2, 170), timingState, gui));
  registry.register(new TimingBar(new Point(25, height - 25), 550, timingState, gui));

  registry.setup();
}

void draw() {
  frame.update();

  registry.getResource(Metronome.class).setBPM(gui.slider("bpm", 150f, 1f, 3390f));

  background(ColorScheme.Background);
  fill(ColorScheme.Foreground);

  registry.draw();

  pushStyle();

  fill(ColorScheme.Foreground);
  textAlign(RIGHT, TOP);
  textSize(12);
  text("%.1f fps".formatted(averageFps), width - 10, 30);
  text("%.2f ms".formatted(averageLatencyMs), width - 10, 15);

  averageFps = lerp(averageFps, frameRate, AVERAGE_FACTOR);
  averageLatencyMs = lerp(averageLatencyMs, frame.getDeltaTime().toNanos() / 1_000_000.0f, AVERAGE_FACTOR);

  popStyle();
}

void dispose() {
  registry.dispose();
}

void mouseMoved() {
  if (gui.isMouseOverGui()) return;

  registry.onMouseMoved();
}

void mousePressed() {
  if (gui.isMouseOverGui()) return;

  // make sure not to overwrap actions area
  if (
      (mouseX <= 30 || mouseX >= 30 + 90 || mouseY <= 20 + 30 || mouseY >= 20 + 30 + 2 * 35)
  &&  (mouseX <= 30 || mouseX >= 30 + 90 || mouseY <= 20 + 30 + 2 * 35 + 30 || mouseY >= 20 + 30 + 2 * 35 + 30 + 35)
  ) {
    refreshTiming();
  }

  registry.onMousePressed();
}

void mouseDragged() {
  registry.onMouseDragged();
}

void mouseReleased() {
  registry.onMouseReleased();
}

void mouseClicked() {
  registry.onMouseClicked();
}

void keyPressed() {
  refreshTiming();

  registry.onKeyPressed();
}

private void refreshTiming() {
  if (!registry.getResource(Metronome.class).isPlaying()) {
    return;
  }

  final var now = Instant.now();
  final var offset = registry.getResource(Metronome.class).getNearestBeatDifference();

  final int timingColor;

  if (Math.abs(offset.toMillis()) <= TimingState.S_PERFECT_MS) {
    timingColor = ColorScheme.SPerfect;
  } else if (Math.abs(offset.toMillis()) <= TimingState.PERFECT_MS) {
    timingColor = ColorScheme.Perfect;
  } else if (Math.abs(offset.toMillis()) <= TimingState.GOOD_MS) {
    timingColor = ColorScheme.Good;
  } else {
    return;
  }

  timingState.addTiming(new TimingState.TimingEntry(
      now,
      offset,
      new ColorAnimator(
          this,
          registry.getResource(AnimationManager.class),
          timingColor
      )
  ));
}
