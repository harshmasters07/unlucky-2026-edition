package com.unlucky.main.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.unlucky.main.Unlucky;

/**
 * Desktop version access
 */
public class DesktopLauncher {

	public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle(Unlucky.TITLE);
        config.setWindowedMode(Unlucky.V_WIDTH * Unlucky.V_SCALE, Unlucky.V_HEIGHT * Unlucky.V_SCALE);
        config.setResizable(false);
        config.useVsync(false);
        config.setForegroundFPS(60);
        config.setWindowIcon("desktop_icon128.png", "desktop_icon32.png", "desktop_icon16.png");
        new Lwjgl3Application(new Unlucky(), config);
    }

}
