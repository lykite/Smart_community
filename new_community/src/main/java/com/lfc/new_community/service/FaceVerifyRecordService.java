package com.lfc.new_community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lfc.new_community.entity.Face;
import com.lfc.new_community.form.FaceVerifyListForm;
import com.lfc.new_community.entity.FaceVerifyRecord;

public interface FaceVerifyRecordService {
    IPage<FaceVerifyRecord> pageList(FaceVerifyListForm form);

    FaceVerifyRecord createAndSave(
            Long operatorId,
            String operatorName,
            String compareImg,
            String sourceType,
            boolean success,
            Face matchedFace,
            Double similarity,
            String remark
    );
}
