package com.securedevops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

@SpringBootApplication
public class SecureDevOpsApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(SecureDevOpsApplication.class);
    }

    public static void main(String[] args) {
        cleanupStaleH2Lock();
        SpringApplication.run(SecureDevOpsApplication.class, args);
    }

    private static void cleanupStaleH2Lock() {
        Path lockFile = Paths.get("data", "securedevopsdb.lock.db");
        Path dbFile = Paths.get("data", "securedevopsdb.mv.db");
        if (!Files.exists(lockFile)) {
            return;
        }
        if (!Files.exists(dbFile)) {
            try {
                Files.deleteIfExists(lockFile);
            } catch (IOException e) {
                System.err.println("Could not delete orphaned H2 lock file: " + e.getMessage());
            }
            return;
        }
        boolean canUnlock = false;
        try (FileChannel channel = FileChannel.open(dbFile, StandardOpenOption.READ, StandardOpenOption.WRITE);
             FileLock lock = channel.tryLock()) {
            if (lock != null) {
                canUnlock = true;
                lock.release();
            }
        } catch (Exception e) {
            System.err.println("H2 lock probe skipped: " + e.getMessage());
        }
        if (canUnlock) {
            try {
                Files.deleteIfExists(lockFile);
            } catch (IOException ignored) {
            }
        }
    }
}
