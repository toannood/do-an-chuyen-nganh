package com.quy.toranoshop.kichthuoc.service;

import com.quy.toranoshop.common.exception.AppException;
import com.quy.toranoshop.enums.ErrorCode;
import com.quy.toranoshop.kichthuoc.dto.KichThuocRequest;
import com.quy.toranoshop.kichthuoc.dto.KichThuocResponse;
import com.quy.toranoshop.kichthuoc.entity.KichThuoc;
import com.quy.toranoshop.kichthuoc.repository.KichThuocRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class KichThuocService {

    private final KichThuocRepository kichThuocRepository;

    public List<KichThuocResponse> getAll() {
        return kichThuocRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public KichThuocResponse getById(String maKichThuoc) {
        KichThuoc kichThuoc = kichThuocRepository.findById(maKichThuoc)
                .orElseThrow(() -> new AppException(ErrorCode.KICH_THUOC_NOT_FOUND));
        return toResponse(kichThuoc);
    }

    @Transactional
    public KichThuocResponse create(KichThuocRequest request) {
        if (kichThuocRepository.existsById(request.getMaKichThuoc())) {
            throw new AppException(ErrorCode.KICH_THUOC_EXISTED);
        }
        KichThuoc kichThuoc = KichThuoc.builder()
                .maKichThuoc(request.getMaKichThuoc())
                .tenKichThuoc(request.getTenKichThuoc())
                .build();
        return toResponse(kichThuocRepository.save(kichThuoc));
    }

    @Transactional
    public KichThuocResponse update(String maKichThuoc, KichThuocRequest request) {
        KichThuoc kichThuoc = kichThuocRepository.findById(maKichThuoc)
                .orElseThrow(() -> new AppException(ErrorCode.KICH_THUOC_NOT_FOUND));
        kichThuoc.setTenKichThuoc(request.getTenKichThuoc());
        return toResponse(kichThuocRepository.save(kichThuoc));
    }

    @Transactional
    public void delete(String maKichThuoc) {
        if (!kichThuocRepository.existsById(maKichThuoc)) {
            throw new AppException(ErrorCode.KICH_THUOC_NOT_FOUND);
        }
        kichThuocRepository.deleteById(maKichThuoc);
    }

    private KichThuocResponse toResponse(KichThuoc kichThuoc) {
        return KichThuocResponse.builder()
                .maKichThuoc(kichThuoc.getMaKichThuoc())
                .tenKichThuoc(kichThuoc.getTenKichThuoc())
                .build();
    }
}
