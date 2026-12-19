
package com.boardspace.utils;

import com.boardspace.models.reports.ReportPeriod;
import com.boardspace.services.ReportService;

import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import java.time.LocalDate;
import java.time.ZoneId;

import java.util.function.Consumer;

public final class CsvExportUtils {

    private CsvExportUtils() {
    }

    public static void export(
            Window owner,
            ReportService service,
            String reportType,
            ReportPeriod period,
            Consumer<Boolean> onBusyChanged
    ) {

        FileChooser chooser =
                new FileChooser();

        chooser.setTitle(
                "Сохранить отчёт BoardSpace"
        );

        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "CSV-файлы (*.csv)",
                        "*.csv"
                )
        );

        chooser.setInitialFileName(
                buildFileName(
                        reportType,
                        period
                )
        );

        File selected =
                chooser.showSaveDialog(owner);

        if (selected == null) {

            return;
        }

        Path destination =
                selected.toPath();

        if (!selected.getName()
                .toLowerCase(java.util.Locale.ROOT)
                .endsWith(".csv")) {

            destination = Path.of(
                    selected.getAbsolutePath()
                    + ".csv"
            );

            if (Files.exists(destination)
                    && !AlertUtils.confirm(
                            "Замена файла",
                            "Файл уже существует. "
                            + "Заменить его?"
                    )) {

                return;
            }
        }

        final Path outputPath = destination;

        onBusyChanged.accept(true);

        AsyncExecutor.execute(

                () -> {

                    byte[] data =
                            service.exportReport(
                                    reportType,
                                    period
                            );

                    if (data == null
                            || data.length == 0) {

                        throw new IllegalStateException(
                                "Сервер вернул пустой файл."
                        );
                    }

                    Files.write(
                            outputPath,
                            data
                    );

                    return outputPath;
                },

                result -> {

                    onBusyChanged.accept(false);

                    AlertUtils.info(
                            "Экспорт завершён",
                            "Отчёт успешно сохранён:\n"
                            + result.toAbsolutePath()
                    );
                },

                error -> {

                    onBusyChanged.accept(false);

                    AlertUtils.error(error);
                }
        );
    }

    private static String buildFileName(
            String reportType,
            ReportPeriod period
    ) {

        String prefix =
                "boardspace_" + reportType;

        if ("stock".equals(reportType)
                || "stock-summary".equals(reportType)) {

            return prefix
                    + "_"
                    + LocalDate.now(
                            ZoneId.of("Europe/Moscow")
                    )
                    + ".csv";
        }

        if (period.startDate() != null
                && period.endDate() != null) {

            return prefix
                    + "_"
                    + period.startDate()
                    + "_"
                    + period.endDate()
                    + ".csv";
        }

        return prefix
                + "_"
                + LocalDate.now(
                        ZoneId.of("Europe/Moscow")
                )
                + ".csv";
    }
}
