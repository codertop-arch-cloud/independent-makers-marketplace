package edu.sst.independentmakersmarketplace.repository;

import edu.sst.independentmakersmarketplace.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT DISTINCT p FROM Product p JOIN p.categoryTags t WHERE LOWER(t) = LOWER(:tag)")
    List<Product> findDistinctByTag(@Param("tag") String tag);

    @Query("SELECT p FROM Product p WHERE p.seller.id = :ownerId")
    List<Product> findByOwner_Id(@Param("ownerId") Long ownerId);
}
