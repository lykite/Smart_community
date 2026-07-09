package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.entity.Face;
import com.lfc.new_community.entity.FaceVerifyRecord;
import com.lfc.new_community.form.FaceVerifyListForm;
import com.lfc.new_community.mapper.FaceVerifyRecordMapper;
import com.lfc.new_community.service.FaceVerifyRecordService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class FaceVerifyRecordServiceImpl extends ServiceImpl<FaceVerifyRecordMapper, FaceVerifyRecord> implements FaceVerifyRecordService {

    @Override
    public IPage<FaceVerifyRecord> pageList(FaceVerifyListForm form) {
        LambdaQueryWrapper<FaceVerifyRecord> qw = new LambdaQueryWrapper<>();
        if (form.getResult() != null) qw.eq(FaceVerifyRecord::getResult, form.getResult());
        if (StringUtils.hasText(form.getMatchedPersonName())) {
            qw.like(FaceVerifyRecord::getMatchedPersonName, form.getMatchedPersonName());
        }
        qw.eq(FaceVerifyRecord::getDeleted, 0);
        qw.orderByDesc(FaceVerifyRecord::getCreateTime);
        Page<FaceVerifyRecord> page = new Page<>(
                form.getPageNo() == null ? 1 : form.getPageNo(),
                form.getPageSize() == null ? 10 : form.getPageSize()
        );
        return this.page(page, qw);
    }

    @Override
    public FaceVerifyRecord createAndSave(Long operatorId, String operatorName, String compareImg, String sourceType,
                                         boolean success, Face matchedFace, Double similarity, String remark) {
        FaceVerifyRecord r = new FaceVerifyRecord();
        r.setOperatorId(operatorId);
        r.setOperatorName(operatorName);
        r.setCompareImg(compareImg);
        r.setSourceType(sourceType);
        r.setResult(success ? 1 : 0);
        if (matchedFace != null) {
            r.setMatchedFaceId(matchedFace.getId());
            r.setMatchedPersonName(matchedFace.getName());
            r.setMatchedUserType(matchedFace.getUserType());
            r.setMatchedBuilding(matchedFace.getBuilding());
        }
        r.setSimilarity(similarity);
        r.setRemark(remark);
        r.setCreateTime(LocalDateTime.now());
        r.setDeleted(0);
        this.save(r);
        return r;
    }
}
