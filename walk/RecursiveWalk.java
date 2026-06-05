package info.kgeorgiy.ja.Seleznev.walk;

import java.io.*;

public class RecursiveWalk extends CustomWalk {
    public static void main(String[] args) {
        new RecursiveWalk().walkMain(args);
    }

    @Override
    void writerInit(BufferedWriter fileWriter) {
        hashWriter = new FileHashWriter(fileWriter);
        visitor = new CustomVisitor(hashWriter);
    }
}
