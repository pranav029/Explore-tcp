package org.example;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

public class SocketReader implements Closeable {
    private static final int BUFFER_SIZE = 3;
    private static final int INVALID_SIZE = -1;
    private static final List<Integer> ENDLINE_CHARS = Arrays.stream(new int[]{'\n', '\r'})
            .boxed()
            .toList();

    private final InputStream inStream;

    public SocketReader(InputStream inStream) {
        this.inStream = inStream;
    }

    public byte[] getValue() {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();) {
            int size = getValueSize();
            if (size == INVALID_SIZE)
                return StringUtil.ERROR_MARKER.getBytes();

            System.out.println(size);

            //reading of actual value
            byte[] buffer = new byte[BUFFER_SIZE];
            int read = 0;
            while (read < size && inStream.available() > 0) {
                int toRead = Math.min(buffer.length, size - read);
                if (toRead > inStream.available())
                    break;
                int byteRead = inStream.read(buffer, 0, toRead);
                if (byteRead == -1) break;
                baos.write(buffer, 0, byteRead);
                read += byteRead;
            }

            if (read != size)
                return StringUtil.ERROR_MARKER.getBytes();
            //consume endline
            read();
            return baos.toByteArray();
        } catch (IOException | NullPointerException e) {
            System.err.println("HI");
            System.err.println(e.getMessage());
        }
        return StringUtil.ERROR_MARKER.getBytes();
    }

    public byte[] read() {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            int ch;
            while (inStream.available() > 0 && (ch = inStream.read()) != -1) {
                if (ENDLINE_CHARS.contains(ch)) {
                    break;
                }
                baos.write(ch);
            }
            return baos.toByteArray();
        } catch (IOException e) {
            System.err.println(e.getMessage());
            return null;
        }
    }

    private int getValueSize() {
        String sz = new String(read());

        if (sz.isBlank())
            return INVALID_SIZE;

        if (!StringUtil.isNumeric(sz))
            return INVALID_SIZE;

        return Integer.parseInt(sz);
    }

    @Override
    public void close() throws IOException {
        inStream.close();
    }
}
