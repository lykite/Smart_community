package com.lfc.new_community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.entity.FaceVerifyRecord;
import com.lfc.new_community.entity.User;
import com.lfc.new_community.form.FaceVerifyListForm;
import com.lfc.new_community.service.FaceVerifyRecordService;
import com.lfc.new_community.service.UserService;
import com.lfc.new_community.util.HttpContextUtil;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.Face;
import com.lfc.new_community.form.FaceListForm;
import com.lfc.new_community.form.FaceRegisterForm;
import com.lfc.new_community.service.FaceService;
import com.lfc.new_community.service.TencentFaceService;
import com.lfc.new_community.vo.PageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Tag(name = "门禁-人脸管理")
@RestController
@RequestMapping
public class FaceController {

    @Autowired
    private FaceService faceService;

    @Autowired
    private TencentFaceService tencentFaceService;

    @Autowired(required = false)
    private FaceVerifyRecordService faceVerifyRecordService;

    @Autowired
    private UserService userService;

    @Operation(summary = "人脸列表查询")
    @GetMapping("/face/list")
    public Result<PageVO<Face>> list(@ModelAttribute FaceListForm form) {
        IPage<Face> page = faceService.pageList(form);
        PageVO<Face> pageVO = new PageVO<>();
        pageVO.setList(page.getRecords());
        pageVO.setTotal(page.getTotal());
        return Result.success(pageVO);
    }

    @Operation(summary = "人脸详情")
    @GetMapping("/face/{id}")
    public Result<Face> detail(@PathVariable Long id) {
        return Result.success(faceService.getById(id));
    }

    @Operation(summary = "上传人脸图片")
    @PostMapping(value = "/face/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        String url = faceService.uploadFaceImg(file);
        Map<String, Object> map = new HashMap<>();
        map.put("url", url);
        map.put("name", file.getOriginalFilename());
        return Result.success(map);
    }

    @Operation(summary = "人脸注册")
    @LogAnnotation(value = "人脸注册", type = 2)
    @PostMapping(value = "/face/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Result<Map<String, Object>> register(@RequestBody @Valid FaceRegisterForm form) {
        Long id = faceService.register(form);
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("faceId", form.getFaceId());
        return Result.success(map);
    }

