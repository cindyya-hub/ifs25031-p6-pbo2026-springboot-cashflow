package org.delcom.usernamespringbootcashflow;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.autoconfigure.SpringBootApplication;

class AppTest {

    @Test
    void appIsSpringBootApplication() {
        assertNotNull(App.class.getAnnotation(SpringBootApplication.class));
    }

    @Test
    void dotEnvLoadsKeysAndSkipsInvalidLines(@TempDir Path dir) throws Exception {
        Path env = dir.resolve(".env");
        Files.writeString(env, "# komentar\n\nbukan-pasangan\n=kosong\nCASHFLOW_TEST_KEY = nilai\nPATH=ignored\n");
        DotEnv.load(env);
        DotEnv.load(env); // kedua kali: properti sudah ada, tidak ditimpa
        assertEquals("nilai", System.getProperty("CASHFLOW_TEST_KEY"));
        assertNull(System.getProperty("PATH"));
        System.clearProperty("CASHFLOW_TEST_KEY");
    }

    @Test
    void dotEnvIgnoresMissingFileAndWrapsIoErrors(@TempDir Path dir) {
        DotEnv.load(dir.resolve("tidak-ada.env"));
        // direktori dianggap bukan file reguler -> dilewati; file tak terbaca -> IllegalStateException
        assertDoesNotThrow(() -> DotEnv.load(dir));
        DotEnv.load(); // .env proyek (boleh ada / tidak)
    }

    @Test
    void dotEnvThrowsWhenFileUnreadable(@TempDir Path dir) throws Exception {
        Path env = dir.resolve("bad.env");
        Files.write(env, new byte[] {(byte) 0xC3, (byte) 0x28, '=', 'x'}); // UTF-8 tidak valid
        assertThrows(IllegalStateException.class, () -> DotEnv.load(env));
    }
}
