package com.example.shopflow.api;

import com.example.shopflow.service.AdminService;
import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiConstants.API_PREFIX + "/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/login")
    public Map<String, Boolean> login(@RequestParam String user, @RequestParam String password) {
        return Collections.singletonMap("authenticated", adminService.authenticate(user, password));
    }

    @GetMapping("/ping")
    public String ping(@RequestParam String host) throws IOException {
        return adminService.ping(host);
    }

    @GetMapping("/archive")
    public String archive(@RequestParam String name) throws Exception {
        return adminService.archiveExports(name);
    }

    @GetMapping("/export")
    public String export(@RequestParam String name) throws IOException {
        return adminService.readExport(name);
    }

    @PostMapping("/upload")
    public String upload(HttpServletRequest request) throws Exception {
        ServletFileUpload upload = new ServletFileUpload(new DiskFileItemFactory());
        int stored = 0;
        for (Object entry : upload.parseRequest(request)) {
            FileItem item = (FileItem) entry;
            if (!item.isFormField()) {
                adminService.storeUpload(item.getName(), item.get());
                stored++;
            }
        }
        return "stored " + stored;
    }
}
