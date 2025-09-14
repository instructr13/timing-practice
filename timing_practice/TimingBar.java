import processing.core.PApplet;

import com.krab.lazy.LazyGui;

import java.time.Duration;
import java.time.Instant;

public class TimingBar implements Component {
  private static final int BAR_HEIGHT = 10;
  private static final Size ENTRY_SIZE = new Size(4, 10);
  private static final Duration TIMING_KEEP_DURATION = Duration.ofSeconds(2);
  private static final Duration TIMING_FADE_DURATION = Duration.ofMillis(500);

  private final Point position;
  private final int width;
  private final TimingState state;
  private final LazyGui gui;

  public TimingBar(Point position, int width, TimingState state, LazyGui gui) {
    this.position = position;
    this.width = width;
    this.state = state;
    this.gui = gui;
  }

  @Override
  public void setup(PApplet a, ComponentsRegistry r) {
    gui.toggleSet("avg dot", true);
  }

  @Override
  public void draw(PApplet a, ComponentsRegistry r) {
    a.noStroke();

    // S-Perfect
    a.fill(ColorScheme.SPerfect, 175);
    final var sPerfectWidth = (int) Math.round((TimingState.S_PERFECT_MS / TimingState.GOOD_MS) * width);

    a.rect(position.x + (width - sPerfectWidth) / 2.0f, position.y, sPerfectWidth, BAR_HEIGHT);

    // Perfect
    a.fill(ColorScheme.Perfect, 175);
    final var perfectWidth = (int) Math.round((TimingState.PERFECT_MS / TimingState.GOOD_MS) * width);

    final var perfectLeftWidth = (perfectWidth - sPerfectWidth) / 2;
    a.rect(position.x + (width - perfectWidth) / 2.0f, position.y, perfectLeftWidth + 1, BAR_HEIGHT);

    final var perfectRightX = position.x + (width + sPerfectWidth) / 2.0f;
    a.rect(perfectRightX, position.y, perfectLeftWidth, BAR_HEIGHT);

    // Good
    a.fill(ColorScheme.Good, 175);

    final var goodLeftWidth = (width - perfectWidth) / 2;
    a.rect(position.x, position.y, goodLeftWidth + 1, BAR_HEIGHT);

    final var goodRightX = position.x + (width + perfectWidth) / 2;
    a.rect(goodRightX, position.y, goodLeftWidth, BAR_HEIGHT);

    // Center line
    a.strokeWeight(2);
    a.stroke(ColorScheme.ForegroundSub);
    a.line(position.x + width / 2.0f, position.y - 5, position.x + width / 2.0f, position.y + BAR_HEIGHT + 5);

    // Timing entries
    final var now = Instant.now();

    state.removePastTimings(now.minus(TIMING_KEEP_DURATION).minus(TIMING_FADE_DURATION));

    state.forEachTiming(now, entry -> {
      final var pos = entry.getPosition(() -> new Point(
          (int) Math.round(position.x + (width / 2.0f) + (entry.offset.toMillis() / TimingState.GOOD_MS) * (width / 2.0f) - ENTRY_SIZE.width / 2.0f),
          position.y - 5 - ENTRY_SIZE.height
      ));

      if (!entry.animator.isAnimating() && a.alpha(entry.animator.getCurrentColor()) != 0 && Duration.between(entry.time, now).compareTo(TIMING_KEEP_DURATION) > 0) {
        entry.animator.setTargetColor(a.color(entry.animator.getCurrentColor(), 0), TIMING_FADE_DURATION);
      }

      a.fill(entry.animator.getCurrentColor());
      a.noStroke();

      a.rect(pos.x, pos.y, ENTRY_SIZE.width, ENTRY_SIZE.height);
    });

    // Average dot
    if (!gui.toggle("avg dot")) return;

    final var averageOffset = state.getAverageOffset();

    a.fill(ColorScheme.Foreground);

    if (averageOffset != null) {
      final var avgPosX = (int) Math.round(position.x + (width / 2.0f) + (averageOffset.toMillis() / TimingState.GOOD_MS) * (width / 2.0f));

      a.circle(avgPosX, position.y + BAR_HEIGHT + 4 + 3, 4);
    }
  }
}
