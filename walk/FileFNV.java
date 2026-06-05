package info.kgeorgiy.ja.Seleznev.walk;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileFNV {
    static final int FNV_32_PRIME = 0x01000193;
    static final int FNV_32 = 0x811c9dc5;
    static final int BUFF_SIZE = 4096;

    public static int fileFNV(Path file) throws IOException {
        try (InputStream reader = Files.newInputStream(file)) {
            byte[] buff = new byte[BUFF_SIZE];
            int hval = FNV_32;
            int n;
            while ((n = reader.read(buff)) != -1) {
                for (int i = 0; i < n; i++) {
                    hval *= FNV_32_PRIME;
                    hval ^= buff[i] & 0xFF;
                }
            }
            return hval;
        }
    }
}
