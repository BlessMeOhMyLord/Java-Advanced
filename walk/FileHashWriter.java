package info.kgeorgiy.ja.Seleznev.walk;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Path;

import static info.kgeorgiy.ja.Seleznev.walk.FileFNV.fileFNV;

public class FileHashWriter {
    private final BufferedWriter writer;

    public FileHashWriter(BufferedWriter writer) {
        this.writer = writer;
    }

    private void write(int hval, String file) throws WalkException {
        try {
            writer.write(String.format("%08x %s", hval, file));
            writer.newLine();
        } catch (IOException e) {
            throw new WalkException("Error writing to writer: " + writer, e);
        }

    }

    public void writeHash(Path file) throws WalkException {
        int hval;
        try {
            hval = fileFNV(file);
        } catch (IOException e) {
            hval = 0;
        }

        write(hval, file.toString());
    }

    public void writeZero(String file) throws WalkException {
        write(0, file);
    }

    public void writeZero(Path file) throws WalkException {
        write(0, file.toString());
    }
}
