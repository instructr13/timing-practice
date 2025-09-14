import java.time.Duration;
import java.time.Instant;

public class Metronome implements Component {
  private Instant startTime;
  private double bpm;

  public Metronome(double bpm) {
    this.bpm = bpm;
  }

  public Metronome() {
    this(150.0);
  }

  public double getBPM() {
    return bpm;
  }

  public void setBPM(double value) {
    bpm = value;
  }

  public Duration getBeatDuration() {
    return Duration.ofNanos((long) (60_000_000_000.0 / bpm));
  }

  public Duration getElapsedDuration() {
    return startTime != null ? Duration.between(startTime, Instant.now()) : Duration.ZERO;
  }

  public double getBeatProgress() {
    return (double) getElapsedDuration().toNanos() / getBeatDuration().toNanos() % 1;
  }

  public Duration getNearestBeatDifference() {
    if (!isPlaying())
      return Duration.ZERO;

    final var beatDuration = getBeatDuration();
    final var halfBeatNanos = beatDuration.toNanos() / 2.0;
    final var elapsedNanos = getElapsedDuration().toNanos();
    final var mod = elapsedNanos % halfBeatNanos;

    if (mod < halfBeatNanos / 2.0) {
      return Duration.ofNanos((long) mod);
    } else {
      return Duration.ofNanos((long) (mod - halfBeatNanos));
    }
  }

  public void start(Instant value) {
    startTime = value;
  }

  public void start() {
    start(Instant.now());
  }

  public void stop() {
    startTime = null;
  }

  public boolean isPlaying() {
    return startTime != null && startTime.isBefore(Instant.now());
  }
}
