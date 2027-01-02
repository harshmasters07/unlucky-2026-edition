package com.unlucky;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.GL20;
import com.unlucky.main.Unlucky;

import java.nio.IntBuffer;
import java.nio.file.Path;

/** Starts the real game, with all its assets and screens, on a stand-in graphics card and without a window. */
public final class HeadlessGame {

    private HeadlessGame() {}

    /** Starts the game with its save file in the given folder. A second start in the same folder is a restart. */
    public static Unlucky start(Path saveFolder) {
        if (Gdx.app != null) Gdx.app.exit();
        new HeadlessApplication(new ApplicationAdapter() {});
        GL20 card = graphicsCard();
        Gdx.gl = Gdx.gl20 = card;
        Files files = spy(Gdx.files);
        doAnswer(call -> new FileHandle(saveFolder.resolve(call.<String>getArgument(0)).toFile()))
            .when(files).local(anyString());
        Gdx.files = files;
        Unlucky game = new Unlucky();
        game.create();
        // The game's profiler asks the headless window for its graphics card, and it has none.
        Gdx.gl = Gdx.gl20 = card;
        return game;
    }

    /** Accepts every draw call and reports that shaders compile. */
    private static GL20 graphicsCard() {
        GL20 gl = mock(GL20.class, withSettings().stubOnly());
        when(gl.glCreateShader(anyInt())).thenReturn(1);
        when(gl.glCreateProgram()).thenReturn(1);
        when(gl.glGenBuffer()).thenReturn(1);
        doAnswer(call -> call.<IntBuffer>getArgument(2).put(0, 1))
            .when(gl).glGetShaderiv(anyInt(), eq(GL20.GL_COMPILE_STATUS), any());
        doAnswer(call -> call.<IntBuffer>getArgument(2).put(0, 1))
            .when(gl).glGetProgramiv(anyInt(), eq(GL20.GL_LINK_STATUS), any());
        return gl;
    }
}
