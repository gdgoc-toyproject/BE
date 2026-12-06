
package com.gdgoc.project.repository;

import com.gdgoc.project.entity.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecommendationRepository
        extends JpaRepository<Recommendation, Long> {

}
