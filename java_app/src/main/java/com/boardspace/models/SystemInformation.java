
package com.boardspace.models;

import java.nio.charset.Charset;
import java.util.Locale;

public record SystemInformation(

        String operatingSystem,

        String operatingSystemVersion,

        String architecture,

        String javaVersion,

        String javaVendor,

        String encoding,

        int availableProcessors,

        long maximumMemoryMb

) {

    public static SystemInformation current() {

        Runtime runtime =
                Runtime.getRuntime();

        return new SystemInformation(

                System.getProperty(
                        "os.name",
                        "Неизвестно"
                ),

                System.getProperty(
                        "os.version",
                        "Неизвестно"
                ),

                System.getProperty(
                        "os.arch",
                        "Неизвестно"
                ),

                System.getProperty(
                        "java.version",
                        "Неизвестно"
                ),

                System.getProperty(
                        "java.vendor",
                        "Неизвестно"
                ),

                Charset.defaultCharset().name(),

                runtime.availableProcessors(),

                runtime.maxMemory()
                        / (1024L * 1024L)
        );
    }

    public String getOperatingSystemLabel() {

        return operatingSystem
                + " ("
                + operatingSystemVersion
                + ")";
    }

    public String getProcessorsLabel() {

        return String.valueOf(
                availableProcessors
        );
    }

    public String getMaximumMemoryLabel() {

        return String.format(
                Locale.forLanguageTag("ru-RU"),
                "%,d МБ",
                maximumMemoryMb
        );
    }
}
