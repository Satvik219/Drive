package org.satvik.drive.controller;


import org.satvik.drive.entity.FileEntity;
import org.satvik.drive.services.FileServiceStorage;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "http://localhost:3000")
public class FileController {
    private final FileServiceStorage fileServiceStorage;
    public FileController(FileServiceStorage fileServiceStorage) {
        this.fileServiceStorage = fileServiceStorage;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file")MultipartFile file,@RequestParam(value="parentId", required = false) Long parentId){
        try{
            String response = fileServiceStorage.saveFile(file,parentId);
            //parentId null he means param me wo nahi diya gaya hume
            return ResponseEntity.ok(response);
        }
        catch (Exception e){
            return ResponseEntity.status(500).body("File upload failed!");
        }
    }
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id){
       try{
           FileEntity fileEntity = fileServiceStorage.getFileById(id);
           Path path = Paths.get(fileEntity.getPath());
           Resource resource = new UrlResource(path.toUri());
           return ResponseEntity.ok()
                   .header("content-Disposition","attachment; filename=\""+ fileEntity.getName()+"\"")
                   .body(resource);
       }
       catch(Exception e){
           return ResponseEntity.status(404).build();
       }
    }

    @GetMapping("/list")
    public ResponseEntity<List<FileEntity>> listfiles(@RequestParam(value="parentId", required = false) Long parentId){
        List<FileEntity> files;
        if(parentId==null){
            files=fileServiceStorage.getFilesInFolder(null);
        }
        else{
            files=fileServiceStorage.getFilesInFolder(parentId);
        }
        return ResponseEntity.ok(files);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteFile(@PathVariable Long id){
        try{
            //take path from mysql
            FileEntity fileEntity = fileServiceStorage.getFileById(id);
            //go to that path and take the file and delete from disc
            Path path=Paths.get(fileEntity.getPath());
            Files.deleteIfExists(path);//from disc
            fileServiceStorage.deleteFile(id);//from mysql
            return ResponseEntity.ok("File deleted successfully!");
        } catch (IOException e) {
            return ResponseEntity.status(500).body("File deletion failed!");
        }
    }
}
