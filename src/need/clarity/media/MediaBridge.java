package need.clarity.media;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.ProcessBuilder.Redirect;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class MediaBridge {
   private static final MediaBridge.Snapshot EMPTY;
   private static volatile MediaBridge.Snapshot current;
   private static volatile boolean wanted;
   private static Thread worker;
   private static Process mediaProcess;
   private static Path cmdFile;
   private static long nextRestartAtMs;
   private static final String WIN_SCRIPT;
   private static final int MAX_ART_BYTES = 4 * 1024 * 1024;
   private static final int MAX_PROCESS_OUTPUT_BYTES = 8 * 1024 * 1024;

   private MediaBridge() {
   }

   public static MediaBridge.Snapshot get() {
      return current;
   }

   public static synchronized void ensureStarted() {
      wanted = true;
      if (worker == null || !worker.isAlive()) {
         if (System.currentTimeMillis() >= nextRestartAtMs) {
            nextRestartAtMs = System.currentTimeMillis() + 5000L;
            String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
            Runnable platformWorker;
            if (osName.contains("win")) {
               platformWorker = MediaBridge::runWindows;
            } else if (osName.contains("mac")) {
               platformWorker = MediaBridge::runMac;
            } else {
               platformWorker = MediaBridge::runLinux;
            }

            Thread mediaWorker = new Thread(platformWorker, "Clarity-MediaBridge");
            worker = mediaWorker;
            worker.setDaemon(true);
            worker.start();
         }
      }
   }

   public static synchronized void stop() {
      wanted = false;
      Process activeProcess = mediaProcess;
      if (activeProcess != null) {
         activeProcess.destroyForcibly();
      }

      mediaProcess = null;
      Thread mediaWorker = worker;
      if (mediaWorker != null) {
         mediaWorker.interrupt();
      }

      worker = null;
      current = EMPTY;
   }

   public static void next() {
      command("next");
   }

   public static void previous() {
      command("prev");
   }

   public static void playPause() {
      command("toggle");
   }

   private static void command(String command) {
      Runnable commandTask = () -> {
         String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
         if (osName.contains("win")) {
            Path commandFile = cmdFile;
            if (commandFile != null) {
               try {
                  Files.writeString(commandFile, command, StandardCharsets.UTF_8);
               } catch (Throwable ignored) {
               }
            }
            return;
         }

         if (osName.contains("mac")) {
            String playerCommand = switch (command) {
               case "prev" -> "previous";
               case "next" -> "next";
               default -> "togglePlayPause";
            };
            try {
               runControlCommand(new String[]{"nowplaying-cli", playerCommand});
            } catch (Throwable ignored) {
            }
            return;
         }

         String playerctlCommand = switch (command) {
            case "prev" -> "previous";
            case "next" -> "next";
            default -> "play-pause";
         };
         try {
            runControlCommand(new String[]{"playerctl", playerctlCommand});
         } catch (Throwable ignored) {
         }
      };

      Thread commandThread = new Thread(commandTask, "Clarity-MediaCmd");
      commandThread.setDaemon(true);
      commandThread.start();
   }

   private static void apply(
      boolean active,
      boolean playing,
      String title,
      String artist,
      String album,
      String applicationName,
      double positionSeconds,
      double durationSeconds,
      byte[] artwork,
      boolean forceArtworkRefresh
   ) {
      MediaBridge.Snapshot previousSnapshot = current;
      if (!active) {
         int artworkVersion = previousSnapshot.artworkBytes != null ? 1001 : previousSnapshot.artworkVersion;
         current = new MediaBridge.Snapshot(false, false, "", "", "", "", 0.0, 0.0, 0L, null, artworkVersion, null);
         return;
      }

      boolean sameTrack = previousSnapshot.active
         && !forceArtworkRefresh
         && eq(previousSnapshot.title, title)
         && eq(previousSnapshot.artist, artist);
      byte[] displayedArtwork = sameTrack ? previousSnapshot.artworkBytes : null;
      int artworkVersion = previousSnapshot.artworkVersion;
      if (artwork != null) {
         displayedArtwork = artwork;
         artworkVersion = 1001;
      } else if (!sameTrack && previousSnapshot.artworkBytes != null) {
         artworkVersion = 1001;
      }

      double displayedPosition = positionSeconds;
      long positionStampNanos = System.nanoTime();
      if (sameTrack
         && previousSnapshot.playing == playing
         && Math.abs(previousSnapshot.durationSeconds - durationSeconds) < 0.5
         && Math.abs(previousSnapshot.position() - positionSeconds) < 1.25) {
         displayedPosition = previousSnapshot.positionSeconds;
         positionStampNanos = previousSnapshot.positionUpdatedAtNanos;
      }

      current = new MediaBridge.Snapshot(
         true,
         playing,
         title,
         artist,
         album,
         applicationName,
         displayedPosition,
         durationSeconds,
         positionStampNanos,
         displayedArtwork,
         artworkVersion,
         null
      );
   }

   private static boolean eq(String first, String second) {
      return first == null ? second == null : first.equals(second);
   }

   private static void fail(String errorMessage) {
      current = new MediaBridge.Snapshot(false, false, "", "", "", "", 0.0, 0.0, 0L, null, current.artworkVersion, errorMessage);
   }

   private static void runWindows() {
      Path tempDirectory = null;
      Path scriptPath = null;
      Path commandPath = null;
      Process windowsProcess = null;

      try {
         Path tempRoot = Path.of(System.getProperty("java.io.tmpdir"));
         tempDirectory = Files.createTempDirectory(tempRoot, "clarity_media-");
         scriptPath = tempDirectory.resolve("media.ps1");
         byte[] scriptBytes = WIN_SCRIPT.getBytes(StandardCharsets.UTF_8);
         byte[] bom = new byte[]{-17, -69, -65};
         byte[] scriptFileBytes = new byte[bom.length + scriptBytes.length];
         System.arraycopy(bom, 0, scriptFileBytes, 0, bom.length);
         System.arraycopy(scriptBytes, 0, scriptFileBytes, bom.length, scriptBytes.length);
         Files.write(scriptPath, scriptFileBytes);

         commandPath = tempDirectory.resolve("cmd.txt");
         cmdFile = commandPath;
         String[] command = new String[]{
            "powershell.exe",
            "-NoProfile",
            "-NonInteractive",
            "-WindowStyle",
            "Hidden",
            "-File",
            scriptPath.toString(),
            commandPath.toString()
         };
         ProcessBuilder builder = new ProcessBuilder(command);
         builder.redirectErrorStream(false).redirectError(Redirect.DISCARD);
         windowsProcess = builder.start();
         mediaProcess = windowsProcess;

         int previousId = -1;
         try (BufferedReader reader = new BufferedReader(new InputStreamReader(windowsProcess.getInputStream(), StandardCharsets.UTF_8))) {
            while (wanted) {
               String line = reader.readLine();
               if (line == null) {
                  break;
               }

               if (!line.isEmpty() && line.charAt(0) == '\ufeff') {
                  line = line.substring(1);
               }

               if (!line.isEmpty() && line.charAt(0) == '{') {
                  try {
                     JsonObject json = JsonParser.parseString(line).getAsJsonObject();
                     if (json.has("error")) {
                        fail(json.get("error").getAsString());
                        break;
                     }

                     if (json.has("active") && json.get("active").getAsBoolean()) {
                        int id = json.get("id").getAsInt();
                        byte[] artworkBytes = json.has("thumb")
                           ? decodeArt(json.get("thumb").getAsString())
                           : null;
                        boolean playing = json.get("playing").getAsBoolean();
                        String title = str(json, "title");
                        String artist = str(json, "artist");
                        String album = str(json, "album");
                        String applicationName = friendlyApp(str(json, "app"));
                        double position = json.get("pos").getAsDouble();
                        double duration = json.get("dur").getAsDouble();
                        boolean trackChanged = id != previousId;
                        apply(true, playing, title, artist, album, applicationName, position, duration, artworkBytes, trackChanged);
                        previousId = id;
                     } else {
                        apply(false, false, "", "", "", "", 0.0, 0.0, null, false);
                     }
                  } catch (Throwable ignored) {
                  }
               }
            }
         }
      } catch (Throwable ignored) {
         fail("PowerShell unavailable");
      } finally {
         if (windowsProcess != null) {
            try {
               windowsProcess.destroyForcibly();
               windowsProcess.waitFor(2L, TimeUnit.SECONDS);
            } catch (InterruptedException interrupted) {
               Thread.currentThread().interrupt();
            } catch (SecurityException ignored) {
            }
         }
         if (windowsProcess != null && mediaProcess == windowsProcess) {
            mediaProcess = null;
         }
         if (commandPath != null && commandPath.equals(cmdFile)) {
            cmdFile = null;
         }
         scheduleDeleteOnExit(tempDirectory);
         deleteTempPath(commandPath);
         deleteTempPath(scriptPath);
         deleteTempPath(tempDirectory);
      }
   }

   private static void scheduleDeleteOnExit(Path path) {
      if (path != null) {
         try {
            path.toFile().deleteOnExit();
         } catch (SecurityException ignored) {
         }
      }
   }

   private static void deleteTempPath(Path path) {
      if (path != null) {
         try {
            Files.deleteIfExists(path);
         } catch (IOException | SecurityException ignored) {
            scheduleDeleteOnExit(path);
         }
      }
   }

   private static byte[] decodeArt(String encoded) {
      if (encoded == null || encoded.length() > 4L * ((MAX_ART_BYTES + 2L) / 3L)) {
         return null;
      }

      try {
         byte[] artworkBytes = Base64.getDecoder().decode(encoded.trim());
         return artworkBytes.length <= MAX_ART_BYTES ? artworkBytes : null;
      } catch (IllegalArgumentException ignored) {
         return null;
      }
   }

   private static String str(JsonObject json, String propertyName) {
      return json.has(propertyName) && !json.get(propertyName).isJsonNull() ? json.get(propertyName).getAsString() : "";
   }

   private static String friendlyApp(String appIdentifier) {
      String normalizedApp = appIdentifier == null ? "" : appIdentifier.toLowerCase(Locale.ROOT);
      if (normalizedApp.contains("spotify")) {
         return "Spotify";
      } else if (normalizedApp.contains("chrome")) {
         return "Chrome";
      } else if (normalizedApp.contains("msedge") || normalizedApp.contains("edge")) {
         return "Edge";
      } else if (normalizedApp.contains("firefox")) {
         return "Firefox";
      } else if (normalizedApp.contains("brave")) {
         return "Brave";
      } else if (normalizedApp.contains("opera")) {
         return "Opera";
      } else if (normalizedApp.contains("vlc")) {
         return "VLC";
      } else {
         return !normalizedApp.contains("music") && !normalizedApp.contains("itunes") ? "" : "Music";
      }
   }

   private static void runControlCommand(String[] command) throws IOException, InterruptedException {
      Process process = new ProcessBuilder(command)
         .redirectErrorStream(true)
         .redirectOutput(Redirect.DISCARD)
         .start();

      try {
         if (!process.waitFor(3L, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            process.waitFor(1L, TimeUnit.SECONDS);
         }
      } finally {
         if (process.isAlive()) {
            process.destroyForcibly();
            try {
               process.waitFor(1L, TimeUnit.SECONDS);
            } catch (InterruptedException interrupted) {
               Thread.currentThread().interrupt();
            }
         }
      }
   }

   private static List<String> finishOutputProcess(Process process) throws IOException, InterruptedException {
      FutureTask<byte[]> outputTask = new FutureTask<>(
         () -> process.getInputStream().readNBytes(MAX_PROCESS_OUTPUT_BYTES + 1)
      );
      Thread outputReader = new Thread(outputTask, "Clarity-MediaProcessOutput");
      outputReader.setDaemon(true);
      outputReader.start();

      try {
         if (!process.waitFor(3L, TimeUnit.SECONDS)) {
            return List.of();
         }

         byte[] output;
         try {
            output = outputTask.get(1L, TimeUnit.SECONDS);
         } catch (ExecutionException | TimeoutException ignored) {
            return List.of();
         }

         if (output.length > MAX_PROCESS_OUTPUT_BYTES) {
            return List.of();
         }

         String text = new String(output, StandardCharsets.UTF_8);
         if (text.isEmpty()) {
            return List.of();
         }

         return new ArrayList<>(Arrays.asList(text.split("\\R", -1)));
      } finally {
         if (process.isAlive()) {
            process.destroyForcibly();
         }
         try {
            process.getInputStream().close();
         } catch (IOException ignored) {
         }
         outputTask.cancel(true);
         if (process.isAlive()) {
            try {
               process.waitFor(1L, TimeUnit.SECONDS);
            } catch (InterruptedException interrupted) {
               Thread.currentThread().interrupt();
            }
         }
      }
   }

   private static void runLinux() {
      String lastArtworkUri = null;
      String lastTrackKey = "";
      boolean reportedMissingPlayerctl = false;

      while (wanted && !Thread.currentThread().isInterrupted()) {
         try {
            String separator = "\u001f";
            String format = "{{status}}"
               + separator
               + "{{title}}"
               + separator
               + "{{artist}}"
               + separator
               + "{{album}}"
               + separator
               + "{{mpris:length}}"
               + separator
               + "{{position}}"
               + separator
               + "{{mpris:artUrl}}"
               + separator
               + "{{playerName}}";
            Process metadataProcess = new ProcessBuilder("playerctl", "metadata", "--format", format)
               .redirectErrorStream(false)
               .redirectError(Redirect.DISCARD)
               .start();
            List<String> outputLines = finishOutputProcess(metadataProcess);
            String metadataLine = outputLines.isEmpty() ? null : outputLines.get(0);
            if (metadataLine != null && !metadataProcess.isAlive() && metadataProcess.exitValue() == 0) {
               String[] fields = metadataLine.split(separator, -1);
               if (fields.length >= 8) {
                  boolean playing = "Playing".equalsIgnoreCase(fields[0]);
                  double durationSeconds = parseMicros(fields[4]);
                  double positionSeconds = parseMicros(fields[5]);
                  String trackKey = fields[1] + "|" + fields[2] + "|" + fields[3];
                  boolean trackChanged = !trackKey.equals(lastTrackKey);
                  if (trackChanged) {
                     lastTrackKey = trackKey;
                     lastArtworkUri = null;
                  }

                  byte[] artwork = null;
                  String artworkUri = fields[6];
                  if (artworkUri != null && !artworkUri.isBlank() && !artworkUri.equals(lastArtworkUri)) {
                     artwork = fetchArt(artworkUri);
                     if (artwork != null) {
                        lastArtworkUri = artworkUri;
                     }
                  }

                  apply(true, playing, fields[1], fields[2], fields[3], cap(fields[7]), positionSeconds, durationSeconds, artwork, trackChanged);
               }
            } else {
               apply(false, false, "", "", "", "", 0.0, 0.0, null, false);
            }
         } catch (IOException unavailable) {
            if (!reportedMissingPlayerctl) {
               fail("playerctl not found");
               reportedMissingPlayerctl = true;
            }
         } catch (InterruptedException interrupted) {
            return;
         } catch (Throwable ignored) {
         }

         try {
            Thread.sleep(1000L);
         } catch (InterruptedException interrupted) {
            return;
         }
      }
   }

   private static double parseMicros(String microseconds) {
      try {
         return Double.parseDouble(microseconds.trim()) / 1000000.0;
      } catch (Throwable ignored) {
         return 0.0;
      }
   }

   private static String cap(String appName) {
      if (appName == null || appName.isEmpty()) {
         return "";
      }

      String normalizedAppName = appName.toLowerCase(Locale.ROOT);
      if (normalizedAppName.startsWith("spotify")) {
         return "Spotify";
      } else if (normalizedAppName.startsWith("chrom")) {
         return "Chrome";
      } else if (normalizedAppName.startsWith("firefox")) {
         return "Firefox";
      } else {
         return Character.toUpperCase(normalizedAppName.charAt(0)) + normalizedAppName.substring(1);
      }
   }

   private static byte[] fetchArt(String artworkLocation) {
      try {
         URI uri = URI.create(artworkLocation.trim());
         String authority = uri.getRawAuthority();
         if (!"file".equalsIgnoreCase(uri.getScheme())
            || uri.isOpaque()
            || uri.getRawQuery() != null
            || uri.getRawFragment() != null
            || (authority != null && !authority.isEmpty())) {
            return null;
         }

         Path path = Path.of(uri);
         if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
            return null;
         }

         try (FileChannel channel = FileChannel.open(path, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            long size = channel.size();
            if (size <= 64L || size > MAX_ART_BYTES) {
               return null;
            }

            ByteBuffer data = ByteBuffer.allocate((int)size);
            while (data.hasRemaining()) {
               int bytesRead = channel.read(data);
               if (bytesRead <= 0) {
                  break;
               }
            }

            if (data.position() <= 64) {
               return null;
            }

            byte[] artworkBytes = new byte[data.position()];
            data.flip();
            data.get(artworkBytes);
            return artworkBytes;
         }
      } catch (Throwable ignored) {
      }

      return null;
   }

   private static void runMac() {
      String lastTrackKey = "";
      String lastArtworkHash = "";
      boolean reportedMissingNowPlayingCli = false;

      while (wanted && !Thread.currentThread().isInterrupted()) {
         try {
            String[] command = {"nowplaying-cli", "get", "title", "artist", "album", "duration", "elapsedTime", "playbackRate", "artworkData"};
            Process metadataProcess = new ProcessBuilder(command)
               .redirectErrorStream(false)
               .redirectError(Redirect.DISCARD)
               .start();
            List<String> outputLines = finishOutputProcess(metadataProcess);
            if (outputLines.size() >= 6 && !"(null)".equals(outputLines.get(0))) {
               String title = nn(outputLines.get(0));
               String artist = nn(outputLines.get(1));
               String album = nn(outputLines.get(2));
               double durationSeconds = num(outputLines.get(3));
               double positionSeconds = num(outputLines.get(4));
               double playbackRate = num(outputLines.get(5));
               String trackKey = title + "|" + artist + "|" + album;
               boolean trackChanged = !trackKey.equals(lastTrackKey);
               if (trackChanged) {
                  lastTrackKey = trackKey;
                  lastArtworkHash = "";
               }

               byte[] artwork = null;
               if (outputLines.size() >= 7 && !"(null)".equals(outputLines.get(6)) && !outputLines.get(6).isBlank()) {
                  String artworkHash = Integer.toString(outputLines.get(6).hashCode());
                  if (!artworkHash.equals(lastArtworkHash)) {
                     try {
                        artwork = decodeArt(outputLines.get(6).trim());
                        lastArtworkHash = artworkHash;
                     } catch (Throwable ignored) {
                     }
                  }
               }

               boolean playing = playbackRate > 0.0;
               apply(true, playing, title, artist, album, "", positionSeconds, durationSeconds, artwork, trackChanged);
            } else {
               apply(false, false, "", "", "", "", 0.0, 0.0, null, false);
            }
         } catch (IOException unavailable) {
            if (!reportedMissingNowPlayingCli) {
               fail("nowplaying-cli not found");
               reportedMissingNowPlayingCli = true;
            }
         } catch (InterruptedException interrupted) {
            return;
         } catch (Throwable ignored) {
         }

         try {
            Thread.sleep(1000L);
         } catch (InterruptedException interrupted) {
            return;
         }
      }
   }

   private static String nn(String value) {
      return value != null && !"(null)".equals(value) ? value : "";
   }

   private static double num(String value) {
      try {
         return Double.parseDouble(value.trim());
      } catch (Throwable ignored) {
         return 0.0;
      }
   }

   static {
      EMPTY = new MediaBridge.Snapshot(false, false, "", "", "", "", 0.0, 0.0, 0L, null, 0, null);
      current = EMPTY;
      String[] windowsScriptLines = {
         "param([string]$CmdFile)",
         "$ErrorActionPreference = 'SilentlyContinue'",
         "[Console]::OutputEncoding = New-Object System.Text.UTF8Encoding($false)",
         "Add-Type -AssemblyName System.Runtime.WindowsRuntime",
         "$asTaskGeneric = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object { $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]",
         "function Await($op, $type) {",
         "  $t = $asTaskGeneric.MakeGenericMethod($type).Invoke($null, @($op))",
         "  $t.Wait(-1) | Out-Null",
         "  $t.Result",
         "}",
         "$mgrType   = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType=WindowsRuntime]",
         "$propsType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties, Windows.Media.Control, ContentType=WindowsRuntime]",
         "$streamType = [Windows.Storage.Streams.IRandomAccessStreamWithContentType, Windows.Storage.Streams, ContentType=WindowsRuntime]",
         "$mgr = Await ($mgrType::RequestAsync()) $mgrType",
         "if ($mgr -eq $null) { [Console]::Out.WriteLine('{\"error\":\"no media session manager\"}'); exit 1 }",
         "function Get-Thumb($props) {",
         "  try {",
         "    $ref = $props.Thumbnail",
         "    if ($ref -eq $null) { return $null }",
         "    $stream = Await ($ref.OpenReadAsync()) $streamType",
         "    if ($stream -eq $null) { return $null }",
         "    $net = [System.IO.WindowsRuntimeStreamExtensions]::AsStreamForRead($stream)",
         "    $ms = New-Object System.IO.MemoryStream",
         "    $net.CopyTo($ms)",
         "    $net.Dispose()",
         "    if ($ms.Length -lt 64) { return $null }",
         "    return [Convert]::ToBase64String($ms.ToArray())",
         "  } catch { return $null }",
         "}",
         "$lastKey = ''; $id = 0; $thumbSent = $false; $thumbTries = 0; $thumb = $null; $tick = 0",
         "while ($true) {",
         "  try {",
         "    if (Test-Path $CmdFile) {",
         "      $c = ([System.IO.File]::ReadAllText($CmdFile)).Trim()",
         "      Remove-Item $CmdFile -Force",
         "      $cs = $mgr.GetCurrentSession()",
         "      if ($cs -ne $null) {",
         "        if ($c -eq 'next')   { $null = $cs.TrySkipNextAsync() }",
         "        if ($c -eq 'prev')   { $null = $cs.TrySkipPreviousAsync() }",
         "        if ($c -eq 'toggle') { $null = $cs.TryTogglePlayPauseAsync() }",
         "      }",
         "    }",
         "    if ($tick % 2 -eq 0) {",
         "      $s = $mgr.GetCurrentSession()",
         "      if ($s -eq $null) {",
         "        [Console]::Out.WriteLine('{\"active\":false}')",
         "      } else {",
         "        $props = Await ($s.TryGetMediaPropertiesAsync()) $propsType",
         "        $tl = $s.GetTimelineProperties()",
         "        $status = $s.GetPlaybackInfo().PlaybackStatus.ToString()",
         "        $playing = ($status -eq 'Playing')",
         "        $start = $tl.StartTime.TotalSeconds; $end = $tl.EndTime.TotalSeconds",
         "        $dur = $end - $start; if ($dur -lt 0) { $dur = 0 }",
         "        $pos = $tl.Position.TotalSeconds - $start",
         "        if ($playing -and $tl.LastUpdatedTime.Year -gt 2000) { $pos += ([DateTimeOffset]::UtcNow - $tl.LastUpdatedTime).TotalSeconds }",
         "        if ($pos -lt 0) { $pos = 0 }; if ($dur -gt 0 -and $pos -gt $dur) { $pos = $dur }",
         "        $key = '' + $props.Title + '|' + $props.Artist + '|' + $props.AlbumTitle",
         "        if ($key -ne $lastKey) { $lastKey = $key; $id++; $thumb = $null; $thumbSent = $false; $thumbTries = 0 }",
         "        if (-not $thumbSent -and $thumb -eq $null -and $thumbTries -lt 8) { $thumb = Get-Thumb $props; $thumbTries++ }",
         "        $o = [ordered]@{ active = $true; id = $id; playing = $playing; title = [string]$props.Title; artist = [string]$props.Artist; album = [string]$props.AlbumTitle; app = [string]$s.SourceAppUserModelId; pos = [math]::Round($pos, 2); dur = [math]::Round($dur, 2) }",
         "        if (-not $thumbSent -and $thumb -ne $null) { $o['thumb'] = $thumb; $thumbSent = $true }",
         "        [Console]::Out.WriteLine(($o | ConvertTo-Json -Compress))",
         "      }",
         "      [Console]::Out.Flush()",
         "    }",
         "  } catch { }",
         "  $tick++",
         "  Start-Sleep -Milliseconds 250",
         "}"
      };
      WIN_SCRIPT = String.join("\n", windowsScriptLines);

      Runtime runtime = Runtime.getRuntime();
      Runnable shutdownTask = () -> {
         Process activeProcess = mediaProcess;
         if (activeProcess != null) {
            activeProcess.destroyForcibly();
         }
      };
      Thread shutdownHook = new Thread(shutdownTask, "Clarity-MediaBridge-Shutdown");
      runtime.addShutdownHook(shutdownHook);
   }

   public static final class Snapshot {
      public final boolean active;
      public final boolean playing;
      public final String title;
      public final String artist;
      public final String album;
      public final String applicationName;
      public final double positionSeconds;
      public final double durationSeconds;
      public final long positionUpdatedAtNanos;
      public final byte[] artworkBytes;
      public final int artworkVersion;
      public final String error;

      Snapshot(
         boolean active,
         boolean playing,
         String title,
         String artist,
         String album,
         String applicationName,
         double positionSeconds,
         double durationSeconds,
         long positionUpdatedAtNanos,
         byte[] artworkBytes,
         int artworkVersion,
         String error
      ) {
         this.active = active;
         this.playing = playing;
         this.title = title;
         this.artist = artist;
         this.album = album;
         this.applicationName = applicationName;
         this.positionSeconds = positionSeconds;
         this.durationSeconds = durationSeconds;
         this.positionUpdatedAtNanos = positionUpdatedAtNanos;
         this.artworkBytes = artworkBytes;
         this.artworkVersion = artworkVersion;
         this.error = error;
      }

      public double position() {
         double currentPositionSeconds = this.positionSeconds;
         if (this.playing) {
            currentPositionSeconds += (System.nanoTime() - this.positionUpdatedAtNanos) / 1.0E9;
         }

         if (this.durationSeconds > 0.0) {
            currentPositionSeconds = Math.min(currentPositionSeconds, this.durationSeconds);
         }

         return Math.max(0.0, currentPositionSeconds);
      }

      public double remaining() {
         double remainingSeconds;
         if (this.durationSeconds > 0.0) {
            remainingSeconds = Math.max(0.0, this.durationSeconds - this.position());
         } else {
            remainingSeconds = -1.0;
         }

         return remainingSeconds;
      }
   }
}
