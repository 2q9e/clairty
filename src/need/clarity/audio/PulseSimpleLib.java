package need.clarity.audio;

import com.sun.jna.Library;
import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;

public interface PulseSimpleLib extends Library {
   int PA_STREAM_RECORD = 2;
   int PA_SAMPLE_S16LE = 3;

   Pointer pa_simple_new(
      String server,
      String clientName,
      int direction,
      String deviceName,
      String streamName,
      PaSampleSpec sampleSpec,
      Pointer channelMap,
      PaBufferAttr bufferAttributes,
      IntByReference errorCode
   );

   int pa_simple_read(Pointer simpleStream, byte[] data, NativeLong byteCount, IntByReference errorCode);

   void pa_simple_free(Pointer simpleStream);
}
