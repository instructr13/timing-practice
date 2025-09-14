import processing.core.PApplet;

import java.time.Duration;

public class MainStats implements Component {
  private final Point centerPosition;
  private final TimingState state;

  public MainStats(Point centerPosition, TimingState state) {
    this.centerPosition = centerPosition;
    this.state = state;
  }

  private String formatDuration(Duration d) {
    if (d == null) return "-";

    return "%s%.2f".formatted(d.isNegative() ? "-" : "+", Math.abs(d.toNanos() / 1_000_000.0));
  }

  @Override
  public void draw(PApplet a, ComponentsRegistry r) {
    a.textAlign(PApplet.CENTER, PApplet.CENTER);
    DrawingUtil.smoothTextSize(a, 16);

    a.fill(ColorScheme.Foreground);
    a.rectMode(PApplet.CENTER);

    a.rect(centerPosition.x, centerPosition.y - 38, 90, 24);

    a.fill(ColorScheme.Background);
    a.textAlign(PApplet.CENTER, PApplet.CENTER);

    a.text("curr", centerPosition.x, centerPosition.y - 38);

    a.fill(ColorScheme.Foreground);

    a.textAlign(PApplet.CENTER, PApplet.BASELINE);
    DrawingUtil.smoothTextSize(a, 64);
    a.text(formatDuration(state.getLastOffset()), centerPosition.x, centerPosition.y + 40);

    DrawingUtil.smoothTextSize(a, 20);
    a.textAlign(PApplet.RIGHT, PApplet.BASELINE);
    a.text("ms", centerPosition.x + 140, centerPosition.y + 40);
  }
}
