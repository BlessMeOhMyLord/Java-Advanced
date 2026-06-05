package info.kgeorgiy.ja.Seleznev.implementor;

import org.junit.jupiter.api.Assertions;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.File;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * compile code
 * @author Georgiy Korneev (kgeorgiy@kgeorgiy.info)
 */
public enum Compiler {
    ;

    /**
     * Compiles the specified Java source files using the system Java compiler.
     * @param files source files to compile
     * @param dependencies classes whose code sources should be added to the compilation classpath
     * @param charset character encoding of the source files
     */
    public static void compile(
            final List<Path> files,
            final List<Class<?>> dependencies,
            final Charset charset
    ) {
        final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        Assertions.assertNotNull(compiler, "Could not find java compiler, include tools.jar to classpath");
        final String classpath = getClassPath(dependencies).stream()
                .map(Path::toString)
                .collect(Collectors.joining(File.pathSeparator));
        final String[] args = Stream.concat(
                Stream.of("-cp", classpath, "-encoding", charset.name()),
                files.stream().map(Path::toString)
        ).toArray(String[]::new);
        final int exitCode = compiler.run(null, null, null, args);
        Assertions.assertEquals(0, exitCode, "Compiler exit code");
    }

    /**
     * Returns paths that should be included in the compilation classpath
     * @param dependencies dependency classes
     * @return list of classpath entries for the specified classes
     */
    private static List<Path> getClassPath(final List<Class<?>> dependencies) {
        return dependencies.stream()
                .map(dependency -> {
                    try {
                        return Path.of(dependency.getProtectionDomain().getCodeSource().getLocation().toURI());
                    } catch (final URISyntaxException e) {
                        throw new AssertionError(e);
                    }
                })
                .toList();
    }
}
