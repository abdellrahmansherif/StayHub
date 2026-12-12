package com.location.internal.application;

import com.location.internal.domain.Area;
import com.location.internal.domain.Governorate;
import com.location.internal.exception.AreaNotFoundException;
import com.location.internal.persistence.AreaRepository;
import com.location.internal.web.dto.AreaDetails;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocationFacadeImplTest {

    @Mock
    private AreaRepository areaRepository;

    @InjectMocks
    private LocationFacadeImpl locationFacade;

    @Nested
    @DisplayName("existsByAreaId()")
    class ExistsByAreaId {

        @Test
        @DisplayName("returns true when area exists")
        void returnsTrueWhenExists() {
            when(areaRepository.existsById(10L)).thenReturn(true);

            assertThat(locationFacade.existsByAreaId(10L)).isTrue();
        }

        @Test
        @DisplayName("returns false when area does not exist")
        void returnsFalseWhenMissing() {
            when(areaRepository.existsById(999L)).thenReturn(false);

            assertThat(locationFacade.existsByAreaId(999L)).isFalse();
        }
    }

    @Nested
    @DisplayName("getAreaDetails()")
    class GetAreaDetails {

        @Test
        @DisplayName("returns area and governorate details when found")
        void returnsDetails() {
            Governorate cairo = Governorate.builder().id(1L).name("Cairo").build();
            Area maadi = Area.builder().id(10L).name("Maadi").governorate(cairo).build();
            when(areaRepository.findById(10L)).thenReturn(Optional.of(maadi));

            AreaDetails details = locationFacade.getAreaDetails(10L);

            assertThat(details).isEqualTo(new AreaDetails(10L, "Maadi", 1L, "Cairo"));
        }

        @Test
        @DisplayName("throws AreaNotFoundException when area not found")
        void throwsWhenNotFound() {
            when(areaRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> locationFacade.getAreaDetails(999L))
                    .isInstanceOf(AreaNotFoundException.class);
        }
    }
}
