package com.example.shopflow.service;

import static com.example.shopflow.TestSupport.commandAvailable;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AdminServiceTest {

    @Autowired
    private AdminService adminService;

    @Test
    void authenticateAcceptsSeededAdmin() {
        assertThat(adminService.authenticate("admin", "admin123")).isTrue();
    }

    @Test
    void pingReturnsOutputForLoopbackHost() throws Exception {
        assumeTrue(commandAvailable("ping"), "ping is not installed");
        assertThat(adminService.ping("127.0.0.1")).isNotNull();
    }

    @Test
    void archiveExportsReturnsExitStatus() throws Exception {
        assertThat(adminService.archiveExports("daily")).startsWith("exit=");
    }
}
