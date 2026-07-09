package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.configuration.FileUploadConfig;
import com.lfc.new_community.entity.Face;
import com.lfc.new_community.form.FaceListForm;
import com.lfc.new_community.form.FaceRegisterForm;
import com.lfc.new_community.mapper.FaceMapper;
import com.lfc.new_community.service.FaceService;
import com.lfc.new_community.service.TencentFaceService;
import com.lfc.new_community.util.FaceApiMock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class FaceServiceImpl extends ServiceImpl<FaceMapper, Face> implements FaceService {

    @Autowired
    private FileUploadConfig fileUploadConfig;

    @Autowired
    private FaceApiMock faceApiMock;

    @Autowired
    private TencentFaceService tencentFaceService;

    @Override
    public IPage<Face> pageList(FaceListForm form) {
        LambdaQueryWrapper<Face> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(form.getPersonName())) {
            qw.like(Face::getName, form.getPersonName());
        }
        if (StringUtils.hasText(form.getName())) {
            qw.like(Face::getName, form.getName());
        }
        if (StringUtils.hasText(form.getUserType())) {
            qw.eq(Face::getUserType, form.getUserType());
        }
        if (StringUtils.hasText(form.getBuilding())) {
            qw.like(Face::getBuilding, form.getBuilding());
        }
        if (form.getStatus() != null) {
            qw.eq(Face::getStatus, form.getStatus());
        }
        qw.eq(Face::getDeleted, 0);
        qw.orderByDesc(Face::getCreateTime);
        Page<Face> page = new Page<>(form.getPageNo(), form.getPageSize());
        return this.page(page, qw);
    }

    private String saveMultipartFile(MultipartFile file, String personName) {
        if (file == null || file.isEmpty()) return null;
        String faceDir = fileUploadConfig.getFaceDir();
        File dir = new File(faceDir);
        if (!dir.exists()) dir.mkdirs();
        String originalName = file.getOriginalFilename();
        String ext = originalName != null && originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
        File dest = new File(dir, fileName);
        try {
            file.transferTo(dest);
            return "/upload/face/" + fileName;
        } catch (Exception e) {
            throw new RuntimeException("保存人脸图片失败", e);
        }
    }

    private String saveBase64(String base64) {
        if (!StringUtils.hasText(base64)) return null;
        if (base64.startsWith("/") || base64.toLowerCase().startsWith("http://") || base64.toLowerCase().startsWith("https://")) {
            return null;
        }
        String payload = base64;
        String ext = ".jpg";
        if (base64.contains(",")) {
            String header = base64.substring(0, base64.indexOf(","));
            payload = base64.substring(base64.indexOf(",") + 1);
            if (header.contains("image/png")) ext = ".png";
            else if (header.contains("image/jpeg") || header.contains("image/jpg")) ext = ".jpg";
        }
        String faceDir = fileUploadConfig.getFaceDir();
        File dir = new File(faceDir);
        if (!dir.exists()) dir.mkdirs();
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
        File dest = new File(dir, fileName);
        try (FileOutputStream fos = new FileOutputStream(dest)) {
            byte[] bytes = Base64.getDecoder().decode(payload);
            fos.write(bytes);
            fos.flush();
            return "/upload/face/" + fileName;
        } catch (Exception e) {
            throw new RuntimeException("解析并保存人脸图片失败", e);
        }
    }

    @Override
    public String uploadFaceImg(MultipartFile file) {
        return saveMultipartFile(file, "upload");
    }

    private byte[] readFaceBytes(String url) {
        if (!StringUtils.hasText(url)) return null;
        try {
            if (url.toLowerCase().startsWith("data:image")) {
                String payload = url.contains(",") ? url.substring(url.indexOf(",") + 1) : url;
                return Base64.getDecoder().decode(payload);
            }
            String localPath = null;
            if (url.startsWith("/upload/face/") || url.startsWith("upload/face/")) {
                String fname = url.substring(url.lastIndexOf('/') + 1);
                File f = new File(fileUploadConfig.getFaceDir(), fname);
                if (f.exists() && f.isFile()) localPath = f.getAbsolutePath();
            }
            if (localPath == null) {
                File f = new File(url);
                if (f.exists() && f.isFile()) localPath = f.getAbsolutePath();
            }
            if (localPath != null) {
                try (FileInputStream fis = new FileInputStream(localPath)) {
                    byte[] buf = new byte[fis.available()];
                    int off = 0;
                    while (off < buf.length) {
                        int n = fis.read(buf, off, buf.length - off);
                        if (n <= 0) break;
                        off += n;
                    }
                    byte[] r = new byte[off];
                    System.arraycopy(buf, 0, r, 0, off);
                    return r.length > 0 ? r : null;
                }
            }
            if (url.toLowerCase().startsWith("http://") || url.toLowerCase().startsWith("https://")) {
                try (InputStream is = new URI(url).toURL().openStream()) {
                    byte[] all = is.readAllBytes();
                    return all != null && all.length > 0 ? all : null;
                } catch (UnsupportedOperationException e) {
                    try (InputStream is = new URL(url).openStream()) {
                        byte[] all = is.readAllBytes();
                        return all != null && all.length > 0 ? all : null;
                    }
                }
            }
        } catch (Exception e) {
            log.warn("[人脸同步] 读取图片失败 url={}: {}", url, e.getMessage());
        }
        return null;
    }

    @Override
    public Map<String, Object> syncAllToTencent() {
        Map<String, Object> result = new HashMap<>();
        List<Face> all = this.lambdaQuery()
                .eq(Face::getDeleted, 0)
                .orderByAsc(Face::getId)
                .list();
        int total = all != null ? all.size() : 0;
        int success = 0;
        int failed = 0;
        int skipped = 0;
        List<String> failedReasons = new ArrayList<>();
        List<Map<String, Object>> failedItems = new ArrayList<>();
        try {
            tencentFaceService.ensureGroup(null);
        } catch (Exception e) {
            log.warn("[人脸同步] 确保人员库存在失败: {}", e.getMessage());
        }
        if (all != null) {
            for (Face face : all) {
                if (face == null) continue;
                if (face.getStatus() == null || face.getStatus() != 1
                        || (!StringUtils.hasText(face.getFaceUrl()) && !StringUtils.hasText(face.getFaceImg()))) {
                    skipped++;
                    continue;
                }
                Long id = face.getId();
                String name = face.getName();
                String personId = id != null ? id.toString() : face.getFaceId();
                byte[] bytes = readFaceBytes(face.getFaceUrl());
                if (bytes == null && StringUtils.hasText(face.getFaceImg())) {
                    bytes = readFaceBytes(face.getFaceImg());
                }
                if (bytes == null) {
                    failed++;
                    String reason = "图片无法读取：" + (face.getFaceUrl() != null ? face.getFaceUrl() : face.getFaceImg());
                    failedReasons.add(reason);
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", id);
                    item.put("name", name);
                    item.put("reason", reason);
                    failedItems.add(item);
                    continue;
                }
                try {
                    try { tencentFaceService.removePersonFace(personId); } catch (Exception ignored) {}
                    boolean ok = tencentFaceService.addPersonFace(personId, name, null, bytes);
                    if (ok) success++;
                    else {
                        failed++;
                        String reason = "调用腾讯云 CreatePerson 返回 false，请检查 application.yml 密钥或查看后端日志";
                        failedReasons.add(reason);
                        Map<String, Object> item = new HashMap<>();
                        item.put("id", id);
                        item.put("name", name);
                        item.put("reason", reason);
                        failedItems.add(item);
                    }
                } catch (Exception e) {
                    failed++;
                    String reason = "注册异常：" + e.getMessage();
                    failedReasons.add(reason);
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", id);
                    item.put("name", name);
                    item.put("reason", reason);
                    failedItems.add(item);
                    log.warn("[人脸同步] 注册失败 faceId={}, name={}: {}", id, name, e.getMessage());
                }
            }
        }
        result.put("total", total);
        result.put("success", success);
        result.put("failed", failed);
        result.put("skipped", skipped);
        if (!failedReasons.isEmpty()) {
            result.put("failedReasons", failedReasons);
            result.put("failedItems", failedItems);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long register(FaceRegisterForm form) {
        Face face;
        boolean isUpdate = form.getId() != null;
        if (isUpdate) {
            face = this.getById(form.getId());
            if (face == null) face = new Face();
        } else {
            face = new Face();
        }
        if (StringUtils.hasText(form.getName())) face.setName(form.getName());
        if (StringUtils.hasText(form.getPersonName())) face.setName(form.getPersonName());
        if (StringUtils.hasText(form.getUserType())) face.setUserType(form.getUserType());
        if (StringUtils.hasText(form.getBuilding())) face.setBuilding(form.getBuilding());
        if (form.getPersonId() != null) face.setPersonId(form.getPersonId());

        String imgPath = null;
        byte[] rawImgBytes = null;
        MultipartFile mf = form.getFaceImg();
        if (mf != null && !mf.isEmpty()) {
            imgPath = saveMultipartFile(mf, face.getName());
            try { rawImgBytes = mf.getBytes(); } catch (Exception ignored) {}
        } else if (StringUtils.hasText(form.getFaceImgBase64())) {
            imgPath = saveBase64(form.getFaceImgBase64());
            try {
                String payload = form.getFaceImgBase64();
                if (payload.contains(",")) payload = payload.substring(payload.indexOf(",") + 1);
                rawImgBytes = Base64.getDecoder().decode(payload);
            } catch (Exception ignored) {}
        }
        if (imgPath != null) {
            face.setFaceUrl(imgPath);
            try {
                String fid = faceApiMock.registerFace(imgPath, face.getName());
                if (StringUtils.hasText(fid)) {
                    if (!StringUtils.hasText(form.getFaceId())) {
                        face.setFaceId(fid);
                    }
                }
            } catch (Exception ignore) {}
        }
        if (StringUtils.hasText(form.getFaceId())) {
            face.setFaceId(form.getFaceId());
        } else if (!StringUtils.hasText(face.getFaceId())) {
            face.setFaceId("FACE" + System.currentTimeMillis() + String.format("%04d", (int)(Math.random()*9999)));
        }

        if (!isUpdate) {
            face.setStatus(1);
            face.setDeleted(0);
            face.setRegisterTime(LocalDateTime.now());
            face.setCreateTime(LocalDateTime.now());
            face.setUpdateTime(LocalDateTime.now());
            this.save(face);
        } else {
            face.setUpdateTime(LocalDateTime.now());
            this.updateById(face);
        }

        final Long fidFinal = face.getId();
        final String tencentPersonId = (fidFinal != null) ? fidFinal.toString() : face.getFaceId();
        if ((imgPath != null || rawImgBytes != null) && face.getStatus() != null && face.getStatus() == 1) {
            try {
                if (isUpdate) {
                    try { tencentFaceService.removePersonFace(tencentPersonId); } catch (Exception ignored) {}
                }
                boolean ok = tencentFaceService.addPersonFace(
                        tencentPersonId,
                        face.getName(),
                        form.getFaceImgBase64(),
                        rawImgBytes
                );
                if (!ok) {
                    log.warn("[人脸同步] 录入人脸时注册腾讯云人员库失败，personId={}, name={}；可在人脸管理页点击「同步所有人脸到腾讯云」重试",
                            tencentPersonId, face.getName());
                }
            } catch (Exception e) {
                log.warn("[人脸同步] 录入人脸时注册腾讯云人员库异常，personId={}, name={}: {}",
                        tencentPersonId, face.getName(), e.getMessage());
            }
        }

        form.setFaceId(face.getFaceId());
        return face.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeFace(Long id) {
        Face face = new Face();
        face.setId(id);
        face.setDeleted(1);
        return this.updateById(face);
    }
}