    @Operation(summary = "人脸注册(表单方式-带文件)")
    @LogAnnotation(value = "人脸注册", type = 2)
    @PostMapping(value = "/face/register-form", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, Object>> registerForm(@ModelAttribute @Valid FaceRegisterForm form) {
        Long id = faceService.register(form);
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("faceId", form.getFaceId());
        return Result.success(map);
    }

    @Operation(summary = "删除人脸")
    @LogAnnotation(value = "删除人脸", type = 4)
    @DeleteMapping("/face/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        faceService.removeFace(id);
        return Result.success();
    }

    @Operation(summary = "人脸状态切换")
    @LogAnnotation(value = "人脸状态切换", type = 3)
    @PutMapping("/face/switch-status")
    public Result<Void> switchStatus(@RequestParam Integer status, @RequestParam Long id) {
        Face face = new Face();
        face.setId(id);
        face.setStatus(status);
        faceService.updateById(face);
        return Result.success();
    }

    @Operation(summary = "检测图片是否有人脸（腾讯云）")
    @PostMapping(value = "/face/detect", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Result<TencentFaceService.FaceDetectResult> detect(@RequestBody FaceRegisterForm form) {
        TencentFaceService.FaceDetectResult r = tencentFaceService.detect(form.getFaceImgBase64(), null);
        return Result.success(r);
    }

    @Operation(summary = "检测上传文件是否有人脸（腾讯云）")
    @PostMapping(value = "/face/detect-form", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<TencentFaceService.FaceDetectResult> detectByFile(@RequestParam("file") MultipartFile file) {
        byte[] bytes = null;
        try {
            if (file != null && !file.isEmpty()) bytes = file.getBytes();
        } catch (Exception ignored) {}
        TencentFaceService.FaceDetectResult r = tencentFaceService.detect(null, bytes);
        return Result.success(r);
    }

    @Operation(summary = "人脸比对（腾讯云SearchFaces）并生成比对记录")
    @LogAnnotation(value = "人脸比对", type = 2)
    @PostMapping(value = "/face/search", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Result<Map<String, Object>> search(@RequestBody FaceRegisterForm form) {
        Long operatorId = null;
        String operatorName = null;
        try {
            HttpServletRequest req = HttpContextUtil.getRequest();
            if (req != null) {
                Object uid = req.getAttribute("userId");
                Object uname = req.getAttribute("username");
                if (uid != null) operatorId = Long.valueOf(uid.toString());
                if (uname != null) operatorName = uname.toString();
                if (operatorId != null && (operatorName == null || operatorName.isEmpty())) {
                    try {
                        User u = userService.getById(operatorId);
                        if (u != null) {
                            operatorName = StringUtils.hasText(u.getName()) ? u.getName()
                                    : (StringUtils.hasText(u.getNickname()) ? u.getNickname() : u.getUsername());
                        }
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception ignored) {}

        TencentFaceService.FaceSearchResult sr = tencentFaceService.searchFace(form.getFaceImgBase64(), null);

        Face matchedFace = null;
        if (sr.isHasMatch() && StringUtils.hasText(sr.getMatchedPersonId())) {
            try {
                String pid = sr.getMatchedPersonId();
                matchedFace = faceService.lambdaQuery()
                        .eq(Face::getDeleted, 0)
                        .and(w -> w.eq(Face::getFaceId, pid).or().apply("CAST(id AS CHAR) = {0}", pid))
                        .one();
                if (matchedFace == null && StringUtils.hasText(sr.getMatchedPersonName())) {
                    matchedFace = faceService.lambdaQuery()
                            .eq(Face::getDeleted, 0)
                            .eq(Face::getName, sr.getMatchedPersonName())
                            .orderByDesc(Face::getCreateTime)
                            .last("LIMIT 1")
                            .one();
                }
            } catch (Exception ignored) {}
        }

        String compareImg = null;
        try {
            if (StringUtils.hasText(form.getFaceImgBase64()) && form.getFaceImgBase64().length() < 200000) {
                compareImg = form.getFaceImgBase64();
            }
        } catch (Exception ignored) {}

        String sourceType = "upload";
        try {
            if (StringUtils.hasText(form.getFaceImgBase64()) && form.getFaceImgBase64().startsWith("data:image")) {
                sourceType = form.getFaceImgBase64().contains("jpeg") || form.getFaceImgBase64().contains("jpg") ? "camera" : "upload";
            }
        } catch (Exception ignored) {}

        Long recordId = null;
        if (faceVerifyRecordService != null) {
            try {
                FaceVerifyRecord record = faceVerifyRecordService.createAndSave(
                        operatorId,
                        operatorName,
                        compareImg,
                        sourceType,
                        sr.isHasMatch(),
                        matchedFace,
                        sr.getScore(),
                        sr.getMessage()
                );
                if (record != null) recordId = record.getId();
            } catch (Exception e) {
                log.warn("人脸比对记录保存失败（如 face_verify_record 表未建可忽略）：{}", e.getMessage());
            }
        }

        Map<String, Object> map = new HashMap<>();
        map.put("search", sr);
        map.put("matchedFace", matchedFace);
        map.put("recordId", recordId);
        return Result.success(map);
    }

    @Operation(summary = "人脸比对（上传文件方式）并生成记录")
    @LogAnnotation(value = "人脸比对", type = 2)
    @PostMapping(value = "/face/search-form", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, Object>> searchByFile(@RequestParam("file") MultipartFile file) {
        Long operatorId = null;
        String operatorName = null;
        try {
            HttpServletRequest req = HttpContextUtil.getRequest();
            if (req != null) {
                Object uid = req.getAttribute("userId");
                Object uname = req.getAttribute("username");
                if (uid != null) operatorId = Long.valueOf(uid.toString());
                if (uname != null) operatorName = uname.toString();
                if (operatorId != null && (operatorName == null || operatorName.isEmpty())) {
                    try {
                        User u = userService.getById(operatorId);
                        if (u != null) {
                            operatorName = StringUtils.hasText(u.getName()) ? u.getName()
                                    : (StringUtils.hasText(u.getNickname()) ? u.getNickname() : u.getUsername());
                        }
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception ignored) {}

        byte[] bytes = null;
        try {
            if (file != null && !file.isEmpty()) bytes = file.getBytes();
        } catch (Exception ignored) {}
        TencentFaceService.FaceSearchResult sr = tencentFaceService.searchFace(null, bytes);

        Face matchedFace = null;
        if (sr.isHasMatch() && StringUtils.hasText(sr.getMatchedPersonId())) {
            try {
                String pid = sr.getMatchedPersonId();
                matchedFace = faceService.lambdaQuery()
                        .eq(Face::getDeleted, 0)
                        .and(w -> w.eq(Face::getFaceId, pid).or().apply("CAST(id AS CHAR) = {0}", pid))
                        .one();
                if (matchedFace == null && StringUtils.hasText(sr.getMatchedPersonName())) {
                    matchedFace = faceService.lambdaQuery()
                            .eq(Face::getDeleted, 0)
                            .eq(Face::getName, sr.getMatchedPersonName())
                            .orderByDesc(Face::getCreateTime)
                            .last("LIMIT 1")
                            .one();
                }
            } catch (Exception ignored) {}
        }

        Long recordId = null;
        if (faceVerifyRecordService != null) {
            try {
                FaceVerifyRecord record = faceVerifyRecordService.createAndSave(
                        operatorId,
                        operatorName,
                        null,
                        "file",
                        sr.isHasMatch(),
                        matchedFace,
                        sr.getScore(),
                        sr.getMessage()
                );
                if (record != null) recordId = record.getId();
            } catch (Exception e) {
                log.warn("人脸比对记录保存失败（如 face_verify_record 表未建可忽略）：{}", e.getMessage());
            }
        }

        Map<String, Object> map = new HashMap<>();
        map.put("search", sr);
        map.put("matchedFace", matchedFace);
        map.put("recordId", recordId);
        return Result.success(map);
    }

    @Operation(summary = "人脸比对记录列表")
    @GetMapping("/face/verify-record/list")
    public Result<PageVO<FaceVerifyRecord>> verifyRecordList(@ModelAttribute FaceVerifyListForm form) {
        PageVO<FaceVerifyRecord> pageVO = new PageVO<>();
        pageVO.setList(new ArrayList<>());
        pageVO.setTotal(0L);
        if (faceVerifyRecordService == null) return Result.success(pageVO);
        try {
            IPage<FaceVerifyRecord> page = faceVerifyRecordService.pageList(form);
            pageVO.setList(page.getRecords());
            pageVO.setTotal(page.getTotal());
        } catch (Exception e) {
            log.warn("人脸比对记录查询失败（如 face_verify_record 表未建可忽略）：{}", e.getMessage());
        }
        return Result.success(pageVO);
    }

    @Operation(summary = "同步本地所有人脸到腾讯云人员库")
    @LogAnnotation(value = "同步人脸到腾讯云", type = 3)
    @PostMapping("/face/sync-all")
    public Result<Map<String, Object>> syncAllToTencent() {
        Map<String, Object> r = faceService.syncAllToTencent();
        Integer total = r != null ? (Integer) r.get("total") : 0;
        Integer success = r != null ? (Integer) r.get("success") : 0;
        Integer failed = r != null ? (Integer) r.get("failed") : 0;
        Object reasonsObj = r != null ? r.get("failedReasons") : null;
        String msg;
        if (total == null || total == 0) msg = "本地暂无可用的人脸记录，请先在人脸库中录入";
        else if (failed == null || failed == 0) msg = "同步成功：共 " + total + " 条，成功 " + (success != null ? success : 0) + " 条，现在可以在「人脸比对」中进行 1:N 比对了";
        else msg = "同步完成：共 " + total + " 条，成功 " + (success != null ? success : 0) + " 条，失败 " + failed + " 条（可点击查看失败原因）";
        Result<Map<String, Object>> res = Result.success(r);
        res.setMsg(msg);
        return res;
    }
}
