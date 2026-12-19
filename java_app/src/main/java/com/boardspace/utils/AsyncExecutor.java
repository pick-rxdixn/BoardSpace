
package com.boardspace.utils;

import javafx.concurrent.Task;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class AsyncExecutor {

    private AsyncExecutor() {
    }

    public static <T> void execute(
            Callable<T> operation,
            Consumer<T> onSuccess,
            Consumer<Throwable> onError
    ) {

        Task<T> task = new Task<>() {

            @Override
            protected T call() throws Exception {
                return operation.call();
            }
        };

        task.setOnSucceeded(event ->
                onSuccess.accept(task.getValue())
        );

        task.setOnFailed(event ->
                onError.accept(task.getException())
        );

        Thread thread = new Thread(
                task,
                "boardspace-api-worker"
        );

        thread.setDaemon(true);
        thread.start();
    }
}
