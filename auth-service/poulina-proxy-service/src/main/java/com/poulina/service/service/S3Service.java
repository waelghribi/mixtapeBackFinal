package com.poulina.service.service;

import com.poulina.dto.FileObject;
import org.springframework.web.multipart.MultipartFile;

public interface S3Service {

	FileObject uploadFile(MultipartFile file);

}
