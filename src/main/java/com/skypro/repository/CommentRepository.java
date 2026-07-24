package com.skypro.repository;

import com.skypro.model.Ad;
import com.skypro.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Репозиторий для работы с сущностью {@link Comment}.
 * <p>
 * Предоставляет методы для поиска комментариев по объявлению
 * с сортировкой по дате создания.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    /**
     * Находит все комментарии к объявлению, отсортированные по дате создания (от новых к старым).
     *
     * @param ad объявление
     * @return список комментариев
     */
    List<Comment> findByAdOrderByCreatedAtDesc(Ad ad);

    /**
     * Удаляет все комментарии к указанному объявлению.
     *
     * @param ad объявление
     */
    void deleteAllByAd(Ad ad);
}