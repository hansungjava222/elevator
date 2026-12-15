package ui;

import java.io.IOException;
import java.net.URL;
import java.util.concurrent.CompletableFuture;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

final class BoardingSound {
    private static final String RESOURCE = "/resources/beep.wav";

    private BoardingSound() {
    }

    static void play() {
        CompletableFuture.runAsync(BoardingSound::playClip);
    }

    private static void playClip() {
        URL sound = BoardingSound.class.getResource(RESOURCE);
        if (sound == null) {
            System.err.println("탑승 효과음 파일을 찾을 수 없습니다. " + RESOURCE);
            return;
        }

        Clip clip = null;
        try (AudioInputStream input = AudioSystem.getAudioInputStream(sound)) {
            clip = AudioSystem.getClip();
            clip.open(input);
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    event.getLine().close();
                }
            });
            clip.start();
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException | RuntimeException e) {
            if (clip != null) clip.close();
            System.err.println("탑승 효과음을 재생하지 못했습니다. " + e.getMessage());
        }
    }
}
