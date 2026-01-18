package org.satvik.drive.services;

import org.satvik.drive.entity.FileEntity;
import org.satvik.drive.repo.FileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
public class FileServiceStorage {
    @Value("${file.upload-dir}")
    private String uploadDir;

    private final FileRepository fileRepository;

    public FileServiceStorage(FileRepository fileRepository) {
        this.fileRepository = fileRepository;
    }

    public String saveFile(MultipartFile file,Long parentId) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        //agar path exist nahi karta he to create the path
        if(!Files.exists(uploadPath)){
            Files.createDirectories(uploadPath);
        }
        //get filename
        String fileName = file.getOriginalFilename();
        //ussi file ke naam se ek folder path ke end me resolve/create kardiye
        Path filePath = uploadPath.resolve(fileName);
        //fir jo bhi file aayi thi usko copy kardiye uss file ke path me aur replace krdiye if
        //exist karta hai
        Files.copy(file.getInputStream(),filePath, StandardCopyOption.REPLACE_EXISTING);

        //meta data for db
        FileEntity fileEntity= new FileEntity();
        fileEntity.setName(fileName);
        fileEntity.setPath(filePath.toString());
        fileEntity.setType("file");
        fileEntity.setSize(file.getSize());
        fileEntity.setParentId(parentId);
        fileEntity.setCreatedAt(java.time.LocalDateTime.now());
        fileRepository.save(fileEntity);
        return "File uploaded successfully!!";
    }

    public List<FileEntity> getFilesInFolder(Long parentId){
        if(parentId==null){
            return fileRepository.findAll()
                    .stream()
                    .filter(fileEntity -> fileEntity.getParentId()==null)
                    .toList();
        }
        else{
            return fileRepository.findAll()
                    .stream()
                    .filter(fileEntity -> parentId.equals(fileEntity.getParentId()))
                    .toList();
        }
    }

    public FileEntity getFileById(Long id){
        return fileRepository.findById(id).orElseThrow(()->new RuntimeException("File not found"));
    }

    public void deleteFile(Long id){
        fileRepository.deleteById(id);
    }
}
