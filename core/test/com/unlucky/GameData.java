package com.unlucky;

import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessFiles;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.JsonReader;
import com.unlucky.resource.ResourceManager;

import java.lang.reflect.Field;
import java.util.Arrays;

/** Loads the real moves and items with the game's own loaders, without a window or textures. */
public final class GameData {

    private GameData() {}

    public static ResourceManager load() {
        Gdx.files = new HeadlessFiles();
        ResourceManager rm = mock(ResourceManager.class, CALLS_REAL_METHODS);
        rm.items20x20 = blankIcons();
        rm.shopitems = blankIcons();
        try {
            set(rm, "jsonReader", new JsonReader());
            for (String list : new String[] {"accurateMoves", "wideMoves", "critMoves", "healMoves",
                    "bossMoves", "items", "shopItems"}) {
                set(rm, list, new Array<Object>());
            }
            for (String loader : new String[] {"loadMoves", "loadItems"}) {
                var method = ResourceManager.class.getDeclaredMethod(loader);
                method.setAccessible(true);
                method.invoke(rm);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("ResourceManager changed shape", e);
        }
        return rm;
    }

    private static TextureRegion[][] blankIcons() {
        TextureRegion[][] icons = new TextureRegion[16][64];
        for (TextureRegion[] row : icons) Arrays.fill(row, new TextureRegion());
        return icons;
    }

    private static void set(ResourceManager rm, String name, Object value) throws ReflectiveOperationException {
        Field field = ResourceManager.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(rm, value);
    }
}
