package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.Barrelworks;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Denetimlerin sonucu: günlüğe satır satır, sonuc.txt dosyasına özet. */
final class Report {
    private final List<String> failures = new ArrayList<>();
    private int checks;

    void check(String what, boolean ok) {
        checks++;
        if (ok) {
            Barrelworks.LOGGER.info("DENEME geçti: {}", what);
        } else {
            Barrelworks.LOGGER.error("DENEME KALDI: {}", what);
            failures.add(what);
        }
    }

    void broken(Throwable cause) {
        Barrelworks.LOGGER.error("DENEME yarıda kaldı", cause);
        failures.add("yarıda kaldı: " + cause);
    }

    void note(String text) {
        Barrelworks.LOGGER.info("DENEME ölçüm: {}", text);
    }

    void write() {
        String result = (failures.isEmpty() ? "TAMAM " : "HATA ") + checks + " denetim, " + failures.size() + " sorun\n" + String.join("\n", failures);
        Barrelworks.LOGGER.info("DENEME sonucu: {}", result);
        try {
            Files.writeString(Path.of("sonuc.txt"), result);
        } catch (IOException e) {
            Barrelworks.LOGGER.error("DENEME sonucu yazılamadı", e);
        }
    }
}
