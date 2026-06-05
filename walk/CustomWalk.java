package info.kgeorgiy.ja.Seleznev.walk;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

public abstract class CustomWalk {
    protected FileVisitor<Path> visitor;
    protected FileHashWriter hashWriter;

    abstract void writerInit(BufferedWriter fileWriter);

    protected void walkMain(String[] args) {
        try {
            walk(args);
        } catch (WalkException e) {
            System.err.println(e.getMessage());
        }
    }

    private void walk(String[] args) throws WalkException {
        if (args == null || args.length < 2 || args[0] == null || args[1] == null) {
            throw new WalkException("Usage: doesnt get files to read or write");
        }
        Path pathToRead;
        Path pathToWrite;
        try {
            pathToRead = Path.of(args[0]);
            pathToWrite = Path.of(args[1]);
        } catch (InvalidPathException e) {
            throw new WalkException("Invalid path" + e.getMessage());
        }

        try {
            Path dirs = pathToWrite.getParent();
            if (dirs != null) {
                Files.createDirectories(dirs);
            }
        } catch (IOException e) {
            System.err.println("Exception to dir writer " + e.getMessage());
        }

        try (BufferedWriter fileWriter = Files.newBufferedWriter(pathToWrite, StandardCharsets.UTF_8)) {
            writerInit(fileWriter);
            try (BufferedReader reader = Files.newBufferedReader(pathToRead, StandardCharsets.UTF_8)) {
                for (String line = readLine(reader, pathToRead);
                     line != null;
                     line = readLine(reader, pathToRead)) {
                    try {
                        Path file = Path.of(line);
                        Files.walkFileTree(file, visitor);
                    } catch (InvalidPathException e) {
                        hashWriter.writeZero(line);
                    } catch (IOException e) {
                        throw new WalkException("walkFileTree failed: " + e.getMessage());
                    }
                }
            } catch (IOException e) {
                throw new WalkException("I/O exception with fileReader: " + e.getMessage());
            }
        } catch (IOException e) {
            throw new WalkException("I/O exception with fileWriter: " + e.getMessage());
        }
    }

    private String readLine(BufferedReader reader, Path file) throws WalkException{
        try {
            return reader.readLine();
        } catch (IOException e) {
            throw new WalkException("I/O error while reading a line from input file: " + file.toString(), e);
        }
    }
}
