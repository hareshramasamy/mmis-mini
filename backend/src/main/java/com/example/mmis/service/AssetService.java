package com.example.mmis.service;

import com.example.mmis.dto.AssetRequestDto;
import com.example.mmis.entity.Asset;
import com.example.mmis.repository.AssetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssetService {
    private final AssetRepository assetRepository;
    
    public AssetService(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }
    
    public List<Asset> findAll() {
        return assetRepository.findAll();
    }
    
    public Asset findById(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asset not found with id: " + id));
    }
    
    @Transactional
    public Asset create(AssetRequestDto dto) {
        if (assetRepository.existsByAssetCode(dto.getAssetCode())) {
            throw new RuntimeException("Asset with code " + dto.getAssetCode() + " already exists");
        }
        
        Asset asset = new Asset();
        asset.setAssetCode(dto.getAssetCode());
        asset.setName(dto.getName());
        asset.setLocation(dto.getLocation());
        asset.setStatus(dto.getStatus() != null ? dto.getStatus() : "ACTIVE");
        
        return assetRepository.save(asset);
    }
    
    @Transactional
    public Asset update(Long id, AssetRequestDto dto) {
        Asset asset = findById(id);
        
        // Check if asset code is being changed and if new code already exists
        if (!asset.getAssetCode().equals(dto.getAssetCode()) && 
            assetRepository.existsByAssetCode(dto.getAssetCode())) {
            throw new RuntimeException("Asset with code " + dto.getAssetCode() + " already exists");
        }
        
        asset.setAssetCode(dto.getAssetCode());
        asset.setName(dto.getName());
        asset.setLocation(dto.getLocation());
        if (dto.getStatus() != null) {
            asset.setStatus(dto.getStatus());
        }
        
        return assetRepository.save(asset);
    }
    
    @Transactional
    public void delete(Long id) {
        Asset asset = findById(id);
        assetRepository.delete(asset);
    }
}
