package com.xm1006.idleguard;

import android.os.Binder;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.List;

import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface.SystemServerStartingParam;

public final class WhitelistGuardModule extends XposedModule {
    private static final String TAG = "IdleGuard";

    @Override
    public void onModuleLoaded(ModuleLoadedParam param) {
        log(Log.INFO, TAG, "Loaded Modern Xposed API " + getApiVersion()
                + " process=" + param.getProcessName());
    }

    @Override
    public void onSystemServerStarting(SystemServerStartingParam param) {
        try {
            Class<?> controller = Class.forName(
                    "com.android.server.DeviceIdleController", false, param.getClassLoader());
            Class<?> binderService = null;
            for (Class<?> nested : controller.getDeclaredClasses()) {
                if ("BinderService".equals(nested.getSimpleName())) {
                    binderService = nested;
                    break;
                }
            }

            if (binderService == null) {
                log(Log.ERROR, TAG, "DeviceIdleController.BinderService not found");
                return;
            }

            int hooked = 0;
            for (Method method : binderService.getDeclaredMethods()) {
                if (!isTarget(method)) continue;
                try {
                    final Method target = method;
                    hook(target).intercept(chain -> {
                        int uid = Binder.getCallingUid();
                        if (uid >= 10000) {
                            log(Log.WARN, TAG, "BLOCK uid=" + uid + " "
                                    + target.getName());
                            return defaultValue(target.getReturnType());
                        }
                        return chain.proceed();
                    });
                    hooked++;
                    log(Log.INFO, TAG, "Hooked " + method.toGenericString());
                } catch (Throwable t) {
                    log(Log.ERROR, TAG, "Hook failed " + method.toGenericString(), t);
                }
            }

            log(hooked > 0 ? Log.INFO : Log.ERROR, TAG,
                    "BinderService hooks installed=" + hooked);
            if (hooked == 0) {
                for (Method method : binderService.getDeclaredMethods()) {
                    if (method.getName().toLowerCase().contains("whitelist")) {
                        log(Log.INFO, TAG, "Available: " + method.toGenericString());
                    }
                }
            }
        } catch (Throwable t) {
            log(Log.ERROR, TAG, "System server hook initialization failed", t);
        }
    }

    private boolean isTarget(Method method) {
        String name = method.getName();
        Class<?>[] params = method.getParameterTypes();

        if ("addPowerSaveWhitelistApp".equals(name)
                || "removePowerSaveWhitelistApp".equals(name)) {
            return params.length == 1 && params[0] == String.class;
        }

        if ("addPowerSaveWhitelistApps".equals(name)) {
            return params.length == 1 && List.class.isAssignableFrom(params[0]);
        }

        return false;
    }

    private Object defaultValue(Class<?> type) {
        if (type == void.class) return null;
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0f;
        if (type == double.class) return 0d;
        if (type == short.class) return (short) 0;
        if (type == byte.class) return (byte) 0;
        if (type == char.class) return (char) 0;
        return null;
    }
}
