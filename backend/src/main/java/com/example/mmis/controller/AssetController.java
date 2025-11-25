package com.example.mmis.controller;

import com.example.mmis.dto.AssetRequestDto;
import com.example.mmis.dto.CsvUploadResponseDto;
import com.example.mmis.entity.Asset;
import com.example.mmis.service.AssetService;
import com.example.mmis.service.CsvService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {
    private final AssetService assetService;
    private final CsvService csvService;
    
    public AssetController(AssetService assetService, CsvService csvService) {
        this.assetService = assetService;
        this.csvService = csvService;
    }
    
    @GetMapping
    public ResponseEntity<List<Asset>> getAllAssets() {
        return ResponseEntity.ok(assetService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Asset> getAssetById(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.findById(id));
    }
    
    @PostMapping
    public ResponseEntity<Asset> createAsset(@Valid @RequestBody AssetRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assetService.create(dto));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Asset> updateAsset(@PathVariable Long id, @Valid @RequestBody AssetRequestDto dto) {
        return ResponseEntity.ok(assetService.update(id, dto));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {
        assetService.delete(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/upload-csv")
    public ResponseEntity<CsvUploadResponseDto> uploadCsv(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        CsvUploadResponseDto response = csvService.processCsv(file);
        return ResponseEntity.ok(response);
    }
}
