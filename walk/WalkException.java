package info.kgeorgiy.ja.Seleznev.walk;

import java.io.IOException;

public class WalkException extends IOException {
    public WalkException(String message) {
        super(message);
    }

    public WalkException(String message, Throwable cause) {
        super(message, cause);
    }
}
