package com.unlucky;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Array;
import com.unlucky.main.Unlucky;

import java.util.ArrayList;
import java.util.List;

/** Taps and drags on the real screens, the way a player does. */
public final class Finger {

    private final Stage stage;

    public Finger(Stage stage) {
        this.stage = stage;
        stage.getViewport().update(Unlucky.V_WIDTH * 4, Unlucky.V_HEIGHT * 4, true);
    }

    /** Taps whatever is under the middle of the given text. */
    public void tap(String text) {
        for (Label label : labels(stage.getActors())) {
            if (label.getText().toString().contains(text)) {
                tap(label);
                return;
            }
        }
        throw new AssertionError("not on the screen: " + text + ", only " + texts());
    }

    public void tap(Actor actor) {
        drag(middle(actor), middle(actor));
    }

    public void tap(Vector2 at) {
        drag(at, at);
    }

    public void drag(Actor actor, Vector2 to) {
        drag(middle(actor), to);
    }

    public static Vector2 middle(Actor actor) {
        return actor.localToStageCoordinates(new Vector2(actor.getWidth() / 2, actor.getHeight() / 2));
    }

    public List<String> texts() {
        return labels(stage.getActors()).stream().map(label -> label.getText().toString()).toList();
    }

    private void drag(Vector2 from, Vector2 to) {
        Vector2 down = stage.stageToScreenCoordinates(from.cpy());
        Vector2 up = stage.stageToScreenCoordinates(to.cpy());
        stage.touchDown(Math.round(down.x), Math.round(down.y), 0, 0);
        if (!from.equals(to)) {
            stage.touchDragged(Math.round((down.x + up.x) / 2), Math.round((down.y + up.y) / 2), 0);
            stage.touchDragged(Math.round(up.x), Math.round(up.y), 0);
        }
        stage.touchUp(Math.round(up.x), Math.round(up.y), 0, 0);
    }

    private static List<Label> labels(Array<Actor> actors) {
        List<Label> found = new ArrayList<>();
        for (Actor actor : actors) {
            if (actor instanceof Label label) found.add(label);
            else if (actor instanceof Group group) found.addAll(labels(group.getChildren()));
        }
        return found;
    }
}
