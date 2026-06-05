package info.kgeorgiy.ja.Seleznev.implementor;

import info.kgeorgiy.java.advanced.implementor.Compiler;
import info.kgeorgiy.java.advanced.implementor.Impler;
import info.kgeorgiy.java.advanced.implementor.ImplerException;
import info.kgeorgiy.java.advanced.implementor.tools.JarImpler;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.function.IntFunction;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Generates implementations for classes and interfaces.
 *
 * <p>This class implements both {@link Impler}
 * and {@link JarImpler} </p>
 */
public class Implementor implements Impler, JarImpler {
    /**
     * Visitor that recursively deletes files and directories.
     */
    public static final SimpleFileVisitor<Path> DELETE_VISITOR = new SimpleFileVisitor<>() {
        @Override
        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
            Files.delete(file);
            return FileVisitResult.CONTINUE;
        }

        @Override
        public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
            Files.delete(dir);
            return FileVisitResult.CONTINUE;
        }
    };

    /**
     * Implementation of token in jarFile
     * @param token type token to create implementation for.
     * @param jarFile target <var>.jar</var> file.
     * @throws ImplerException some Impler or files exception
     */
    @Override
    public void implementJar(Class<?> token, Path jarFile) throws ImplerException {
        Path parent = jarFile.getParent();
        Path tempDir;
        try {
            tempDir = Files.createDirectory(parent.resolve("tmp"));
        } catch (IOException e) {
            throw new ImplerException("Cannot create temp dir");
        }

        try {
            implement(token, tempDir);
            Path file = tempDir.resolve(token.getPackageName().replace('.', File.separatorChar))
                    .resolve(token.getSimpleName() + "Impl.java");
            Compiler.compile(List.of(file), List.of(token), StandardCharsets.UTF_8);

            Manifest manifest = new Manifest();
            manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
            manifest.getMainAttributes().put(Attributes.Name.MAIN_CLASS, "info.kgeorgiy.ja.Seleznev.implemenotr.Implementor");

            try (JarOutputStream jarOutputStream =
                         new JarOutputStream(Files.newOutputStream(jarFile), manifest)) {
                String entryPathInJar = token.getPackageName().replace('.', '/') + '/' +
                        token.getSimpleName() + "Impl.class";
                jarOutputStream.putNextEntry(new JarEntry(entryPathInJar));
                Files.copy(tempDir.resolve(entryPathInJar.replace('/', File.separatorChar)), jarOutputStream);
                jarOutputStream.closeEntry();
            } catch (IOException e) {
                throw new ImplerException("Cannot write jar file", e);
            }
        } finally {
            deleteAll(tempDir);
        }
    }

    /**
     * Recursive delete all files in tempDir
     * @param tempDir directory that will be deleted
     * @throws ImplerException exception if directory cannot be deleted
     */
    private void deleteAll(Path tempDir) throws ImplerException {
        try {
            Files.walkFileTree(tempDir, DELETE_VISITOR);
        } catch (IOException e) {
            throw new ImplerException("Cannot delete temp directory", e);
        }
    }

    /**
     * Creates a new {@code Implementor}.
     */
    public Implementor() {
    }

    /**
     * Write code of token into file className + Impl.java
     * @param token type token to create implementation for.
     * @param root root directory.
     * @throws ImplerException some Impler exception
     */
    @Override
    public void implement(Class<?> token, Path root) throws ImplerException {
        if (token == void.class) {
            throw new ImplerException("Cannot implement void");
        } else if (token == Enum.class) {
            throw new ImplerException("Cannot implement Enum");
        } else if (token.isSealed()) {
            throw new ImplerException("Cannot implement sealed");
        } else if (Modifier.isPrivate(token.getModifiers())) {
            throw new ImplerException("Cannot implement private");
        } else if (Modifier.isFinal(token.getModifiers())) {
            throw new ImplerException("Cannot implement final");
        } else if (token == Record.class) {
            throw new ImplerException("Cannot implement record");
        }

        Path path = root;
        if (!token.getPackageName().isEmpty()) {
            path = path.resolve(token.getPackageName().replace('.', File.separatorChar));
        }
        path = path.resolve(getImplName(token) + ".java");
        try {
            Files.createDirectories(path.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                generateCode(token, writer);
            }
        } catch (IOException e) {
            throw new ImplerException("Erorr writer", e);
        }
    }

    /**
     * Main method
     * @param args main arguments
     */
    public static void main(String[] args) {
        if (args == null) {
            System.out.println("Expected arguments");
            return;
        }

        try {
            Implementor implementor = new Implementor();
            if (args.length == 2) {
                implementor.implement(Class.forName(args[0]), Path.of(args[1]));
            } else if (args.length == 3) {
                implementor.implement(Class.forName(args[1]), Path.of(args[2]));
            } else {
                System.err.println("Some unexpected count of arguments");
            }
        } catch (ImplerException e) {
            System.err.println("Impler error" + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("Class not found exception" + e.getMessage());
        }
    }

    /**
     * Write class in file
     * @param token token
     * @param writer bufferedWriter to write
     * @throws ImplerException some Implemetor exception
     * @throws IOException writer exception
     */
    private void generateCode(Class<?> token, BufferedWriter writer) throws ImplerException, IOException {
        // note -- format string
        generatePackage(token, writer);
        writer.write(System.lineSeparator() + System.lineSeparator());
        generateClassHead(token, writer);
        writer.write(" {" + System.lineSeparator());
        generateConstructors(token, writer);
        writer.write(System.lineSeparator());
        generateMethods(token, writer);
        writer.write("}" + System.lineSeparator());
    }

    /**
     * Fabric for Nth throw ", "
     * @param length lentgh for fabric
     * @param f int function to geenrate argument by id
     * @return string of N length argument
     */
    private static String generateNthTimes(int length, IntFunction<String> f) {
        return IntStream.range(0, length).mapToObj(f).collect(Collectors.joining(", "));
    }

    /**
     * Replace all not ASCII characters on Java Unicode escape
     * @param str string for edit
     * @return edited string
     */
    private static String skipUnicode(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            sb.append(c < 127 ? c : String.format("\\u%04X", (int) c));
        }
        return sb.toString();
    }

    /**
     * Fabric of parameters of method and trows exception
     * @param parameterTypes method parameterTypes
     * @param exceptionsTypes method exceptionsTypes
     * @return parameterTypes + exceptionsTypes
     */
    public static String getParameters(Class<?>[] parameterTypes, Class<?>[] exceptionsTypes) {
        return "(" + generateNthTimes(parameterTypes.length,
                i -> skipUnicode(parameterTypes[i].getCanonicalName()) + " arg" + i) + ")" +
                (exceptionsTypes.length > 0 ? " throws " +
                        generateNthTimes(exceptionsTypes.length,
                                i -> skipUnicode(exceptionsTypes[i].getCanonicalName())) : "");
    }

    /**
     * Write in writer constructors without private modifiers
     * @param token token
     * @param writer bufferedWriter to write
     * @throws ImplerException if there is no constructors without private modifiers
     * @throws IOException writer exception
     */
    private void generateConstructors(Class<?> token, BufferedWriter writer) throws ImplerException, IOException {
        if (token.isInterface()) {
            return;
        }

        Constructor<?>[] constructors = Arrays.stream(token.getDeclaredConstructors())
                .filter(m -> !Modifier.isPrivate(m.getModifiers())).toArray(Constructor[]::new);

        if (constructors.length == 0) {
            throw new ImplerException("No not private constructors");
        }

        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameters = constructor.getParameterTypes();
            writer.write("\tpublic " + skipUnicode(getImplName(token)) +
                    getParameters(parameters, constructor.getExceptionTypes()) + System.lineSeparator()
                    + " {" + System.lineSeparator()
                    + "\t\tsuper(" + generateNthTimes(parameters.length, i -> "arg" + i) + ");" +
                    System.lineSeparator() + "\t}" + System.lineSeparator());
        }
    }

    /**
     * Get Implm name
     * @param token token
     * @return implementation class name consisting of the token simple name followed by {@code Impl}
     */
    private String getImplName(Class<?> token) {
        return token.getSimpleName() + "Impl";
    }

    /**
     * Write in writer package of class
     * @param token token
     * @param writer bufferedWriter to write
     * @throws IOException writer exception
     */
    private void generatePackage(Class<?> token, BufferedWriter writer) throws IOException {
        writer.write("package " + skipUnicode(token.getPackageName()) + ";");
    }

    /**
     * Write in writer class Head
     * @param token token
     * @param writer bufferedWriter to write
     * @throws IOException writer exception
     */
    private void generateClassHead(Class<?> token, BufferedWriter writer) throws IOException {
        writer.write("public class " + skipUnicode(getImplName(token)) +
                (token.isInterface() ? " implements " : " extends ") + skipUnicode(token.getCanonicalName()));
    }

    /**
     * Wrapper around {@link Method} used to compare methods by signature
     * for implementation generation purposes.
     *
     * @param method Writer used to output generated source code.
     */
     private record CustomMethod(Method method) {
     /**
      * Creates a wrapper for the specified method.
      *
      * @param method method to wrap
      */
     private CustomMethod {
     }

         /**
          * Just equals
          *
          * @param o the reference object with which to compare.
          * @return o.equals(o2)
          */
         @Override
         public boolean equals(Object o) {
             if (o instanceof CustomMethod(Method method1)) {
                 return method.getName().equals(method1.getName())
                         && Arrays.equals(method.getParameterTypes(), method1.getParameterTypes());
             }
             return false;
         }

         /**
          * Just hashcode
          *
          * @return hash
          */
         @Override
         public int hashCode() {
             return Objects.hash(method.getName(), Arrays.hashCode(method.getParameterTypes()));
         }

         /**
          * Check method is abstracted
          *
          * @return method is abstracted
          */
         public boolean isAbstract() {
             return Modifier.isAbstract(method.getModifiers());
         }

         /**
          * Check method is private or static
          *
          * @return boolean of private or static
          */
         public boolean isStaticPrivateMods() {
             return Modifier.isPrivate(method.getModifiers())
                     || Modifier.isStatic(method.getModifiers());
         }

         /**
          * Check is method has any private types that is can not be implemented
          *
          * @return {@code true} if the method has private;
          *          {@code false} otherwise
          */
         public boolean isNotSupported() {
             return Stream.concat(Arrays.stream(method.getParameterTypes()), Arrays.stream(method.getExceptionTypes()))
                     .anyMatch(t -> Modifier.isPrivate(t.getModifiers())) ||
                     Modifier.isPrivate(method.getReturnType().getModifiers());
         }

         /**
          * Generate String of method
          *
          * @return String of full method
          */
         public String generateMethod() {
             return generateHeader() + " {" + System.lineSeparator() + "\t\t" + generateBody()
                     + System.lineSeparator() + "\t}" + System.lineSeparator();
         }

         /**
          * Generate String of header method
          *
          * @return String Header of Method
          */
         private String generateHeader() {
             return "\tpublic " + skipUnicode(method.getReturnType().getCanonicalName()) + " " + skipUnicode(method.getName()) +
                     getParameters(method.getParameterTypes(), method.getExceptionTypes());
         }

         /**
          * Generate String of body method
          *
          *<p>The generated body returns a default value appropriate for the method
          *  return type. For {@code void} methods, the body is empty.</p>
          *
          * @return String of Body of method
          */
         private String generateBody() {
             Class<?> returnType = method.getReturnType();
             if (returnType == void.class) {
                 return "";
             }
             return "return " + (returnType == boolean.class ? "false" : returnType.isPrimitive() ? "0" : null) + ";";
         }

     }

    /** Choose method from array that need to be implemented
     *
     * @param methods current methods that can be implemented
     * @param implemented visited implemented methods
     * @param abstracted abstracted method required to be implemented
     * @throws ImplerException if method has any private type that is not supported
     */
    private void implMethods(Method[] methods, Set <CustomMethod> implemented, Set<CustomMethod> abstracted) throws ImplerException {
        for (Method method_ : methods) {
            CustomMethod method = new CustomMethod(method_);
            if (method.isStaticPrivateMods()) {
                continue;
            }
            if (method.isNotSupported()) {
                throw new ImplerException("Private type is not supported");
            }
            if (method.isAbstract()) {
                if (!(implemented.contains(method) || abstracted.contains(method))) {
                    abstracted.add(method);
                }
            } else {
                implemented.add(method);
            }
        }
    }

    /**
     * Generate abstracted and methods in interface that not implemented yet
     * @param token token
     * @param writer bufferedWriter to write
     * @throws ImplerException if method has private typres
     * @throws IOException writer exception
     */
    private void generateMethods(Class<?> token, BufferedWriter writer) throws ImplerException, IOException {
        Set<CustomMethod> implemented = new HashSet<>();
        Set<CustomMethod> abstracted = new HashSet<>();

        implMethods(token.getMethods(), implemented, abstracted);

        for (Class<?> curr = token; curr != null; curr = curr.getSuperclass()) {
            implMethods(curr.getDeclaredMethods(), implemented, abstracted);
        }

        writer.write(abstracted.stream().map(CustomMethod::generateMethod).collect(Collectors.joining()));
    }
}
