package com.dmart.dmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.dmart.dmart.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Integer> {
}
