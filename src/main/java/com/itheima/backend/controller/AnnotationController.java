package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.entity.UserBookAnnotation;
import com.itheima.backend.service.AnnotationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/annotations")
@CrossOrigin
public class AnnotationController {

    @Autowired
    private AnnotationService annotationService;

    // 1. 获取某本书的标注
    @GetMapping
    public Result<List<UserBookAnnotation>> list(@RequestParam Long bookId,
                                                 @RequestAttribute("userId") Long userId) {
        List<UserBookAnnotation> list = annotationService.getList(userId, bookId);
        return Result.success(list);
    }

    // 2. 新增或修改标注
    @PostMapping
    public Result<Void> save(@RequestBody UserBookAnnotation annotation,
                             @RequestAttribute("userId") Long userId) {
        annotationService.save(userId, annotation);
        return Result.success();
    }

    // 3. 删除标注
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id,
                               @RequestAttribute("userId") Long userId) {
        annotationService.delete(userId, id);
        return Result.success();
    }
}