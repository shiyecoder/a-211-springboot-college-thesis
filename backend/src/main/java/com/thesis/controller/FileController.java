package com.thesis.controller;

import com.thesis.common.PageResult;
import com.thesis.common.Result;
import com.thesis.entity.Document;
import com.thesis.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传下载控制器
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    @Value("${file.upload-path}")
    private String uploadPath;

    @Autowired
    private DocumentService documentService;

    /**
     * 通用文件上传接口
     * @param file 上传的文件
     * @return 文件存储相对路径
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }
        try {
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String ext = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
            String newFileName = UUID.randomUUID().toString().replace("-", "") + ext;

            // 确保上传目录存在
            File dir = new File(uploadPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 保存文件
            File dest = new File(uploadPath + newFileName);
            file.transferTo(dest);

            // 返回相对路径
            return Result.success("上传成功", newFileName);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 头像上传接口
     */
    @PostMapping("/uploadAvatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }
        try {
            String originalFilename = file.getOriginalFilename();
            String ext = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
            String newFileName = "avatar/" + UUID.randomUUID().toString().replace("-", "") + ext;

            File dir = new File(uploadPath + "avatar/");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File dest = new File(uploadPath + newFileName);
            file.transferTo(dest);

            return Result.success("上传成功", newFileName);
        } catch (IOException e) {
            return Result.error("头像上传失败：" + e.getMessage());
        }
    }

    /**
     * 论文文档上传接口
     */
    @PostMapping("/uploadDocument")
    public Result<?> uploadDocument(@RequestParam("file") MultipartFile file,
                                    @RequestParam("docType") String docType,
                                    HttpServletRequest request) {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }
        try {
            Long studentId = (Long) request.getAttribute("userId");
            String originalFilename = file.getOriginalFilename();
            String ext = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
            String newFileName = "documents/" + UUID.randomUUID().toString().replace("-", "") + ext;

            File dir = new File(uploadPath + "documents/");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File dest = new File(uploadPath + newFileName);
            file.transferTo(dest);

            // 保存文档记录到数据库
            Document document = new Document();
            document.setStudentId(studentId);
            document.setDocType(docType);
            document.setFileName(originalFilename);
            document.setFilePath(newFileName);
            document.setFileSize(file.getSize());
            document.setStage(docType);
            documentService.insert(document);

            return Result.success("文档上传成功");
        } catch (IOException e) {
            return Result.error("文档上传失败：" + e.getMessage());
        }
    }

    /**
     * 文件下载接口
     */
    @GetMapping("/download/**")
    public void download(HttpServletRequest request, HttpServletResponse response) {
        try {
            String fileName = extractRelativeFilePath(request, "/api/file/download/");
            File file = new File(uploadPath + fileName);
            if (!file.exists()) {
                response.setStatus(404);
                return;
            }
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(file.getName(), "UTF-8"));
            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[4096];
                int len;
                while ((len = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, len);
                }
                os.flush();
            }
        } catch (Exception e) {
            // 下载失败，忽略
        }
    }

    /**
     * 文件预览/访问接口
     */
    @GetMapping("/preview/**")
    public void preview(HttpServletRequest request, HttpServletResponse response) {
        try {
            String fileName = extractRelativeFilePath(request, "/api/file/preview/");
            File file = new File(uploadPath + fileName);
            if (!file.exists()) {
                response.setStatus(404);
                return;
            }
            // 根据扩展名设置Content-Type
            String ext = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
            switch (ext) {
                case "jpg":
                case "jpeg":
                    response.setContentType("image/jpeg");
                    break;
                case "png":
                    response.setContentType("image/png");
                    break;
                case "gif":
                    response.setContentType("image/gif");
                    break;
                case "pdf":
                    response.setContentType("application/pdf");
                    break;
                default:
                    response.setContentType("application/octet-stream");
                    break;
            }
            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[4096];
                int len;
                while ((len = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, len);
                }
                os.flush();
            }
        } catch (Exception e) {
            // 预览失败，忽略
        }
    }

    private String extractRelativeFilePath(HttpServletRequest request, String prefix) {
        String requestUri = request.getRequestURI();
        String fileName = requestUri.startsWith(prefix) ? requestUri.substring(prefix.length()) : "";
        return URLDecoder.decode(fileName, StandardCharsets.UTF_8);
    }

    /** 查询文档列表（学生自己的） */
    @GetMapping("/document/my")
    public Result<PageResult<Document>> myDocuments(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String docType,
            HttpServletRequest request) {
        Long studentId = (Long) request.getAttribute("userId");
        return Result.success(documentService.findList(pageNum, pageSize, studentId, docType, null));
    }

    /** 查询文档列表（管理员/教师视角） */
    @GetMapping("/document/list")
    public Result<PageResult<Document>> documentList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String docType,
            @RequestParam(required = false) String studentName) {
        return Result.success(documentService.findList(pageNum, pageSize, studentId, docType, studentName));
    }

    /** 删除文档 */
    @DeleteMapping("/document/{id}")
    public Result<?> deleteDocument(@PathVariable Long id) {
        documentService.delete(id);
        return Result.success("删除成功");
    }

    /** 按月统计提交数量 */
    @GetMapping("/document/count/month")
    public Result<List<Map<String, Object>>> countByMonth() {
        return Result.success(documentService.countByMonth());
    }

    /** 统计各类型文档数量 */
    @GetMapping("/document/count/docType")
    public Result<List<Map<String, Object>>> countByDocType() {
        return Result.success(documentService.countByDocType());
    }
}
