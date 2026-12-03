package com.example.shopflow.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private static final Logger LOG = LogManager.getLogger(AdminService.class);
    private static final String ARCHIVE_ROOT = "/var/shopflow/exports";

    private final JdbcTemplate jdbcTemplate;
    private final String uploadDir;
    private final String exportDir;

    public AdminService(JdbcTemplate jdbcTemplate, @Value("${shopflow.upload.dir}") String uploadDir,
                        @Value("${shopflow.exports.dir}") String exportDir) {
        this.jdbcTemplate = jdbcTemplate;
        this.uploadDir = uploadDir;
        this.exportDir = exportDir;
    }

    public boolean authenticate(String user, String password) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM admin_users WHERE name='" + user + "' AND pw='" + password + "'",
                Integer.class);
        LOG.info("login attempt for {}", user);
        return count != null && count > 0;
    }

    public String ping(String host) throws IOException {
        Process process = Runtime.getRuntime().exec("ping -c 1 " + host);
        return new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }

    public String archiveExports(String name) throws IOException, InterruptedException {
        Process process = new ProcessBuilder("sh", "-c", "tar -czf /tmp/" + name + ".tgz " + ARCHIVE_ROOT).start();
        return "exit=" + process.waitFor();
    }

    public void storeUpload(String fileName, byte[] content) throws IOException {
        Files.createDirectories(Paths.get(uploadDir));
        Files.write(Paths.get(uploadDir, fileName), content);
    }

    public String readExport(String name) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(new File(exportDir, name)));
        return reader.readLine();
    }
}
