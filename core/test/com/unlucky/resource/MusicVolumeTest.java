package com.unlucky.resource;

import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.badlogic.gdx.audio.Music;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

class MusicVolumeTest {

    @Test
    void muteSilencesEveryTheme() throws ReflectiveOperationException {
        ResourceManager rm = mock(ResourceManager.class, CALLS_REAL_METHODS);
        List<Music> themes = new ArrayList<>();
        for (Field field : ResourceManager.class.getFields()) {
            if (field.getType() == Music.class) {
                Music theme = mock(Music.class, field.getName());
                field.set(rm, theme);
                themes.add(theme);
            }
        }
        rm.setMusicVolume(0);
        for (Music theme : themes) verify(theme).setVolume(0);
    }
}
