package com.resi_tracker.sound;

import java.io.BufferedInputStream;
import java.io.InputStream;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.Player;

public class PlaySound {

    public void playSound(String path) {
        try {
            InputStream is = getClass().getResourceAsStream(path);
            BufferedInputStream bis = new BufferedInputStream(is);
            Player player = new Player(bis);
            new Thread(() -> {
                try {
                    player.play();
                } catch (JavaLayerException ex) {
                }
            }).start();
        } catch (JavaLayerException e) {
            e.printStackTrace();
        }
    }
}
