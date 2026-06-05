package info.kgeorgiy.ja.Seleznev.walk;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;

public class CustomVisitor extends SimpleFileVisitor<Path> {
    private final FileHashWriter writer;

    public CustomVisitor(FileHashWriter fileWriter) {
        super();
        writer = fileWriter;
    }

    @Override
    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws WalkException {
        writer.writeHash(file);
        return FileVisitResult.CONTINUE;
    }

    @Override
    public FileVisitResult visitFileFailed(Path file, IOException exc) throws WalkException {
        writer.writeZero(file);
        return FileVisitResult.CONTINUE;
    }
}
