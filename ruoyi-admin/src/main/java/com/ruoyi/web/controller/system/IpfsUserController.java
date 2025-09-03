package com.ruoyi.web.controller.system;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/ipfs")
public class IpfsUserController {

    private static final String IPFS_API_URL = "http://192.168.1.203:5001/api/v0/add";
    private static final String IPFS_DOWNLOAD_URL = "http://192.168.1.203:8080/ipfs/";

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) throws Exception {
        String s = uploadIpfsFile(file);
        log.info("上传成功：{}",s);

        return ResponseEntity.ok("上传成功");
    }


    public String uploadIpfsFile(MultipartFile file) throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost uploadFile = new HttpPost(IPFS_API_URL);

            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.addBinaryBody(
                "file",
                file.getInputStream(),
                ContentType.APPLICATION_OCTET_STREAM,
                file.getOriginalFilename()
            );

            HttpEntity multipart = builder.build();
            uploadFile.setEntity(multipart);

            try (CloseableHttpResponse response = httpClient.execute(uploadFile)) {
                HttpEntity responseEntity = response.getEntity();
                return EntityUtils.toString(responseEntity);
            }
        }
    }


    @GetMapping("/download/{cid}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String cid) throws Exception {
        String ipfsUrl = IPFS_DOWNLOAD_URL +  cid;
        Resource resource = new UrlResource(ipfsUrl);

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("application/octet-stream"))
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + cid + "\"")
            .body(resource);
    }
}
