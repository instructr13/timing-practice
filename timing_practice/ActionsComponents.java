import processing.core.PApplet;

import com.krab.lazy.LazyGui;
import com.krab.lazy.stores.LayoutStore;

class ActionButton extends Button {
  static final Size SIZE = new Size(90, 35);

  private String label;

  private final ColorAnimator bgColorAnimator;

  ActionButton(Point position, String label, PApplet a, AnimationManager anim) {
    super(new Transform(position, SIZE));

    this.label = label;

    this.bgColorAnimator = new ColorAnimator(
        a,
        anim,
        ColorScheme.Background
    );
  }

  void setLabel(String label) {
    this.label = label;
  }

  @Override
  public void draw(PApplet a) {
    if (isHovered()) {
      bgColorAnimator.setTargetColor(ColorScheme.Surface1);
    } else {
      bgColorAnimator.setTargetColor(ColorScheme.Background);
    }

    final var bgColor = bgColorAnimator.getCurrentColor();

    a.noStroke();
    a.fill(bgColor);
    a.rect(transform.position.x, transform.position.y, transform.size.width, transform.size.height);

    a.fill(ColorScheme.Foreground);
    DrawingUtil.smoothTextSize(a, 16);
    a.textAlign(PApplet.LEFT, PApplet.CENTER);
    a.text(label, transform.position.x + 10, transform.position.y + transform.size.height / 2f + 1);
  }
}

public class ActionsComponents implements Component {
  private final Point position;
  private final TimingState state;

  private AnimationManager anim;
  private ButtonRenderer buttons;
  private Metronome metronome;
  private LazyGui gui;

  private ActionButton lazyGuiButton;

  public ActionsComponents(Point position, TimingState state, LazyGui gui) {
    this.position = position;
    this.state = state;
    this.gui = gui;
  }

  @Override
  public void setup(PApplet a, ComponentsRegistry r) {
    anim = r.getResource(AnimationManager.class);
    buttons = r.getResource(ButtonRenderer.class);
    metronome = r.getResource(Metronome.class);

    buttons.addButton(new ActionButton(new Point(position.x, position.y + 30), "Start", a, anim), b -> {
      if (metronome.isPlaying()) {
        metronome.stop();
        ((ActionButton) b).setLabel("Start");
      } else {
        metronome.start();
        ((ActionButton) b).setLabel("Stop");
      }
    });

    buttons.addButton(new ActionButton(new Point(position.x, position.y + ActionButton.SIZE.height + 30), "Clear", a, anim), b -> {
      state.clear();
    });

    lazyGuiButton = new ActionButton(new Point(position.x, position.y + ActionButton.SIZE.height + 100), "Open", a, anim);
    buttons.addButton(lazyGuiButton, b -> {
      if (LayoutStore.isGuiHidden()) {
        gui.showGui();
      } else {
        gui.hideGui();
      }
    });
  }

  @Override
  public void draw(PApplet a, ComponentsRegistry r) {
    a.fill(ColorScheme.Foreground);
    a.textAlign(PApplet.LEFT, PApplet.CENTER);
    DrawingUtil.smoothTextSize(a, 20);
    a.text("Actions", position.x, position.y + 12);
    a.text("Settings", position.x, position.y + 120);

    a.fill(metronome.isPlaying() ? ColorScheme.Green : ColorScheme.Red);
    a.noStroke();
    a.rect(position.x - 8, position.y + 30 + 6, 6, ActionButton.SIZE.height - 12);

    DrawingUtil.smoothTextSize(a, 16);

    lazyGuiButton.setLabel(LayoutStore.isGuiHidden() ? "Open" : "Close");
  }
}
