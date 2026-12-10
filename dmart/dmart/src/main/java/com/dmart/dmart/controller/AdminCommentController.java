package com.dmart.dmart.controller;

import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.dmart.dmart.entity.Comment;
import com.dmart.dmart.repository.CommentRepository;

@RestController
@RequestMapping("/api/admin/comments")
public class AdminCommentController {
    private final CommentRepository comments;

    public AdminCommentController(CommentRepository comments) {
        this.comments = comments;
    }

    @GetMapping
    public List<Comment> list() {
        return comments.findAll();
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        comments.deleteById(id);
    }
}
