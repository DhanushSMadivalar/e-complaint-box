package com.ecomplaint.service;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mongodb.client.gridfs.model.GridFSFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class FileStorageService {
    
    private final GridFsTemplate gridFsTemplate;
    public FileStorageService(GridFsTemplate gridFsTemplate) {
        this.gridFsTemplate = gridFsTemplate;
    }
    
    public List<String> storeFiles(MultipartFile[] files) throws IOException {
        List<String> fileUrls = new ArrayList<>();
        
        if (files == null || files.length == 0) {
            return fileUrls;
        }
        
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new IllegalArgumentException("Only image files are allowed");
            }
            
            String originalFilename = Optional.ofNullable(file.getOriginalFilename())
                    .filter(name -> !name.isBlank())
                    .orElse("image");
            
            Document metadata = new Document("originalFilename", originalFilename)
                    .append("contentType", contentType)
                    .append("size", file.getSize());
            
            ObjectId fileId = gridFsTemplate.store(file.getInputStream(), originalFilename, contentType, metadata);
            fileUrls.add("/api/files/" + fileId.toHexString());
        }
        
        return fileUrls;
    }
    
    public GridFsResource loadFile(String fileId) {
        ObjectId objectId;
        try {
            objectId = new ObjectId(fileId);
        } catch (IllegalArgumentException ex) {
            throw new InvalidDataAccessApiUsageException("Invalid file identifier", ex);
        }
        
        GridFSFile gridFsFile = gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(objectId)));
        if (gridFsFile == null) {
            return null;
        }
        return gridFsTemplate.getResource(gridFsFile);
    }
    
    public void deleteFile(String fileId) {
        try {
            ObjectId objectId = new ObjectId(fileId);
            gridFsTemplate.delete(Query.query(Criteria.where("_id").is(objectId)));
        } catch (IllegalArgumentException ex) {
            throw new InvalidDataAccessApiUsageException("Invalid file identifier", ex);
        }
    }
}


