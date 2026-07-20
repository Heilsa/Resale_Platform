package com.skypro.repository;

import com.skypro.model.Ad;
import com.skypro.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByAdOrderByCreatedAtDesc(Ad ad);

    void deleteAllByAd(Ad ad);
}