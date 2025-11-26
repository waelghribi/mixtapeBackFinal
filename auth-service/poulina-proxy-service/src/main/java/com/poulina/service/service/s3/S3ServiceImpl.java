package com.poulina.service.service.s3;

import com.poulina.dto.FileObject;
import com.poulina.exception.FailedUploadFileException;
import com.poulina.service.service.S3Service;
import com.poulina.service.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class S3ServiceImpl implements S3Service {

	private final RestTemplate restTemplate;

	@Value("${rest-api.services.s3-service}")
	private String s3ServiceUrl;

	@Override
	public FileObject uploadFile(MultipartFile file) {
		try {

			byte[] bytes = file.getBytes();
			ByteArrayResource resource = new ByteArrayResource(bytes) {
				@Override
				public String getFilename() {
					return file.getOriginalFilename();
				}
			};
			MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
			body.add("file", resource);
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.MULTIPART_FORM_DATA);
			headers.set("Authorization", "Bearer " + JwtUtil.getToken().getToken());
			HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
			String uploadUrl = s3ServiceUrl + "/aws/s3/upload/file";
			ResponseEntity<FileObject> response = restTemplate.postForEntity(uploadUrl, requestEntity,
					FileObject.class);
			return response.getBody();
		}
		catch (IOException e) {
			throw new FailedUploadFileException("Failed to upload file");
		}
	}

}
