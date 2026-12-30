package com.redlimerl.detailab.compat;

import com.redlimerl.detailab.DetailArmorBar;
import net.neoforged.fml.ModList;

import java.nio.file.Files;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Logs which mods still use the deprecated v1 API, once per mod.
 */
public final class DeprecatedApiUsage {

    private static final String MOD_PACKAGE = "com.redlimerl.detailab";
    private static final String API_PACKAGE = MOD_PACKAGE + ".api";
    private static final StackWalker STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    private static final Set<Class<?>> CHECKED_CLASSES = ConcurrentHashMap.newKeySet();
    private static final Set<String> REPORTED_MODS = ConcurrentHashMap.newKeySet();

    private DeprecatedApiUsage() {
    }

    public static void report() {
        Class<?> caller = STACK_WALKER.walk(frames -> frames
                .<Class<?>>map(StackWalker.StackFrame::getDeclaringClass)
                .filter(type -> type != DeprecatedApiUsage.class && !isInPackage(type, API_PACKAGE))
                .findFirst()
                .orElse(null));
        if (caller == null || isInPackage(caller, MOD_PACKAGE) || !CHECKED_CLASSES.add(caller)) return;

        String mod = getModOf(caller).orElse("An unknown mod with the package " + caller.getPackageName());
        if (REPORTED_MODS.add(mod)) {
            DetailArmorBar.LOGGER.warn("{} uses the v1 API of Detail Armor Bar Reconstructed, which is deprecated. "
                    + "It still works, but it will be removed in version 6.0.0. (Used in {})", mod, caller.getName());
        }
    }

    private static Optional<String> getModOf(Class<?> type) {
        String path = type.getName().replace('.', '/') + ".class";
        for (var file : ModList.get().getModFiles()) {
            if (!file.getMods().isEmpty() && Files.exists(file.getFile().findResource(path))) {
                var mod = file.getMods().getFirst();
                return Optional.of(mod.getDisplayName() + " (" + mod.getModId() + " " + mod.getVersion() + ")");
            }
        }
        return Optional.empty();
    }

    private static boolean isInPackage(Class<?> type, String packageName) {
        return type.getPackageName().equals(packageName) || type.getPackageName().startsWith(packageName + ".");
    }
}
