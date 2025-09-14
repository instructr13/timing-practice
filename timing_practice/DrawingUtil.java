import processing.core.PApplet;
import processing.core.PFont;

import java.util.List;
import java.util.stream.IntStream;

public class DrawingUtil {
  private static final List<Integer> sizes = List.of(14, 16, 20, 64);
  private static final List<String> names = List.of("Exo2-Light", "Exo2-Light", "Sen-Regular", "Sen-Regular");
  private static List<PFont> fonts = null;

  public static void smoothTextSize(PApplet a, int size) {
    if (size <= 0 || !sizes.contains(size)) {
      throw new IllegalArgumentException("Size must be one of " + sizes);
    }

    if (fonts == null) {
      fonts = IntStream.range(0, sizes.size()).mapToObj(i -> a.loadFont("fonts/%s-%d.vlw".formatted(names.get(i), sizes.get(i)))).toList();
    }

    a.textFont(fonts.get(sizes.indexOf(size)));
    a.textSize(size);
  }
}
