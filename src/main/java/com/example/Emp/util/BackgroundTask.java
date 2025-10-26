package com.example.Emp.util;

import org.springframework.security.concurrent.DelegatingSecurityContextCallable;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.swing.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Utility to run a Callable in a background SwingWorker while propagating the
 * Spring SecurityContext from the current thread to the worker thread.
 *
 * Usage:
 *   BackgroundTask.execute(() -> service.create(e), result -> { /* on success * / }, ex -> { /* on error * / });
 */
public final class BackgroundTask {
    private BackgroundTask() {}

    public static <T> void execute(Callable<T> task,
                                   Consumer<T> onSuccess,
                                   Consumer<Throwable> onError) {
        // capture security context from current (calling) thread
        SecurityContext ctx = SecurityContextHolder.getContext();
        // wrap callable so that it runs with captured security context
        Callable<T> wrapped = new DelegatingSecurityContextCallable<>(task, ctx);

        SwingWorker<T, Void> worker = new SwingWorker<>() {
            @Override
            protected T doInBackground() throws Exception {
                return wrapped.call();
            }

            @Override
            protected void done() {
                try {
                    T result = get();
                    if (onSuccess != null) onSuccess.accept(result);
                } catch (java.util.concurrent.ExecutionException ee) {
                    Throwable cause = ee.getCause() == null ? ee : ee.getCause();
                    if (onError != null) onError.accept(cause);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    if (onError != null) onError.accept(ie);
                }
            }
        };

        worker.execute();
    }
}
