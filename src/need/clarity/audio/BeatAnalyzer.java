package need.clarity.audio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.TargetDataLine;
import javax.sound.sampled.Mixer.Info;

public final class BeatAnalyzer {
   public static final int BANDS = 32;
   public static final String DESKTOP = "Desktop Audio";
   private static final int FFT_WINDOW_SIZE = 1024;
   private static final int SAMPLE_HOP_SIZE = 512;
   private static final float RATE = 44100.0F;
   private static final String[] LOOPBACK_HINTS = new String[]{
      "monitor", "stereo mix", "loopback", "what u hear", "wave out", "cable output", "blackhole", "soundflower", "mix"
   };
   private static final float[] bands = new float[32];
   private static final float[] peaks = new float[32];
   private static volatile float bass = 0.0F;
   private static final long[] beatTimes = new long[4];
   private static int beatIndex = 0;
   private static volatile boolean running = false;
   private static volatile boolean hasAudio = false;
   private static volatile String deviceName = "";
   private static volatile float sensitivity = 1.0F;
   private static Thread thread;
   private static String wantedDevice = null;

   private BeatAnalyzer() {
   }

   public static synchronized void start(String requestedDeviceName) {
      String normalizedDeviceName = requestedDeviceName == null ? "" : requestedDeviceName.trim();
      if (!running || !normalizedDeviceName.equals(wantedDevice)) {
         stop();
         wantedDevice = normalizedDeviceName;
         running = true;
         thread = new Thread(() -> loop(normalizedDeviceName), "clarity-music-beats");
         thread.setDaemon(true);
         thread.start();
      }
   }

   public static synchronized void stop() {
      running = false;
      if (thread != null) {
         thread.interrupt();
         thread = null;
      }

      hasAudio = false;
   }

   public static void setSensitivity(float requestedSensitivity) {
      sensitivity = Math.max(0.1F, requestedSensitivity);
   }

   public static boolean hasAudio() {
      return hasAudio;
   }

   public static String device() {
      return deviceName;
   }

   public static float bass() {
      return bass;
   }

   public static void copyBands(float[] outputBands, float[] outputPeaks) {
      synchronized (bands) {
         System.arraycopy(bands, 0, outputBands, 0, 32);
         System.arraycopy(peaks, 0, outputPeaks, 0, 32);
      }
   }

