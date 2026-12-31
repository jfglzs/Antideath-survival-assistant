package io.github.jfglzs.asa.utils;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.io.InputStream;

public final class LitematicaLoadCompat {
    private static final String BUTTON_LISTENER_RESOURCE = "fi/dy/masa/litematica/gui/GuiSchematicLoad$ButtonListener.class";
    private static volatile Architecture cachedArchitecture;

    private LitematicaLoadCompat() {
    }

    public static Architecture getArchitecture() {
        Architecture result = cachedArchitecture;
        if (result == null) {
            synchronized (LitematicaLoadCompat.class) {
                result = cachedArchitecture;
                if (result == null) {
                    result = detectArchitecture();
                    cachedArchitecture = result;
                }
            }
        }
        return result;
    }

    public static boolean isNativeAsyncLoad() {
        return getArchitecture() == Architecture.NATIVE;
    }

    public static boolean isLegacyLoad() {
        return getArchitecture() == Architecture.LEGACY;
    }

    private static Architecture detectArchitecture() {
        ClassLoader loader = LitematicaLoadCompat.class.getClassLoader();
        boolean preAction = false;
        boolean postAction = false;
        boolean legacyAction = false;

        try (InputStream stream = loader.getResourceAsStream(BUTTON_LISTENER_RESOURCE)) {
            if (stream == null) {
                return Architecture.UNKNOWN;
            }

            ClassReader reader = new ClassReader(stream);
            final boolean[] methods = new boolean[3];
            reader.accept(new ClassVisitor(Opcodes.ASM9) {
                @Override
                public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                    if ("schematicLoadPreAction".equals(name) && descriptor.endsWith(")Z")) {
                        methods[0] = true;
                    }
                    else if ("schematicLoadPostAction".equals(name) && descriptor.endsWith(")Z")) {
                        methods[1] = true;
                    }
                    else if (("actionPerformedWithButton".equals(name) || "handleAction".equals(name))) {
                        methods[2] = true;
                    }
                    return null;
                }
            }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);

            preAction = methods[0];
            postAction = methods[1];
            legacyAction = methods[2];
        }
        catch (IOException e) {
            return Architecture.UNKNOWN;
        }

        if (preAction && postAction) {
            return Architecture.NATIVE;
        }
        if (!preAction && !postAction && legacyAction) {
            return Architecture.LEGACY;
        }
        return Architecture.UNKNOWN;
    }

    public enum Architecture {
        LEGACY,
        NATIVE,
        UNKNOWN
    }
}
