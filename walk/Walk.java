package info.kgeorgiy.ja.Seleznev.walk;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

public class Walk extends CustomWalk {
    public static void main(String[] args) {
        new Walk().walkMain(args);
    }

    @Override
    void writerInit(BufferedWriter fileWriter) {
        hashWriter = new FileHashWriter(fileWriter);
        visitor = new CustomVisitor(hashWriter) {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                hashWriter.writeZero(dir);
                return FileVisitResult.SKIP_SUBTREE;
            }
        };
    }
}
