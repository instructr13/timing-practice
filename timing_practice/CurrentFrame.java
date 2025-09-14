import java.time.Duration;
import java.time.Instant;

public class CurrentFrame {
  private final Instant startTime;
  private Instant lastFrameTime = null;

  public CurrentFrame() {
    startTime = Instant.now();
  }

  public Instant getStartTime() {
    return startTime;
  }

  public Duration getLastFrameTime() {
    return Duration.between(startTime, lastFrameTime);
  }

  public Duration getDeltaTime() {
    if (lastFrameTime == null) {
      return Duration.ZERO;
    }

    return Duration.between(lastFrameTime, Instant.now());
  }

  public void update() {
    lastFrameTime = Instant.now();
  }
}
