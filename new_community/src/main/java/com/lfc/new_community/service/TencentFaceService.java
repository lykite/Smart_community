package com.lfc.new_community.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.lfc.new_community.configuration.TencentCloudProperties;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.iai.v20200303.IaiClient;
import com.tencentcloudapi.iai.v20200303.models.DetectFaceRequest;
import com.tencentcloudapi.iai.v20200303.models.DetectFaceResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TencentFaceService {

    private final TencentCloudProperties props;

    @Data
    public static class FaceDetectResult {
        private boolean success;
        private String message;
        private boolean hasFace;
        private Integer faceCount;
        private String faceModelVersion;
        private List<DetectedFace> faces;
    }

    @Data
    public static class DetectedFace {
        private Integer x;
        private Integer y;
        private Integer width;
        private Integer height;
        private Integer age;
        private String gender;
        private String expression;
        private Integer beauty;
        private Integer glasses;
    }

    private static String base64Only(String base64) {
        if (!StringUtils.hasText(base64)) return null;
        if (base64.startsWith("/") || base64.toLowerCase().startsWith("http")) return null;
        String payload = base64;
        if (base64.contains(",")) {
            payload = base64.substring(base64.indexOf(",") + 1);
        }
        return payload;
    }

    private static Integer toInt(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).intValue();
        try { return Integer.parseInt(v.toString()); } catch (Exception e) { return null; }
    }

    private static String toStr(Object v) {
        return v == null ? null : v.toString();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> toMap(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Map) return (Map<String, Object>) obj;
        try {
            java.lang.reflect.Method m = obj.getClass().getMethod("toMap");
            Object r = m.invoke(obj);
            if (r instanceof Map) return (Map<String, Object>) r;
        } catch (Exception ignored) {}
        try {
            JSONObject json = JSON.parseObject(JSON.toJSONString(obj));
            if (json != null) return (Map<String, Object>) json;
        } catch (Exception ignored) {}
        return null;
    }

    public FaceDetectResult detect(String faceImgBase64, byte[] rawBytes) {
        FaceDetectResult r = new FaceDetectResult();
        r.setSuccess(false);
        r.setHasFace(false);
        r.setFaceCount(0);
        r.setFaces(new ArrayList<>());
        if (!StringUtils.hasText(props.getSecretId()) || !StringUtils.hasText(props.getSecretKey())) {
            r.setMessage("尚未配置腾讯云密钥(secretId/secretKey)，请在 application.yml 中配置 tencent.cloud.*");
            return r;
        }
        try {
            String imagePayload = null;
            if (faceImgBase64 != null) {
                imagePayload = base64Only(faceImgBase64);
            } else if (rawBytes != null && rawBytes.length > 0) {
                imagePayload = java.util.Base64.getEncoder().encodeToString(rawBytes);
            }
            if (!StringUtils.hasText(imagePayload)) {
                r.setMessage("图片内容为空，无法检测");
                return r;
            }

            Credential cred = new Credential(props.getSecretId(), props.getSecretKey());
            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint(StringUtils.hasText(props.getEndpoint()) ? props.getEndpoint() : "iai.tencentcloudapi.com");
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);
            String region = StringUtils.hasText(props.getRegion()) ? props.getRegion() : "ap-beijing";

            IaiClient client = new IaiClient(cred, region, clientProfile);
            DetectFaceRequest req = new DetectFaceRequest();
            req.setImage(imagePayload);
            req.setMaxFaceNum(5L);
            req.setMinFaceSize(40L);
            req.setNeedFaceAttributes(1L);
            req.setNeedQualityDetection(1L);

            DetectFaceResponse resp = client.DetectFace(req);
            r.setSuccess(true);

            Map<String, Object> respMap = toMap(resp);
            if (respMap != null) {
                r.setFaceModelVersion(toStr(respMap.get("FaceModelVersion")));
                Object faceNumObj = respMap.get("FaceNum");
                Object infosObj = null;
                for (String key : new String[]{"FaceInfosSet", "FaceInfos", "faceInfos", "faceInfosSet", "FaceInfoList"}) {
                    if (respMap.containsKey(key)) { infosObj = respMap.get(key); break; }
                }
                List<DetectedFace> list = new ArrayList<>();
                int cnt = 0;
                if (infosObj != null) {
                    List<?> arr;
                    if (infosObj instanceof List) {
                        arr = (List<?>) infosObj;
                    } else {
                        try {
                            JSONArray ja = JSONArray.from(infosObj);
                            arr = ja != null ? ja.toJavaList(Object.class) : null;
                        } catch (Exception e) { arr = null; }
                    }
                    if (arr != null) {
                        cnt = arr.size();
                        for (Object item : arr) {
                            Map<String, Object> info = toMap(item);
                            if (info == null) continue;
                            DetectedFace f = new DetectedFace();

                            Object rectObj = null;
                            for (String key : new String[]{"FaceRect", "faceRect"}) {
                                if (info.containsKey(key)) { rectObj = info.get(key); break; }
                            }
                            Map<String, Object> rect = rectObj != null ? toMap(rectObj) : info;
                            if (rect != null) {
                                f.setX(toInt(rect.get("X") != null ? rect.get("X") : rect.get("x")));
                                f.setY(toInt(rect.get("Y") != null ? rect.get("Y") : rect.get("y")));
                                f.setWidth(toInt(rect.get("Width") != null ? rect.get("Width") : rect.get("width")));
                                f.setHeight(toInt(rect.get("Height") != null ? rect.get("Height") : rect.get("height")));
                            }

                            Object attrObj = null;
                            for (String key : new String[]{"FaceAttributesInfo", "faceAttributesInfo", "FaceAttributes"}) {
                                if (info.containsKey(key)) { attrObj = info.get(key); break; }
                            }
                            Map<String, Object> attr = attrObj != null ? toMap(attrObj) : info;

                            if (attr != null) {
                                Integer ageV = toInt(attr.get("Age") != null ? attr.get("Age") : attr.get("age"));
                                f.setAge(ageV);
                                Object genderRaw = attr.get("Gender") != null ? attr.get("Gender") : attr.get("gender");
                                String gend = toStr(genderRaw);
                                if (gend != null) {
                                    if ("0".equals(gend) || "女".contains(gend) || "female".equalsIgnoreCase(gend)) gend = "女";
                                    else if ("1".equals(gend) || "男".contains(gend) || "male".equalsIgnoreCase(gend)) gend = "男";
                                }
                                f.setGender(gend);
                                f.setBeauty(toInt(attr.get("Beauty") != null ? attr.get("Beauty") : attr.get("beauty")));
                                f.setGlasses(toInt(attr.get("Glasses") != null ? attr.get("Glasses") : attr.get("glasses")));
                                Object exprRaw = attr.get("Expression") != null ? attr.get("Expression") : attr.get("expression");
                                Integer exprV = toInt(exprRaw);
                                if (exprV != null) {
                                    if (exprV < 30) f.setExpression("平静");
                                    else if (exprV < 70) f.setExpression("微笑");
                                    else f.setExpression("大笑");
                                }
                            }

                            if (f.getX() == null && info.containsKey("X")) f.setX(toInt(info.get("X")));
                            if (f.getY() == null && info.containsKey("Y")) f.setY(toInt(info.get("Y")));
                            if (f.getWidth() == null && info.containsKey("Width")) f.setWidth(toInt(info.get("Width")));
                            if (f.getHeight() == null && info.containsKey("Height")) f.setHeight(toInt(info.get("Height")));
                            if (f.getAge() == null && info.containsKey("Age")) f.setAge(toInt(info.get("Age")));
                            if (f.getBeauty() == null && info.containsKey("Beauty")) f.setBeauty(toInt(info.get("Beauty")));
                            if (f.getGlasses() == null && info.containsKey("Glasses")) f.setGlasses(toInt(info.get("Glasses")));

                            list.add(f);
                        }
                    }
                }
                if (faceNumObj != null && cnt == 0) cnt = toInt(faceNumObj) != null ? toInt(faceNumObj) : 0;
                r.setFaceCount(cnt);
                r.setHasFace(cnt > 0);
                r.setFaces(list);
                if (cnt > 0) {
                    r.setMessage("检测到 " + cnt + " 张人脸，可以录入");
                } else {
                    r.setMessage("没有检测到人脸信息，请重新拍摄或上传包含人脸的图片");
                }
            } else {
                r.setMessage("检测成功，但解析返回结果失败");
            }
            return r;
        } catch (TencentCloudSDKException e) {
            String realMsg = unwrapMessage(e);
            log.warn("Tencent face detect failed: {}", realMsg, e);
            r.setMessage("人脸识别服务调用失败：" + (realMsg != null ? realMsg : "请检查腾讯云密钥配置与网络连接"));
            return r;
        } catch (Exception e) {
            String realMsg = unwrapMessage(e);
            log.warn("Tencent face detect unknown error: {}", realMsg, e);
            r.setMessage("检测过程出错：" + (realMsg != null ? realMsg : "未知异常，请稍后重试"));
            return r;
        }
    }

    @Data
    public static class FaceSearchResult {
        private boolean success;
        private boolean degradeMode;
        private String message;
        private boolean hasMatch;
        private String matchedPersonId;
        private String matchedPersonName;
        private String matchedFaceId;
        private Double score;
        private Double threshold;
        private List<Map<String, Object>> candidates;
    }

    private static Double toDouble(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).doubleValue();
        try { return Double.parseDouble(v.toString()); } catch (Exception e) { return null; }
    }

    private static Long toLong(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).longValue();
        try { return Long.parseLong(v.toString()); } catch (Exception e) { return null; }
    }

    private static Throwable unwrapThrowable(Throwable t) {
        if (t == null) return null;
        int guard = 0;
        Throwable cur = t;
        while ((cur instanceof java.lang.reflect.InvocationTargetException
                || cur instanceof java.util.concurrent.ExecutionException
                || (cur.getCause() != null && cur != cur.getCause()))
                && guard < 20) {
            Throwable cause = cur.getCause();
            if (cause == null || cause == cur) break;
            cur = cause;
            guard++;
        }
        return cur;
    }

    private static String unwrapMessage(Throwable t) {
        if (t == null) return null;
        Throwable real = unwrapThrowable(t);
        String msg = real.getMessage();
        if (msg == null || msg.isEmpty()) {
            if (t.getMessage() != null && !t.getMessage().isEmpty()) msg = t.getMessage();
        }
        if (msg == null || msg.isEmpty()) {
            String cn = real.getClass().getSimpleName();
            msg = cn != null && !cn.isEmpty() ? cn : "服务调用失败";
        }
        return msg;
    }

    private IaiClient createClient() {
        Credential cred = new Credential(props.getSecretId(), props.getSecretKey());
        HttpProfile httpProfile = new HttpProfile();
        httpProfile.setEndpoint(StringUtils.hasText(props.getEndpoint()) ? props.getEndpoint() : "iai.tencentcloudapi.com");
        ClientProfile clientProfile = new ClientProfile();
        clientProfile.setHttpProfile(httpProfile);
        String region = StringUtils.hasText(props.getRegion()) ? props.getRegion() : "ap-beijing";
        return new IaiClient(cred, region, clientProfile);
    }

    private static Object newInstance(String fullClassName) {
        try { return Class.forName(fullClassName).getDeclaredConstructor().newInstance(); }
        catch (Exception e) { return null; }
    }

    private static void setReqParam(Object req, String name, Object val) {
        if (req == null || name == null || val == null) return;
        String methodName = "set" + name.substring(0,1).toUpperCase() + name.substring(1);
        try {
            java.lang.reflect.Method[] methods = req.getClass().getMethods();
            java.lang.reflect.Method found = null;
            for (java.lang.reflect.Method m : methods) {
                if (m.getName().equalsIgnoreCase(methodName) && m.getParameterCount() == 1) {
                    found = m; break;
                }
            }
            if (found != null) {
                Class<?> pt = found.getParameterTypes()[0];
                Object castVal = val;
                if (val instanceof Long && (pt == Integer.class || pt == int.class)) castVal = ((Long) val).intValue();
                if (val instanceof Integer && (pt == Long.class || pt == long.class)) castVal = ((Integer) val).longValue();
                if (val instanceof Integer && (pt == Double.class || pt == double.class)) castVal = ((Integer) val).doubleValue();
                if (val instanceof Long && (pt == Double.class || pt == double.class)) castVal = ((Long) val).doubleValue();
                if (val instanceof Integer && (pt == Float.class || pt == float.class)) castVal = ((Integer) val).floatValue();
                if (val instanceof Long && (pt == Float.class || pt == float.class)) castVal = ((Long) val).floatValue();
                found.invoke(req, castVal);
            }
        } catch (Exception ignored) {
        }
    }

    private static Object invokeClient(IaiClient client, String methodName, Object req) throws Exception {
        java.lang.reflect.Method found = null;
        for (java.lang.reflect.Method m : IaiClient.class.getMethods()) {
            if (m.getName().equalsIgnoreCase(methodName) && m.getParameterCount() == 1) {
                found = m; break;
            }
        }
        if (found == null) throw new NoSuchMethodException("IaiClient." + methodName);
        try {
            return found.invoke(client, req);
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable target = ite.getTargetException();
            if (target == null) target = ite.getCause();
            if (target == null) throw ite;
            if (target instanceof Exception) throw (Exception) target;
            if (target instanceof Error) throw (Error) target;
            throw new RuntimeException(target);
        }
    }

    public boolean ensureGroup(String groupId) {
        if (!StringUtils.hasText(props.getSecretId()) || !StringUtils.hasText(props.getSecretKey())) return false;
        if (!StringUtils.hasText(groupId)) groupId = props.getIaiGroupId();
        try {
            IaiClient client = createClient();
            Object req = newInstance("com.tencentcloudapi.iai.v20200303.models.CreateGroupRequest");
            if (req == null) req = newInstance("com.tencentcloudapi.iai.v20180301.models.CreateGroupRequest");
            if (req == null) return false;
            setReqParam(req, "GroupId", groupId);
            setReqParam(req, "GroupName", groupId);
            setReqParam(req, "FaceModelVersion", "3.0");
            invokeClient(client, "CreateGroup", req);
            return true;
        } catch (Exception e) {
            String msg = unwrapMessage(e);
            if (msg != null && (msg.contains("already") || msg.contains("已存在") || msg.contains("Already") || msg.contains("Conflict") || msg.contains("1300"))) {
                return true;
            }
            log.warn("Tencent ensureGroup failed: {}", msg, e);
            return false;
        }
    }

    public boolean addPersonFace(String personId, String personName, String faceImgBase64, byte[] rawBytes) {
        if (!StringUtils.hasText(props.getSecretId()) || !StringUtils.hasText(props.getSecretKey())) return false;
        if (!StringUtils.hasText(personId)) return false;
        String groupId = props.getIaiGroupId();
        ensureGroup(groupId);
        try {
            String imagePayload = null;
            if (StringUtils.hasText(faceImgBase64)) {
                imagePayload = base64Only(faceImgBase64);
            } else if (rawBytes != null && rawBytes.length > 0) {
                imagePayload = java.util.Base64.getEncoder().encodeToString(rawBytes);
            }
            if (!StringUtils.hasText(imagePayload)) return false;

            IaiClient client = createClient();
            Object req = newInstance("com.tencentcloudapi.iai.v20200303.models.CreatePersonRequest");
            if (req == null) req = newInstance("com.tencentcloudapi.iai.v20180301.models.CreatePersonRequest");
            if (req == null) return false;
            setReqParam(req, "GroupId", groupId);
            setReqParam(req, "PersonId", personId);
            setReqParam(req, "PersonName", StringUtils.hasText(personName) ? personName : "用户" + personId);
            setReqParam(req, "Image", imagePayload);
            setReqParam(req, "UniquePersonControl", 2L);
            setReqParam(req, "QualityControl", 1L);
            invokeClient(client, "CreatePerson", req);
            return true;
        } catch (Exception e) {
            log.warn("Tencent addPersonFace failed: {}", unwrapMessage(e), e);
            return false;
        }
    }

    public boolean removePersonFace(String personId) {
        if (!StringUtils.hasText(props.getSecretId()) || !StringUtils.hasText(props.getSecretKey())) return false;
        if (!StringUtils.hasText(personId)) return false;
        try {
            IaiClient client = createClient();
            Object req = newInstance("com.tencentcloudapi.iai.v20200303.models.DeletePersonRequest");
            if (req == null) req = newInstance("com.tencentcloudapi.iai.v20180301.models.DeletePersonRequest");
            if (req == null) return false;
            setReqParam(req, "GroupId", props.getIaiGroupId());
            setReqParam(req, "PersonId", personId);
            invokeClient(client, "DeletePerson", req);
            return true;
        } catch (Exception e) {
            log.warn("Tencent removePersonFace failed: {}", unwrapMessage(e), e);
            return false;
        }
    }

    public FaceSearchResult searchFace(String faceImgBase64, byte[] rawBytes) {
        FaceSearchResult r = new FaceSearchResult();
        r.setSuccess(false);
        r.setHasMatch(false);
        r.setDegradeMode(false);
        r.setThreshold(props.getSearchScoreThreshold() != null ? props.getSearchScoreThreshold() : 75.0);
        r.setCandidates(new ArrayList<>());
        if (!StringUtils.hasText(props.getSecretId()) || !StringUtils.hasText(props.getSecretKey())) {
            r.setDegradeMode(true);
            r.setMessage("尚未配置腾讯云密钥，将启用本地模拟比对（始终返回库中最新匹配居民，75分基准线）");
            return r;
        }
        try {
            String imagePayload = null;
            if (StringUtils.hasText(faceImgBase64)) imagePayload = base64Only(faceImgBase64);
            else if (rawBytes != null && rawBytes.length > 0) imagePayload = java.util.Base64.getEncoder().encodeToString(rawBytes);
            if (!StringUtils.hasText(imagePayload)) {
                r.setMessage("图片内容为空，无法比对");
                return r;
            }
            IaiClient client = createClient();
            ensureGroup(props.getIaiGroupId());
            Object req = newInstance("com.tencentcloudapi.iai.v20200303.models.SearchFacesRequest");
            if (req == null) req = newInstance("com.tencentcloudapi.iai.v20180301.models.SearchFacesRequest");
            if (req == null) {
                r.setMessage("当前 SDK 版本未找到 SearchFacesRequest");
                return r;
            }
            setReqParam(req, "GroupIds", new String[]{ props.getIaiGroupId() });
            setReqParam(req, "Image", imagePayload);
            setReqParam(req, "MaxFaceNum", 1L);
            setReqParam(req, "MinScore", (long) Math.floor(r.getThreshold()));
            setReqParam(req, "NeedPersonInfo", 1L);
            setReqParam(req, "QualityControl", 1L);

            Object resp = invokeClient(client, "SearchFaces", req);
            r.setSuccess(true);
            Map<String, Object> respMap = toMap(resp);
            if (respMap == null) {
                r.setMessage("比对返回为空");
                return r;
            }
            Object rawList = null;
            for (String k : new String[]{"Results", "results", "Candidates", "candidates", "FaceMatches", "faceMatches"}) {
                if (respMap.containsKey(k)) { rawList = respMap.get(k); break; }
            }
            List<Object> arr = null;
            if (rawList instanceof List) {
                arr = (List<Object>) rawList;
            } else if (rawList != null) {
                try { JSONArray ja = JSONArray.from(rawList); arr = ja != null ? ja.toJavaList(Object.class) : null; }
                catch (Exception e) { arr = null; }
            }
            Double bestScore = null;
            if (arr != null && !arr.isEmpty()) {
                Object first = arr.get(0);
                Map<String, Object> firstMap = toMap(first);
                // first 可能直接是 {PersonId, FaceId, Score, PersonName}，或嵌套 Candidates
                if (firstMap != null) {
                    List<Map<String, Object>> candidates = new ArrayList<>();
                    candidates.add(firstMap);
                    r.setCandidates(candidates);

                    Object candsRaw = null;
                    for (String k : new String[]{"Candidates", "candidates", "FaceCandidates"}) {
                        if (firstMap.containsKey(k)) { candsRaw = firstMap.get(k); break; }
                    }
                    if (candsRaw != null) {
                        List<Object> inner = null;
                        if (candsRaw instanceof List) inner = (List<Object>) candsRaw;
                        else { try { JSONArray ja = JSONArray.from(candsRaw); inner = ja.toJavaList(Object.class); } catch (Exception ignored) {} }
                        if (inner != null && !inner.isEmpty()) {
                            candidates.clear();
                            for (Object o : inner) {
                                Map<String, Object> om = toMap(o);
                                if (om != null) candidates.add(om);
                            }
                        }
                    }

                    Map<String, Object> best = candidates.get(0);
                    String pid = toStr(best.get("PersonId") != null ? best.get("PersonId") : best.get("personId"));
                    String fid = toStr(best.get("FaceId") != null ? best.get("FaceId") : best.get("faceId"));
                    String pname = toStr(best.get("PersonName") != null ? best.get("PersonName") : best.get("personName"));
                    Double score = toDouble(best.get("Score") != null ? best.get("Score") : best.get("score"));
                    if (score == null) score = toDouble(firstMap.get("Score"));
                    if (pid == null) pid = toStr(firstMap.get("PersonId"));
                    if (pname == null) pname = toStr(firstMap.get("PersonName"));
                    if (fid == null) fid = toStr(firstMap.get("FaceId"));
                    bestScore = score;
                    r.setMatchedPersonId(pid);
                    r.setMatchedFaceId(fid);
                    r.setMatchedPersonName(pname);
                    r.setScore(score);
                    if (score != null && score >= (r.getThreshold() != null ? r.getThreshold() : 75.0)) {
                        r.setHasMatch(true);
                        r.setMessage("比对成功，相似度 " + String.format("%.1f", score) + " 分：" + (pname != null ? pname : pid));
                    } else if (score != null) {
                        r.setHasMatch(false);
                        r.setMessage("未匹配到库中居民，最高相似度 " + String.format("%.1f", score) + " 分（阈值 " + r.getThreshold().intValue() + "）");
                    } else {
                        r.setHasMatch(false);
                        r.setMessage("库中未查询到匹配的人脸");
                    }
                }
            } else {
                r.setHasMatch(false);
                r.setMessage("库中未查询到匹配的人脸，请先在人脸管理中录入该居民");
            }
            return r;
        } catch (Exception e) {
            String realMsg = unwrapMessage(e);
            log.warn("Tencent searchFace failed: {}", realMsg, e);
            String tip;
            if (realMsg == null || realMsg.isEmpty() || "null".equalsIgnoreCase(realMsg)) {
                tip = "比对服务调用失败（未知错误），请检查：腾讯云密钥是否正确、服务器能否访问腾讯云 iai.tencentcloudapi.com、以及图片是否为有效的正脸照";
            } else {
                String lower = realMsg.toLowerCase();
                StringBuilder hint = new StringBuilder();
                if (lower.contains("auth") || lower.contains("签名") || lower.contains("signature") || lower.contains("secret") || lower.contains("credential") || lower.contains("401") || lower.contains("403") || lower.contains("invalid")) {
                    hint.append("请检查 application.yml 的 tencent.cloud.secret-id / secret-key 是否填写正确");
                } else if (lower.contains("time") && lower.contains("expired")) {
                    hint.append("服务器时间与腾讯云时间偏差过大，请校准服务器时间");
                } else if (lower.contains("network") || lower.contains("timeout") || lower.contains("connect") || lower.contains("unreachable") || lower.contains("no route")) {
                    hint.append("服务器无法访问腾讯云 iai.tencentcloudapi.com，请检查网络/防火墙/代理");
                } else if (lower.contains("limit") || lower.contains("qps") || lower.contains("quota")) {
                    hint.append("腾讯云接口限流或配额不足");
                } else if (lower.contains("unsupported") || (lower.contains("image") && (lower.contains("invalid") || lower.contains("not") || lower.contains("format") || lower.contains("error"))) || lower.contains("not image") || lower.contains("empty") && lower.contains("image")) {
                    hint.append("图片格式不支持或内容为空，请使用清晰的正脸 JPG/PNG 图片");
                } else if (lower.contains("no face") || lower.contains("noface") || lower.contains("no detect") || lower.contains("未检测到人脸") || lower.contains("图片中没有人脸") || lower.contains("图片不包含人脸")) {
                    hint.append("图片中未检测到人脸，请上传包含清晰正脸的照片");
                } else if ((lower.contains("group") || lower.contains("分组")) && (lower.contains("not exist") || lower.contains("not found") || lower.contains("不存在") || lower.contains("not created"))) {
                    hint.append("人员库不存在，可先在人脸管理中录入任意人脸以触发创建");
                } else if ((lower.contains("group") || lower.contains("分组") || lower.contains("人员库")) && (lower.contains("no person") || lower.contains("没有人") || lower.contains("没有人脸") || lower.contains("空") && lower.contains("组"))) {
                    hint.append("人员库中还没有注册任何人脸：请先在「人脸库」Tab 录入人脸（录入时会自动同步到腾讯云）；若此前已录入，请点击页面中的「同步所有人脸到腾讯云」按钮一次性补齐");
                }
                tip = "比对失败：" + realMsg + (hint.length() > 0 ? "（提示：" + hint + "）" : "");
            }
            r.setMessage(tip);
            return r;
        }
    }

}
