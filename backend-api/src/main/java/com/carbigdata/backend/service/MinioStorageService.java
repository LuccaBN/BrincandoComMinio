package com.carbigdata.backend.service;

import com.carbigdata.backend.config.MinioProperties;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MinioStorageService {

    private final MinioClient minioClient;
    private final MinioProperties minioProperties;

    public String upload(MultipartFile arquivo) {
        try {
            garantirBucket();

            String objectName = UUID.randomUUID() + "-" + arquivo.getOriginalFilename();

            try (InputStream inputStream = arquivo.getInputStream()) {
                minioClient.putObject(
                        PutObjectArgs.builder()
                                .bucket(minioProperties.getBucket())
                                .object(objectName)
                                .stream(inputStream, arquivo.getSize(), -1)
                                .contentType(arquivo.getContentType())
                                .build()
                );
            }

            return objectName;
        } catch (Exception ex) {
            throw new RuntimeException("Erro ao enviar arquivo para o MinIO.", ex);
        }
    }

    private void garantirBucket() throws Exception {
        boolean existe = minioClient.bucketExists(
                BucketExistsArgs.builder()
                        .bucket(minioProperties.getBucket())
                        .build()
        );

        if (!existe) {
            minioClient.makeBucket(
                    MakeBucketArgs.builder()
                            .bucket(minioProperties.getBucket())
                            .build()
            );
        }
    }
}