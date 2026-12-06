package br.unip.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LoggerTerminal {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void log(String level, String message) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String tag = "[" + level + "]";

        // O %-13s garante que a tag ocupe sempre 13 caracteres de largura,
        // preenchendo com espaços à direita se for menor (como o [OK]).
        System.out.printf("%s %-13s %s%n", timestamp, tag, message);
    }
}
