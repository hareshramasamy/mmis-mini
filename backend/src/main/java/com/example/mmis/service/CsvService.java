package com.example.mmis.service;

import com.example.mmis.dto.AssetRequestDto;
import com.example.mmis.dto.CsvUploadResponseDto;
import com.example.mmis.entity.Asset;
import com.example.mmis.repository.AssetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class CsvService {
    private final AssetRepository assetRepository;
    
    public CsvService(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }
    
    @Transactional
    public CsvUploadResponseDto processCsv(MultipartFile file) {
        List<String> errors = new ArrayList<>();
        int recordsCreated = 0;
        int recordsSkipped = 0;
        int lineNumber = 0;
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            
            String line;
            boolean isFirstLine = true;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                
                // Skip header row
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                String[] columns = parseCsvLine(line);
                
                if (columns.length < 2) {
                    errors.add("Line " + lineNumber + ": Invalid format - missing required columns");
                    recordsSkipped++;
                    continue;
                }
                
                String assetCode = columns[0].trim();
                String name = columns[1].trim();
                String location = columns.length > 2 ? columns[2].trim() : "";
                String status = columns.length > 3 ? columns[3].trim() : "ACTIVE";
                
                // Validate required fields
                if (assetCode.isEmpty() || name.isEmpty()) {
                    errors.add("Line " + lineNumber + ": Missing required fields (assetCode or name)");
                    recordsSkipped++;
                    continue;
                }
                
                // Check if asset code already exists
                if (assetRepository.existsByAssetCode(assetCode)) {
                    errors.add("Line " + lineNumber + ": Asset code " + assetCode + " already exists");
                    recordsSkipped++;
                    continue;
                }
                
                // Create asset
                try {
                    Asset asset = new Asset();
                    asset.setAssetCode(assetCode);
                    asset.setName(name);
                    asset.setLocation(location);
                    asset.setStatus(status.isEmpty() ? "ACTIVE" : status.toUpperCase());
                    assetRepository.save(asset);
                    recordsCreated++;
                } catch (Exception e) {
                    errors.add("Line " + lineNumber + ": Error creating asset - " + e.getMessage());
                    recordsSkipped++;
                }
            }
        } catch (Exception e) {
            errors.add("Error reading file: " + e.getMessage());
        }
        
        return new CsvUploadResponseDto(recordsCreated, recordsSkipped, errors);
    }
    
    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;
        
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(currentField.toString());
                currentField = new StringBuilder();
            } else {
                currentField.append(c);
            }
        }
        fields.add(currentField.toString());
        
        return fields.toArray(new String[0]);
    }
}
