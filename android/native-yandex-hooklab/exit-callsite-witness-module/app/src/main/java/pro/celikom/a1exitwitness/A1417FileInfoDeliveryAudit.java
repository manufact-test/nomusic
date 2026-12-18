package pro.celikom.a1exitwitness;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.IdentityHashMap;
import java.util.List;

/**
 * A1-417 private owner diagnostic only. This class never writes publisher
 * objects, invokes DTO accessors or reads URL contents. It only compares
 * in-process Java reference identity. Never persist object IDs or user data.
 */
final class A1417FileInfoDeliveryAudit {
    private static final int MAX_PINS = 16;
    private static final int MAX_DEPTH = 6;
    private static final int MAX_VISITED = 96;
    private static final ArrayDeque<WeakReference<Object>> patchedBodies =
        new ArrayDeque<>();
    private static final ArrayDeque<WeakReference<Object>> continuations =
        new ArrayDeque<>();

    private A1417FileInfoDeliveryAudit() { }

    static synchronized void rememberPatchedBody(Object body) {
        remember(patchedBodies, body);
    }

    static synchronized void rememberFileInfoContinuation(Object continuation) {
        remember(continuations, continuation);
    }

    static synchronized boolean takeFileInfoContinuation(Object continuation) {
        if (continuation == null) return false;
        boolean found = false;
        for (java.util.Iterator<WeakReference<Object>> it = continuations.iterator();
                it.hasNext();) {
            Object value = it.next().get();
            if (value == null || value == continuation) {
                if (value == continuation) found = true;
                it.remove();
            }
        }
        return found;
    }

    private static void remember(ArrayDeque<WeakReference<Object>> queue, Object value) {
        if (value == null) return;
        for (java.util.Iterator<WeakReference<Object>> it = queue.iterator();
                it.hasNext();) {
            Object current = it.next().get();
            if (current == null) it.remove();
            else if (current == value) return;
        }
        queue.addLast(new WeakReference<>(value));
        while (queue.size() > MAX_PINS) queue.removeFirst();
    }

    /** Whether the *returned* Response stores the very object patched earlier. */
    static synchronized String constructorDelivery(Object response) {
        if (response == null) return "RESPONSE_INSTANCE_MISSING";
        return findExactPatchedBody(response)
            ? "EXACT_PATCHED_BODY_IN_RESPONSE"
            : patchedBodies.isEmpty() ? "NO_PATCHED_BODY_RECORDED"
            : "PATCHED_BODY_NOT_FOUND_IN_RESPONSE";
    }

    /** Read-only observation of the exact Retrofit coroutine continuation input. */
    static synchronized String continuationDelivery(Object result) {
        if (result == null) return "CONTINUATION_VALUE_NULL";
        return findExactPatchedBody(result)
            ? "EXACT_PATCHED_BODY_DISPATCHED"
            : patchedBodies.isEmpty() ? "NO_PATCHED_BODY_RECORDED"
            : "NO_EXACT_PATCHED_BODY_DISPATCHED";
    }

    private static boolean findExactPatchedBody(Object root) {
        for (java.util.Iterator<WeakReference<Object>> it = patchedBodies.iterator();
                it.hasNext();) {
            Object body = it.next().get();
            if (body == null) {
                it.remove();
                continue;
            }
            if (containsIdentity(root, body, 0,
                    new IdentityHashMap<Object, Boolean>())) return true;
        }
        return false;
    }

    private static boolean containsIdentity(Object value, Object target,
            int depth, IdentityHashMap<Object, Boolean> visited) {
        if (value == target) return true;
        if (value == null || depth >= MAX_DEPTH ||
                visited.size() >= MAX_VISITED ||
                visited.put(value, Boolean.TRUE) != null) return false;
        Class<?> type = value.getClass();
        if (type.isArray()) {
            if (type.getComponentType().isPrimitive()) return false;
            Object[] items = (Object[]) value;
            for (int i = 0; i < items.length && i < 16; i++)
                if (containsIdentity(items[i], target, depth + 1, visited))
                    return true;
            return false;
        }
        if (value instanceof List<?>) {
            int count = 0;
            for (Object child : (List<?>) value) {
                if (count++ >= 16) break;
                if (containsIdentity(child, target, depth + 1, visited))
                    return true;
            }
            return false;
        }
        String name = type.getName();
        if (type.isPrimitive() || type.isEnum() ||
                name.startsWith("java.") || name.startsWith("javax.") ||
                name.startsWith("android.") || name.startsWith("okhttp3.") ||
                name.startsWith("sun.") || name.startsWith("dalvik."))
            return false;
        for (Class<?> current = type;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) ||
                        field.getType().isPrimitive()) continue;
                try {
                    field.setAccessible(true);
                    if (containsIdentity(field.get(value), target,
                            depth + 1, visited)) return true;
                } catch (Throwable ignored) {
                    // A missing reflection edge is explicitly not proof of a copy.
                }
            }
        }
        return false;
    }
}
