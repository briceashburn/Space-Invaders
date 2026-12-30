package SpaceAdventure3398;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;

final class GameAudio implements AutoCloseable
{
  enum Effect
  {
    SHOT(880, 55),
    ENEMY_HIT(330, 100),
    PLAYER_HIT(180, 160),
    POWER_UP(660, 220),
    WAVE_START(520, 280);

    private final int frequency;
    private final int durationMillis;

    Effect(int frequency, int durationMillis)
    {
      this.frequency = frequency;
      this.durationMillis = durationMillis;
    }
  }

  private static final AudioFormat FORMAT = new AudioFormat(44_100, 16, 1, true, false);
  private final ExecutorService audioThread = Executors.newSingleThreadExecutor(task ->
  {
    Thread thread = new Thread(task, "space-adventure-audio");
    thread.setDaemon(true);
    return thread;
  });
  private final Map<Effect, Clip> effects = new EnumMap<>(Effect.class);
  private volatile boolean effectsEnabled = true;
  private volatile boolean musicEnabled = true;
  private volatile boolean musicRequested;
  private volatile int volume = 50;
  private Clip musicClip;
  private boolean warnedUnavailable;
  private volatile boolean closed;

  void configure(boolean effectsEnabled, boolean musicEnabled, int volume)
  {
    this.effectsEnabled = effectsEnabled;
    this.musicEnabled = musicEnabled;
    this.volume = volume;
    execute(() ->
    {
      for (Clip clip : effects.values())
      {
        applyVolume(clip);
      }
      if (musicClip != null)
      {
        applyVolume(musicClip);
      }
      if (musicRequested && musicEnabled && volume > 0)
      {
        startMusicOnAudioThread();
      }
      else
      {
        stopMusicOnAudioThread();
      }
    });
  }

  void play(Effect effect)
  {
    if (!effectsEnabled || volume == 0)
    {
      return;
    }
    execute(() ->
    {
      Clip clip = effects.get(effect);
      if (clip == null)
      {
        clip = createClip(tone(effect.frequency, effect.durationMillis));
        if (clip == null)
        {
          return;
        }
        effects.put(effect, clip);
      }
      applyVolume(clip);
      clip.stop();
      clip.setFramePosition(0);
      clip.start();
    });
  }

  void startMusic()
  {
    musicRequested = true;
    if (musicEnabled && volume > 0)
    {
      execute(this::startMusicOnAudioThread);
    }
  }

  void stopMusic()
  {
    musicRequested = false;
    execute(this::stopMusicOnAudioThread);
  }

  private void startMusicOnAudioThread()
  {
    if (!musicRequested || !musicEnabled || volume == 0)
    {
      return;
    }
    if (musicClip == null)
    {
      musicClip = createClip(melody());
      if (musicClip == null)
      {
        return;
      }
    }
    applyVolume(musicClip);
    if (!musicClip.isRunning())
    {
      musicClip.setFramePosition(0);
      musicClip.loop(Clip.LOOP_CONTINUOUSLY);
    }
  }

  private void stopMusicOnAudioThread()
  {
    if (musicClip != null)
    {
      musicClip.stop();
    }
  }

  private Clip createClip(byte[] samples)
  {
    Clip clip = null;
    try
    {
      clip = AudioSystem.getClip();
      clip.open(FORMAT, samples, 0, samples.length);
      applyVolume(clip);
      return clip;
    }
    catch (LineUnavailableException | IllegalArgumentException e)
    {
      if (clip != null)
      {
        clip.close();
      }
      if (!warnedUnavailable)
      {
        System.err.printf("Game audio is unavailable: %s%n", e.getMessage());
        warnedUnavailable = true;
      }
      return null;
    }
  }

  private void applyVolume(Clip clip)
  {
    if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN))
    {
      FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
      float decibels = volume == 0 ? gain.getMinimum() : (float) (20 * Math.log10(volume / 100.0));
      gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels)));
    }
  }

  private static byte[] tone(int frequency, int durationMillis)
  {
    int sampleCount = (int) (FORMAT.getSampleRate() * durationMillis / 1000.0);
    byte[] samples = new byte[sampleCount * Short.BYTES];
    for (int i = 0; i < sampleCount; i++)
    {
      double fade = Math.min(1.0, Math.min(i / 150.0, (sampleCount - i) / 300.0));
      writeSample(samples, i, Math.sin(2 * Math.PI * frequency * i / FORMAT.getSampleRate()) * 0.6 * fade);
    }
    return samples;
  }

  private static byte[] melody()
  {
    int[] notes = {440, 523, 659, 523, 392, 494, 587, 494, 349, 440, 523, 440, 392, 494, 587, 494};
    int samplesPerNote = (int) (FORMAT.getSampleRate() * 0.18);
    byte[] samples = new byte[notes.length * samplesPerNote * Short.BYTES];
    for (int noteIndex = 0; noteIndex < notes.length; noteIndex++)
    {
      int start = noteIndex * samplesPerNote;
      for (int i = 0; i < samplesPerNote; i++)
      {
        double fade = Math.min(1.0, Math.min(i / 150.0, (samplesPerNote - i) / 300.0));
        writeSample(samples, start + i,
            Math.sin(2 * Math.PI * notes[noteIndex] * i / FORMAT.getSampleRate()) * 0.35 * fade);
      }
    }
    return samples;
  }

  private static void writeSample(byte[] samples, int sampleIndex, double amplitude)
  {
    short value = (short) (amplitude * Short.MAX_VALUE);
    int offset = sampleIndex * Short.BYTES;
    samples[offset] = (byte) value;
    samples[offset + 1] = (byte) (value >>> 8);
  }

  private synchronized void execute(Runnable action)
  {
    if (!closed)
    {
      audioThread.execute(action);
    }
  }

  @Override
  public synchronized void close()
  {
    if (closed)
    {
      return;
    }
    closed = true;
    audioThread.execute(() ->
    {
      stopMusicOnAudioThread();
      if (musicClip != null)
      {
        musicClip.close();
      }
      effects.values().forEach(Clip::close);
      effects.clear();
    });
    audioThread.shutdown();
  }
}