   public static void beatAges(float[] outputAges, long currentTimeNanos) {
      synchronized (beatTimes) {
         for (int ageIndex = 0; ageIndex < 4; ageIndex++) {
            long beatTime = beatTimes[(beatIndex - 1 - ageIndex + 8) % 4];
            outputAges[ageIndex] = beatTime == 0L ? -1.0F : (float)((currentTimeNanos - beatTime) / 1.0E9);
         }
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static void loop(String requestedDeviceName) {
      TargetDataLine audioLine = null;
      PulseCapture pulseCapture = null;
      boolean cleanupPending = false /* VF: Semaphore variable */;

      label428: {
         label429: {
            try {
               cleanupPending = true;
               boolean useDesktopCapture = requestedDeviceName.isEmpty() || requestedDeviceName.equalsIgnoreCase("auto") || requestedDeviceName.equalsIgnoreCase("Desktop Audio");
               if (useDesktopCapture) {
                  pulseCapture = PulseCapture.open("@DEFAULT_MONITOR@", 44100, 2, 2048);
                  if (pulseCapture != null) {
                     deviceName = "Desktop Audio (what your speakers play)";
                  } else if (requestedDeviceName.equalsIgnoreCase("Desktop Audio")) {
                  }
               }

               if (pulseCapture == null) {
                  audioLine = open(requestedDeviceName.equalsIgnoreCase("Desktop Audio") ? "" : requestedDeviceName);
               }

               if (pulseCapture == null && audioLine == null) {
                  cleanupPending = false;
                  break label428;
               }

               int channelCount = pulseCapture != null ? 2 : audioLine.getFormat().getChannels();
               byte[] audioBuffer = new byte[SAMPLE_HOP_SIZE * 2 * channelCount];
               float[] sampleWindow = new float[FFT_WINDOW_SIZE];
               float[] fftReal = new float[FFT_WINDOW_SIZE];
               float[] fftImaginary = new float[FFT_WINDOW_SIZE];
               float[] windowCoefficients = new float[FFT_WINDOW_SIZE];

               for (int windowIndex = 0; windowIndex < FFT_WINDOW_SIZE; windowIndex++) {
                  windowCoefficients[windowIndex] = (float)(0.5 - 0.5 * Math.cos((Math.PI * 2) * windowIndex / (FFT_WINDOW_SIZE - 1.0)));
               }

               float[] bandMagnitudePeaks = new float[32];
               Arrays.fill(bandMagnitudePeaks, 0.001F);
               float lowFrequencyAverage = 0.0F;
               float lowFrequencyPeak = 0.001F;
               long lastBeatTime = 0L;
               int samplesCollected = 0;
               hasAudio = true;

               while (running) {
                  if (Thread.currentThread().isInterrupted()) {
                     cleanupPending = false;
                     break label429;
                  }

                  int bytesRead;
                  if (pulseCapture != null) {
                     bytesRead = pulseCapture.read(audioBuffer) ? audioBuffer.length : -1;
                  } else {
                     bytesRead = audioLine.read(audioBuffer, 0, audioBuffer.length);
                  }

                  if (bytesRead < 0) {
                     cleanupPending = false;
                     break label429;
                  }

                  if (bytesRead > 0) {
                     int newSampleCount = bytesRead / (2 * channelCount);
                     System.arraycopy(sampleWindow, newSampleCount, sampleWindow, 0, FFT_WINDOW_SIZE - newSampleCount);

                     for (int sampleIndex = 0; sampleIndex < newSampleCount; sampleIndex++) {
                        float mixedSample = 0.0F;

                        for (int channelIndex = 0; channelIndex < channelCount; channelIndex++) {
                           int sampleByteOffset = (sampleIndex * channelCount + channelIndex) * 2;
                           mixedSample += (short)(audioBuffer[sampleByteOffset + 1] << 8 | audioBuffer[sampleByteOffset] & 255) / 32768.0F;
                        }

                        sampleWindow[FFT_WINDOW_SIZE - newSampleCount + sampleIndex] = mixedSample / channelCount;
                     }

                     samplesCollected = Math.min(FFT_WINDOW_SIZE, samplesCollected + newSampleCount);
                     if (samplesCollected >= FFT_WINDOW_SIZE) {
                        for (int coefficientIndex = 0; coefficientIndex < FFT_WINDOW_SIZE; coefficientIndex++) {
                           fftReal[coefficientIndex] = sampleWindow[coefficientIndex] * windowCoefficients[coefficientIndex];
                           fftImaginary[coefficientIndex] = 0.0F;
                        }

                        fft(fftReal, fftImaginary);
                        float[] normalizedBands = new float[32];
                        float lowFrequencyEnergy = 0.0F;

                        for (int bandIndex = 0; bandIndex < 32; bandIndex++) {
                           double lowerFrequency = 40.0 * Math.pow(400.0, bandIndex / 32.0);
                           double upperFrequency = 40.0 * Math.pow(400.0, (bandIndex + 1) / 32.0);
                           int lowerBin = Math.max(1, (int)(lowerFrequency * FFT_WINDOW_SIZE / 44100.0));
                           int upperBin = Math.max(lowerBin + 1, (int)(upperFrequency * FFT_WINDOW_SIZE / 44100.0));
                           float maxMagnitudeSquared = 0.0F;

                           for (int frequencyBin = lowerBin; frequencyBin < upperBin && frequencyBin < FFT_WINDOW_SIZE / 2; frequencyBin++) {
                              maxMagnitudeSquared = Math.max(maxMagnitudeSquared, fftReal[frequencyBin] * fftReal[frequencyBin] + fftImaginary[frequencyBin] * fftImaginary[frequencyBin]);
                           }

                           float bandMagnitude = (float)Math.sqrt(maxMagnitudeSquared);
                           bandMagnitudePeaks[bandIndex] = Math.max(Math.max(bandMagnitude, 0.05F), bandMagnitudePeaks[bandIndex] * 0.9985F);
                           float normalizedMagnitude = bandMagnitude / Math.max(bandMagnitudePeaks[bandIndex], 1.0E-4F);
                           normalizedBands[bandIndex] = (float)Math.pow(Math.min(1.0F, normalizedMagnitude), 0.8) * Math.min(1.0F, bandMagnitudePeaks[bandIndex] * 400.0F);
                           if (upperFrequency < 160.0) {
                              lowFrequencyEnergy += bandMagnitude;
                           }
                        }

                        float currentSensitivity = sensitivity;
                        synchronized (bands) {
                           for (int bandIndex = 0; bandIndex < 32; bandIndex++) {
                              float sensitivityAdjustedBand = Math.min(1.0F, normalizedBands[bandIndex] * currentSensitivity);
                              bands[bandIndex] = sensitivityAdjustedBand > bands[bandIndex] ? bands[bandIndex] + (sensitivityAdjustedBand - bands[bandIndex]) * 0.65F : bands[bandIndex] * 0.82F;
                              peaks[bandIndex] = Math.max(bands[bandIndex], peaks[bandIndex] - 0.012F);
                           }
                        }

                        lowFrequencyPeak = Math.max(lowFrequencyEnergy, lowFrequencyPeak * 0.999F);
                        lowFrequencyAverage = lowFrequencyAverage * 0.94F + lowFrequencyEnergy * 0.06F;
                        float bassRatio = lowFrequencyEnergy / Math.max(lowFrequencyPeak, 1.0E-4F);
                        bass = bass * 0.7F + Math.min(1.0F, bassRatio * currentSensitivity) * 0.3F;
                        long currentTimeNanos = System.nanoTime();
                        if (lowFrequencyEnergy > 0.8F && lowFrequencyEnergy > lowFrequencyAverage * (1.35F / Math.max(0.3F, currentSensitivity)) && bassRatio > 0.3F && currentTimeNanos - lastBeatTime > 180000000L) {
                           lastBeatTime = currentTimeNanos;
                           synchronized (beatTimes) {
                              beatTimes[beatIndex] = currentTimeNanos;
                              beatIndex = (beatIndex + 1) % 4;
                           }
                        }
                     }
                  }
               }

               cleanupPending = false;
               break label429;
            } catch (Throwable ignoredAudioFailure) {
               cleanupPending = false;
            } finally {
               if (cleanupPending) {
                  hasAudio = false;
                  if (audioLine != null) {
                     try {
                        audioLine.stop();
                        audioLine.close();
                     } catch (Throwable ignoredCleanupFailure) {
                     }
                  }

                  if (pulseCapture != null) {
                     pulseCapture.close();
                  }
               }
            }

            hasAudio = false;
            if (audioLine != null) {
               try {
                  audioLine.stop();
                  audioLine.close();
               } catch (Throwable ignoredFallbackStopFailure) {
               }
            }

            if (pulseCapture != null) {
               pulseCapture.close();
            }

            return;
         }

         hasAudio = false;
         if (audioLine != null) {
            try {
               audioLine.stop();
               audioLine.close();
            } catch (Throwable ignoredReturnStopFailure) {
            }
         }

         if (pulseCapture != null) {
            pulseCapture.close();
         }

         return;
      }

      hasAudio = false;
      if (audioLine != null) {
         try {
            audioLine.stop();
            audioLine.close();
         } catch (Throwable ignoredFinalStopFailure) {
         }
      }

      if (pulseCapture != null) {
         pulseCapture.close();
      }
   }

   private static TargetDataLine open(String requestedDeviceName) {
      AudioFormat[] supportedFormats = new AudioFormat[]{new AudioFormat(44100.0F, 16, 2, true, false), new AudioFormat(44100.0F, 16, 1, true, false)};
      ArrayList<Info> availableMixers = new ArrayList<>();

      for (Info mixerInfo : AudioSystem.getMixerInfo()) {
         Mixer mixer = AudioSystem.getMixer(mixerInfo);

         for (AudioFormat audioFormat : supportedFormats) {
            if (mixer.isLineSupported(new javax.sound.sampled.DataLine.Info(TargetDataLine.class, audioFormat))) {
               availableMixers.add(mixerInfo);
               break;
            }
         }
      }

      Info selectedMixerInfo = null;
      String normalizedDeviceName = requestedDeviceName.toLowerCase(Locale.ROOT);
      if (!normalizedDeviceName.isEmpty() && !normalizedDeviceName.equals("auto")) {
         for (Info exactMatchMixer : availableMixers) {
            if (exactMatchMixer.getName().equalsIgnoreCase(requestedDeviceName)) {
               selectedMixerInfo = exactMatchMixer;
               break;
            }
         }

         if (selectedMixerInfo == null) {
            for (Info partialMatchMixer : availableMixers) {
               if (label(partialMatchMixer).toLowerCase(Locale.ROOT).contains(normalizedDeviceName)) {
                  selectedMixerInfo = partialMatchMixer;
                  break;
               }
            }
         }

         if (selectedMixerInfo == null) {
         }
      }

      if (selectedMixerInfo == null) {
         for (String loopbackHint : LOOPBACK_HINTS) {
            for (Info candidateMixer : availableMixers) {
               if (label(candidateMixer).toLowerCase(Locale.ROOT).contains(loopbackHint)) {
                  selectedMixerInfo = candidateMixer;
                  break;
               }
            }

            if (selectedMixerInfo != null) {
               break;
            }
         }
      }

      for (AudioFormat audioFormat : supportedFormats) {
         try {
            javax.sound.sampled.DataLine.Info lineInfo = new javax.sound.sampled.DataLine.Info(TargetDataLine.class, audioFormat);
            TargetDataLine audioLine = selectedMixerInfo != null ? (TargetDataLine)AudioSystem.getMixer(selectedMixerInfo).getLine(lineInfo) : (TargetDataLine)AudioSystem.getLine(lineInfo);
            audioLine.open(audioFormat, 4096 * audioFormat.getChannels());
            audioLine.start();
            deviceName = selectedMixerInfo != null ? label(selectedMixerInfo) : "system default input";
            return audioLine;
         } catch (Throwable ignoredLineOpenFailure) {
         }
      }

      return null;
   }

   private static String label(Info mixerInfo) {
      return mixerInfo.getName() + " (" + mixerInfo.getDescription() + ")";
   }

   public static List<String> deviceNames() {
      ArrayList deviceNames = new ArrayList();
      if (PulseCapture.available()) {
         deviceNames.add("Desktop Audio");
      }

      AudioFormat stereoFormat = new AudioFormat(44100.0F, 16, 2, true, false);
      AudioFormat monoFormat = new AudioFormat(44100.0F, 16, 1, true, false);

      for (Info mixerInfo : AudioSystem.getMixerInfo()) {
         try {
            Mixer mixer = AudioSystem.getMixer(mixerInfo);
            if ((
                  mixer.isLineSupported(new javax.sound.sampled.DataLine.Info(TargetDataLine.class, stereoFormat))
                     || mixer.isLineSupported(new javax.sound.sampled.DataLine.Info(TargetDataLine.class, monoFormat))
               )
               && !deviceNames.contains(mixerInfo.getName())) {
               deviceNames.add(mixerInfo.getName());
            }
         } catch (Throwable ignoredMixerFailure) {
         }
      }

      return deviceNames;
   }

   public static String listDevices() {
      ArrayList deviceNames = new ArrayList();
      AudioFormat stereoFormat = new AudioFormat(44100.0F, 16, 2, true, false);

      for (Info mixerInfo : AudioSystem.getMixerInfo()) {
         Mixer mixer = AudioSystem.getMixer(mixerInfo);
         if (mixer.isLineSupported(new javax.sound.sampled.DataLine.Info(TargetDataLine.class, stereoFormat))
            || mixer.isLineSupported(new javax.sound.sampled.DataLine.Info(TargetDataLine.class, new AudioFormat(44100.0F, 16, 1, true, false)))) {
            deviceNames.add(mixerInfo.getName());
         }
      }

      return deviceNames.toString();
   }

   private static void fft(float[] realValues, float[] imaginaryValues) {
      int fftSize = realValues.length;
      int sampleIndex = 1;

      for (int reversedIndex = 0; sampleIndex < fftSize; sampleIndex++) {
         int bitMask;
         for (bitMask = fftSize >> 1; (reversedIndex & bitMask) != 0; bitMask >>= 1) {
            reversedIndex ^= bitMask;
         }

         reversedIndex ^= bitMask;
         if (sampleIndex < reversedIndex) {
            float temporaryValue = realValues[sampleIndex];
            realValues[sampleIndex] = realValues[reversedIndex];
            realValues[reversedIndex] = temporaryValue;
            temporaryValue = imaginaryValues[sampleIndex];
            imaginaryValues[sampleIndex] = imaginaryValues[reversedIndex];
            imaginaryValues[reversedIndex] = temporaryValue;
         }
      }

      for (byte stageLength = 2; stageLength <= fftSize; stageLength <<= 1) {
         double phaseStep = (-Math.PI * 2) / stageLength;
         float cosineStep = (float)Math.cos(phaseStep);
         float sineStep = (float)Math.sin(phaseStep);

         for (byte blockStart = 0; blockStart < fftSize; blockStart += stageLength) {
            float twiddleReal = 1.0F;
            float twiddleImaginary = 0.0F;

            for (int butterflyIndex = 0; butterflyIndex < stageLength / 2; butterflyIndex++) {
               int evenIndex = blockStart + butterflyIndex;
               int oddIndex = evenIndex + stageLength / 2;
               float oddReal = realValues[oddIndex] * twiddleReal - imaginaryValues[oddIndex] * twiddleImaginary;
               float oddImaginary = realValues[oddIndex] * twiddleImaginary + imaginaryValues[oddIndex] * twiddleReal;
               realValues[oddIndex] = realValues[evenIndex] - oddReal;
               imaginaryValues[oddIndex] = imaginaryValues[evenIndex] - oddImaginary;
               realValues[evenIndex] += oddReal;
               imaginaryValues[evenIndex] += oddImaginary;
               float nextTwiddleReal = twiddleReal * cosineStep - twiddleImaginary * sineStep;
               twiddleImaginary = twiddleReal * sineStep + twiddleImaginary * cosineStep;
               twiddleReal = nextTwiddleReal;
            }
         }
      }
   }
}
