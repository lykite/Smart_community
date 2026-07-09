package com.lfc.new_community.util;

import cn.hutool.core.util.IdUtil;
import org.springframework.stereotype.Component;

@Component
public class FaceApiMock {

    public String registerFace(String personId, String imageBase64) {
        return "FACE" + IdUtil.fastSimpleUUID().substring(0, 24) + RandomUtil.randomNumbers(6);
    }

    public Double verifyFace(String faceId, String imageBase64) {
        return 85.0;
    }

    public Boolean deleteFace(String faceId) {
        return true;
    }
}
