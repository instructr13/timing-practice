import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class TimingState {
  public static final double S_PERFECT_MS = 25.0;
  public static final double PERFECT_MS = 50.0;
  public static final double GOOD_MS = 100.0;

  static {
    assert S_PERFECT_MS < PERFECT_MS;
    assert PERFECT_MS < GOOD_MS;
  }

  public static class TimingEntry {
    public final Instant time;
    public final Duration offset;
    public final ColorAnimator animator;

    private Point computedPosition = null;

    public TimingEntry(Instant time, Duration offset, ColorAnimator animator) {
      this.time = time;
      this.offset = offset;
      this.animator = animator;
    }

    public Point getPosition(Supplier<Point> compute) {
      if (computedPosition == null) {
        computedPosition = compute.get();
      }

      return computedPosition;
    }
  }

  private final List<TimingEntry> timingEntries = new ArrayList<>();

  private Duration minOffset = null;
  private Duration averageOffset = null;
  private Duration maxOffset = null;

  private Duration lastOffset = null;

  public Duration getMinOffset() {
    return minOffset;
  }

  public Duration getAverageOffset() {
    return averageOffset;
  }

  public Duration getMaxOffset() {
    return maxOffset;
  }

  public Duration getLastOffset() {
    return lastOffset;
  }

  public void addTiming(TimingEntry entry) {
    if (minOffset == null || entry.offset.minus(minOffset).isNegative()) {
      minOffset = entry.offset;
    }

    if (maxOffset == null || !entry.offset.minus(maxOffset).isNegative()) {
      maxOffset = entry.offset;
    }

    if (averageOffset == null) {
      averageOffset = entry.offset;
    } else {
      averageOffset = averageOffset.plus(entry.offset).dividedBy(2);
    }

    lastOffset = entry.offset;
    timingEntries.add(entry);
  }

  public void removePastTimings(Instant time) {
    timingEntries.removeIf(entry -> entry.time.isBefore(time));
  }

  public void forEachTiming(Instant currentTime, Consumer<TimingEntry> action) {
    timingEntries
        .stream()
        .filter(entry -> !entry.time.isAfter(currentTime))
        .forEach(action);
  }

  public void clear() {
    timingEntries.clear();
    minOffset = null;
    averageOffset = null;
    maxOffset = null;
    lastOffset = null;
  }
}
