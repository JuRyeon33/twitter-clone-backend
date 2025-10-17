package com.julyun.TwitterClone.service;

import com.julyun.TwitterClone.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileUploadService {

    @Value("${file.upload-dir}")
    private String uploadDir;  // application.yml에 정의된 파일 저장 경로

    /**
     * 프로필 이미지를 서버에 업로드하고 접근 URL을 반환합니다.
     * @param file 업로드할 이미지 파일
     * @return 서버에서 접근 가능한 파일 URL
     * @throws IOException 파일 저장 중 오류 발생 시
     */
    public String uploadProfileImage(MultipartFile file) throws IOException {
        // 1. 파일 타입 검증 (이미지 파일인지 확인)
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BadRequestException("이미지 파일만 업로드할 수 있습니다.");
        }

        // 2. 고유한 파일명 생성 (파일명 충돌 방지)
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null) {
            int lastDotIndex = originalFilename.lastIndexOf(".");
            if (lastDotIndex >= 0) {
                extension = originalFilename.substring(lastDotIndex);
            }
        }
        String storedFilename = UUID.randomUUID().toString() + extension;

        // 3. 파일 저장 경로 설정 및 디렉토리 생성
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath); // 디렉토리가 없으면 생성
        }

        // 4. 파일을 실제 경로에 저장
        Path filePath = uploadPath.resolve(storedFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // 5. 클라이언트가 접근할 수 있는 URL 경로를 반환
        return "/api/upload/profiles/" + storedFilename;
    }
}

