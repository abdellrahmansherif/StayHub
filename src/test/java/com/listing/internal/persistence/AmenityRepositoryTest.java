package com.listing.internal.persistence;

import com.listing.internal.domain.Amenity;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
@DataJpaTest
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
class AmenityRepositoryTest {
    @Autowired
    private AmenityRepository amenityRepository;

    @Test
    public void AmenityRepository_SaveAll_ReturnSavedAmenity(){
        Amenity amenity = Amenity.builder().icon("aa").name("TestAmenity").build();
        Amenity SavedAmenity = amenityRepository.save(amenity);
        Assertions.assertNotNull(SavedAmenity);
        Assertions.assertTrue(SavedAmenity.getId() > 0);
    }

}