package com.propertymanagement.repository;

import com.propertymanagement.entity.Property;
import com.propertymanagement.entity.PropertyType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    List<Property> findByAgentId(Long agentId);

    Page<Property> findByAvailableTrue(Pageable pageable);

    @Query("SELECT p FROM Property p WHERE " +
            "p.available = true AND " +
            "(:city IS NULL OR LOWER(p.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
            "(:propertyType IS NULL OR p.propertyType = :propertyType) AND " +
            "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
            "(:bhk IS NULL OR p.bhk = :bhk) " +
            "ORDER BY p.createdAt DESC")
    Page<Property> searchProperties(
            @Param("city") String city,
            @Param("propertyType") PropertyType propertyType,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("bhk") Integer bhk,
            Pageable pageable
    );

    List<Property> findByBhkAndPropertyType(Integer bhk, PropertyType propertyType);

    List<Property> findByCityAndAvailableTrue(String city);
}
