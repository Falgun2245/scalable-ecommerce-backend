package com.ecommerce.project.service.Imp;

import com.ecommerce.project.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServiceImp implements FileService {

    @Override
    public String uploadImage(String path, MultipartFile file) throws IOException {

        String fileName = file.getOriginalFilename();
        String randomId = UUID.randomUUID().toString();
        String OriginalFileName = randomId.concat(fileName.substring(fileName.lastIndexOf(".")));
        String fileFullPath = OriginalFileName + File.pathSeparator + path;

        File directory = new File(path);

        if(!(directory.exists())){

            boolean cratedDirectory = directory.mkdirs();
        }
        Files.copy(file.getInputStream(), Paths.get(fileFullPath));
        return String.join(".",OriginalFileName);
    }
}