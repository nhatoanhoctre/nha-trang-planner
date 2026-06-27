package com.example.nhatrangplanner.repository;

import com.example.nhatrangplanner.entity.SpecialtyDish;
import com.example.nhatrangplanner.enums.DishCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpecialtyDishRepository extends JpaRepository<SpecialtyDish, Long> {

    /**
     * Chỉ join-fetch quan hệ ManyToOne recommendedPlace.
     * Không fetch đồng thời recommendedPlace.tags và recommendedPlace.images vì cả hai
     * đều là List (Hibernate bag), có thể làm Hibernate 6 không tạo được fetch plan.
     * Các collection của Place sẽ được batch-load trong transaction nhờ
     * hibernate.default_batch_fetch_size.
     */
    @Query("""
            select dish
            from SpecialtyDish dish
            left join fetch dish.recommendedPlace
            order by dish.displayOrder asc, dish.name asc
            """)
    List<SpecialtyDish> findAllByOrderByDisplayOrderAscNameAsc();

    @Query("""
            select dish
            from SpecialtyDish dish
            left join fetch dish.recommendedPlace
            where dish.category = :category
            order by dish.displayOrder asc, dish.name asc
            """)
    List<SpecialtyDish> findByCategoryOrderByDisplayOrderAscNameAsc(
            @Param("category") DishCategory category);
}
