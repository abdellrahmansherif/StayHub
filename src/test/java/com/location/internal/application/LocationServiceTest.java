package com.location.internal.application;

import com.location.internal.domain.Area;
import com.location.internal.domain.Governorate;
import com.location.internal.exception.AreaNotFoundException;
import com.location.internal.exception.GovernorateNotFoundException;
import com.location.internal.persistence.AreaRepository;
import com.location.internal.persistence.GovernorateRepository;
import com.location.internal.web.dto.AreaResponse;
import com.location.internal.web.dto.GovernorateResponse;
import com.location.internal.web.dto.GovernorateWithAreasResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocationServiceTest {

    @Mock
    private GovernorateRepository governorateRepository;

    @Mock
    private AreaRepository areaRepository;

    @InjectMocks
    private LocationService locationService;

    private static Governorate governorate(Long id, String name) {
        return Governorate.builder().id(id).name(name).build();
    }

    private static Area area(Long id, String name, Governorate governorate) {
        return Area.builder().id(id).name(name).governorate(governorate).build();
    }

    @Nested
    @DisplayName("getGovernorates()")
    class GetGovernorates {

        @Test
        @DisplayName("returns mapped list of governorates")
        void returnsGovernorates() {
            when(governorateRepository.findAll()).thenReturn(List.of(
                    governorate(1L, "Cairo"),
                    governorate(2L, "Giza")
            ));

            List<GovernorateResponse> result = locationService.getGovernorates();

            assertThat(result).containsExactly(
                    new GovernorateResponse(1L, "Cairo"),
                    new GovernorateResponse(2L, "Giza")
            );
        }

        @Test
        @DisplayName("returns empty list when no governorates exist")
        void returnsEmptyList() {
            when(governorateRepository.findAll()).thenReturn(List.of());

            List<GovernorateResponse> result = locationService.getGovernorates();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getGovernorate()")
    class GetGovernorate {

        @Test
        @DisplayName("returns governorate when found")
        void returnsGovernorate() {
            when(governorateRepository.findById(1L))
                    .thenReturn(Optional.of(governorate(1L, "Cairo")));

            GovernorateResponse result = locationService.getGovernorate(1L);

            assertThat(result).isEqualTo(new GovernorateResponse(1L, "Cairo"));
        }

        @Test
        @DisplayName("throws GovernorateNotFoundException when not found")
        void throwsWhenNotFound() {
            when(governorateRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> locationService.getGovernorate(99L))
                    .isInstanceOf(GovernorateNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getArea()")
    class GetArea {

        @Test
        @DisplayName("returns area when found")
        void returnsArea() {
            Governorate cairo = governorate(1L, "Cairo");
            when(areaRepository.findById(10L))
                    .thenReturn(Optional.of(area(10L, "Maadi", cairo)));

            AreaResponse result = locationService.getArea(10L);

            assertThat(result).isEqualTo(new AreaResponse(10L, "Maadi"));
        }

        @Test
        @DisplayName("throws AreaNotFoundException when not found")
        void throwsWhenNotFound() {
            when(areaRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> locationService.getArea(999L))
                    .isInstanceOf(AreaNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getGovernorateWithAreas()")
    class GetGovernorateWithAreas {

        @Test
        @DisplayName("returns governorate with its areas")
        void returnsGovernorateWithAreas() {
            Governorate cairo = governorate(1L, "Cairo");
            when(governorateRepository.findById(1L)).thenReturn(Optional.of(cairo));
            when(areaRepository.findAllByGovernorate_Id(1L)).thenReturn(List.of(
                    area(10L, "Maadi", cairo),
                    area(11L, "Zamalek", cairo)
            ));

            GovernorateWithAreasResponse result = locationService.getGovernorateWithAreas(1L);

            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.name()).isEqualTo("Cairo");
            assertThat(result.areas()).containsExactly(
                    new AreaResponse(10L, "Maadi"),
                    new AreaResponse(11L, "Zamalek")
            );
        }

        @Test
        @DisplayName("returns governorate with empty areas list when none exist")
        void returnsEmptyAreas() {
            Governorate cairo = governorate(1L, "Cairo");
            when(governorateRepository.findById(1L)).thenReturn(Optional.of(cairo));
            when(areaRepository.findAllByGovernorate_Id(1L)).thenReturn(List.of());

            GovernorateWithAreasResponse result = locationService.getGovernorateWithAreas(1L);

            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.name()).isEqualTo("Cairo");
            assertThat(result.areas()).isEmpty();
        }

        @Test
        @DisplayName("throws GovernorateNotFoundException when governorate not found")
        void throwsWhenGovernorateNotFound() {
            when(governorateRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> locationService.getGovernorateWithAreas(99L))
                    .isInstanceOf(GovernorateNotFoundException.class);

            verifyNoInteractions(areaRepository);
        }
    }
}
