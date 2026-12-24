package edu.sst.independentmakersmarketplace.repository;

import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SellerProfileRepository extends JpaRepository<SellerProfile, Long> {

    @Query("SELECT s FROM SellerProfile s WHERE LOWER(s.contactEmail) = LOWER(:email)")
    Optional<SellerProfile> findByEmailIgnoreCase(@Param("email") String email);

    @Query("SELECT DISTINCT s FROM SellerProfile s JOIN s.makerCategories c WHERE LOWER(c) = LOWER(:tag)")
    List<SellerProfile> findDistinctByTag(@Param("tag") String tag);
}
