import processing.core.PApplet;

public class MetronomeProgress implements Component {
  private static final int SIDE_WIDTH = 4;
  private static final int SIDE_MARGIN = 2;
  private static final int CENTER_WIDTH = 70;
  private static final int CENTER_MARGIN = 20;
  private static final int TOTAL_WIDTH = CENTER_MARGIN + (CENTER_WIDTH + SIDE_WIDTH + SIDE_MARGIN) * 2;

  private final Point centerPosition;
  private final int height;
  private double lastProgress = 0;
  private boolean left = true;

  private Metronome metronome;

  public MetronomeProgress(Point centerPosition, int height) {
    this.centerPosition = centerPosition;
    this.height = height;
  }

  @Override
  public void setup(PApplet a, ComponentsRegistry r) {
    metronome = r.getResource(Metronome.class);
  }

  @Override
  public void draw(PApplet a, ComponentsRegistry r) {
    if (!metronome.isPlaying()) return;

    final var progress = metronome.getBeatProgress();

    if (progress < lastProgress) {
      left = !left;
    }

    // side
    a.noStroke();
    a.fill(ColorScheme.Foreground);

    final var sideOffsetY = (float) (height * (1 - progress));
    final var sideHeight = height - sideOffsetY;

    a.rect(centerPosition.x - TOTAL_WIDTH / 2f, centerPosition.y - height / 2f + sideOffsetY, SIDE_WIDTH, sideHeight);
    a.rect(centerPosition.x + TOTAL_WIDTH / 2f - SIDE_WIDTH, centerPosition.y - height / 2f + sideOffsetY, SIDE_WIDTH, sideHeight);

    // center
    // static box at left and right, center margin is CENTER_MARGIN
    // do not move
    a.rectMode(PApplet.CENTER);

    final var centerX = left
        ? centerPosition.x - (CENTER_WIDTH + SIDE_WIDTH + SIDE_MARGIN) / 2f
        : centerPosition.x + (CENTER_WIDTH + SIDE_WIDTH + SIDE_MARGIN) / 2f;

    a.rect(centerX, centerPosition.y, CENTER_WIDTH, height);

    lastProgress = progress;
  }
}
