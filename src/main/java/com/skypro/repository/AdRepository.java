package com.skypro.repository;

import com.skypro.model.Ad;
import com.skypro.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Репозиторий для работы с сущностью {@link Ad}.
 * <p>
 * Предоставляет методы для поиска объявлений по автору.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Repository
public interface AdRepository extends JpaRepository<Ad, Long> {

    /**
     * Находит все объявления, созданные указанным пользователем.
     *
     * @param author автор объявлений
     * @return список объявлений пользователя
     */
    List<Ad> findByAuthor(User author);
}