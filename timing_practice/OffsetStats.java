import processing.core.PApplet;

import com.krab.lazy.LazyGui;

import java.time.Duration;

class StatItem implements Component {
  public final Point centerPosition;
  public final String name;
  public String value;

  public StatItem(Point centerPosition, String name, String value) {
    this.centerPosition = centerPosition;
    this.name = name;
    this.value = value;
  }

  void setValue(String value) {
    this.value = value;
  }

  @Override
  public void draw(PApplet a, ComponentsRegistry r) {
    a.textAlign(PApplet.CENTER, PApplet.CENTER);
    DrawingUtil.smoothTextSize(a, 14);
    a.fill(ColorScheme.Foreground);

    a.text(name, centerPosition.x, centerPosition.y - 10);

    a.textAlign(PApplet.CENTER, PApplet.TOP);
    DrawingUtil.smoothTextSize(a, 20);
    a.text(value, centerPosition.x, centerPosition.y + 4);
  }
}

public class OffsetStats implements Component {
  private static final int CENTER_MARGIN = 120;

  private final StatItem minStat;
  private final StatItem avgStat;
  private final StatItem maxStat;

  private final TimingState state;
  private final LazyGui gui;

  public OffsetStats(Point centerPosition, TimingState state, LazyGui gui) {
    this.minStat = new StatItem(new Point(centerPosition.x - CENTER_MARGIN, centerPosition.y), "min", "-");
    this.avgStat = new StatItem(new Point(centerPosition.x, centerPosition.y), "avg", "-");
    this.maxStat = new StatItem(new Point(centerPosition.x + CENTER_MARGIN, centerPosition.y), "max", "-");

    this.state = state;
    this.gui = gui;
  }

  private String formatDuration(Duration d) {
    if (d == null) return "-";

    return "%s%.2f ms".formatted(d.isNegative() ? "-" : "+", Math.abs(d.toNanos() / 1_000_000.0));
  }

  @Override
  public void setup(PApplet a, ComponentsRegistry r) {
    gui.toggleSet("min\\/avg\\/max", true);
  }

  @Override
  public void draw(PApplet a, ComponentsRegistry r) {
    if (!gui.toggle("min\\/avg\\/max")) return;

    final var min = state.getMinOffset();
    final var avg = state.getAverageOffset();
    final var max = state.getMaxOffset();

    minStat.setValue(formatDuration(min));
    avgStat.setValue(formatDuration(avg));
    maxStat.setValue(formatDuration(max));

    minStat.draw(a, r);
    avgStat.draw(a, r);
    maxStat.draw(a, r);
  }
}
