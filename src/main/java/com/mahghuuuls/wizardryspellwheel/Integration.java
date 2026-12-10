package com.mahghuuuls.wizardryspellwheel;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.BooleanSupplier;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.fml.common.Loader;
import org.apache.logging.log4j.LogManager;

/** Describe the installed integration and the specific features available in this process. */
public final class Integration {
    private final String id;
    private final String tested;
    private final List<String> unavailable = new ArrayList<>();

    public Integration(String id, String tested) {
        this.id = id;
        this.tested = tested;
    }

    public boolean feature(String name, BooleanSupplier probe) {
        try {
            if (probe.getAsBoolean()) return true;
        } catch (LinkageError missingType) {
            // An installed dependency can move a type as well as a method.
        }
        unavailable.add(name);
        return false;
    }

    public void report() {
        String installed = Loader.instance().getIndexedModList().get(id).getVersion();
        if (!tested.equals(installed) || !unavailable.isEmpty()) {
            LogManager.getLogger(Tags.MOD_ID).warn("{} {} integration (tested {}). Unavailable features: {}.",
                    id, installed, tested, unavailable.isEmpty() ? "none" : String.join(", ", unavailable));
        }
    }

    public static boolean method(Class<?> owner, String name, boolean isStatic, Class<?> result, Class<?>... args) {
        try {
            MethodType signature = MethodType.methodType(result, args);
            if (isStatic) MethodHandles.publicLookup().findStatic(owner, name, signature);
            else MethodHandles.publicLookup().findVirtual(owner, name, signature);
            return true;
        } catch (ReflectiveOperationException missing) {
            return false;
        }
    }
}
