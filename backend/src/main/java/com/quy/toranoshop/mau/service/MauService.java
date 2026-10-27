package com.quy.toranoshop.mau.service;

import com.quy.toranoshop.common.exception.AppException;
import com.quy.toranoshop.enums.ErrorCode;
import com.quy.toranoshop.mau.dto.MauRequest;
import com.quy.toranoshop.mau.dto.MauResponse;
import com.quy.toranoshop.mau.entity.Mau;
import com.quy.toranoshop.mau.repository.MauRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MauService {

    private final MauRepository mauRepository;

    public List<MauResponse> getAll() {
        return mauRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public MauResponse getById(String maMau) {
        Mau mau = mauRepository.findById(maMau)
                .orElseThrow(() -> new AppException(ErrorCode.MAU_NOT_FOUND));
        return toResponse(mau);
    }

    @Transactional
    public MauResponse create(MauRequest request) {
        if (mauRepository.existsById(request.getMaMau())) {
            throw new AppException(ErrorCode.MAU_EXISTED);
        }
        Mau mau = Mau.builder()
                .maMau(request.getMaMau())
                .tenMau(request.getTenMau())
                .build();
        return toResponse(mauRepository.save(mau));
    }

    @Transactional
    public MauResponse update(String maMau, MauRequest request) {
        Mau mau = mauRepository.findById(maMau)
                .orElseThrow(() -> new AppException(ErrorCode.MAU_NOT_FOUND));
        mau.setTenMau(request.getTenMau());
        return toResponse(mauRepository.save(mau));
    }

    @Transactional
    public void delete(String maMau) {
        if (!mauRepository.existsById(maMau)) {
            throw new AppException(ErrorCode.MAU_NOT_FOUND);
        }
        mauRepository.deleteById(maMau);
    }

    private MauResponse toResponse(Mau mau) {
        return MauResponse.builder()
                .maMau(mau.getMaMau())
                .tenMau(mau.getTenMau())
                .build();
    }
}
