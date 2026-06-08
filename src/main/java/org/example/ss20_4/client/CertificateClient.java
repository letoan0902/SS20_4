package org.example.ss20_4.client;

import org.example.ss20_4.dto.CertificateIssueRequest;
import org.example.ss20_4.dto.CertificateIssueResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "certificateClient", url = "${certificate.service.url}")
public interface CertificateClient {
    @PostMapping("${certificate.service.path}")
    CertificateIssueResponse issueCertificate(@RequestBody CertificateIssueRequest request);
}
