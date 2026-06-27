package com.example.nhatrangplanner;

import com.example.nhatrangplanner.entity.*;
import com.example.nhatrangplanner.enums.DishCategory;
import com.example.nhatrangplanner.enums.PlaceType;
import com.example.nhatrangplanner.enums.ScheduleBlockType;
import com.example.nhatrangplanner.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class NhaTrangPlannerIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired TripRepository tripRepository;
    @Autowired TripDayRepository tripDayRepository;
    @Autowired PlaceRepository placeRepository;
    @Autowired ScheduleBlockRepository scheduleBlockRepository;
    @Autowired SpecialtyDishRepository specialtyDishRepository;
    @Autowired PlaceTagRepository placeTagRepository;
    @Autowired PlaceImageRepository placeImageRepository;

    private Place place;
    private Trip trip;

    @BeforeEach
    void seed() {
        specialtyDishRepository.deleteAll();
        scheduleBlockRepository.deleteAll();
        tripDayRepository.deleteAll();
        tripRepository.deleteAll();
        placeRepository.deleteAll();

        place = new Place();
        place.setName("Hòn Tằm");
        place.setSlug("hon-tam-test");
        place.setPlaceType(PlaceType.ISLAND);
        place.setAddress("Vịnh Nha Trang");
        place.setShortDescription("Điểm đến thử nghiệm");
        place = placeRepository.save(place);

        PlaceTag tag = new PlaceTag();
        tag.setPlace(place);
        tag.setTagName("Món bánh");
        placeTagRepository.save(tag);
        place.getTags().add(tag);

        PlaceImage image = new PlaceImage();
        image.setPlace(place);
        image.setImageUrl("/images/placeholders/place-default.svg");
        image.setThumbnailUrl("/images/placeholders/place-default.svg");
        image.setSource("LOCAL");
        image.setAltText("Ảnh thử nghiệm Hòn Tằm");
        image.setDisplayOrder(1);
        image.setCover(true);
        placeImageRepository.save(image);
        place.getImages().add(image);

        SpecialtyDish dish = new SpecialtyDish();
        dish.setSlug("banh-can-test");
        dish.setName("Bánh căn thử nghiệm");
        dish.setCategory(DishCategory.SAVORY_CAKE);
        dish.setShortDescription("Món bánh dùng để kiểm tra fetch địa điểm đề xuất");
        dish.setTypicalPrice(new BigDecimal("50000"));
        dish.setPriceUnit("/người");
        dish.setRecommendedPlace(place);
        dish.setDisplayOrder(1);
        specialtyDishRepository.save(dish);

        trip = new Trip();
        trip.setTitle("Nha Trang 3 ngày 2 đêm");
        trip.setSlug("nha-trang-3-ngay-2-dem");
        trip.setDescription("Lịch trình tích hợp");
        trip.setStartDate(LocalDate.of(2026, 6, 29));
        trip.setEndDate(LocalDate.of(2026, 7, 1));
        trip.setArrivalTime(LocalTime.NOON);
        trip.setDepartureTime(LocalTime.NOON);
        trip = tripRepository.save(trip);

        TripDay day = new TripDay();
        day.setTrip(trip);
        day.setDayNumber(1);
        day.setTravelDate(LocalDate.of(2026, 6, 29));
        day.setTitle("Ngày 1");
        day.setSummary("Ngày đầu");
        day = tripDayRepository.save(day);

        ScheduleBlock block = new ScheduleBlock();
        block.setTripDay(day);
        block.setBlockType(ScheduleBlockType.ACTIVITY);
        block.setTitle("Tham quan Hòn Tằm");
        block.setStartTime(LocalTime.of(9, 0));
        block.setEndTime(LocalTime.of(10, 0));
        block.setPrimaryPlace(place);
        block.setDisplayOrder(1);
        scheduleBlockRepository.save(block);
    }

    @Test
    void homeReturns200() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"));
    }

    @Test
    void placeApiReturnsData() throws Exception {
        mockMvc.perform(get("/api/places/{id}", place.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.name", is("Hòn Tằm")));
    }

    @Test
    void missingPlaceReturns404() throws Exception {
        mockMvc.perform(get("/api/places/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)));
    }

    @Test
    void getsTripDay() throws Exception {
        mockMvc.perform(get("/api/trips/{id}/days/1", trip.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.dayNumber", is(1)))
                .andExpect(jsonPath("$.data.scheduleBlocks[0].title", is("Tham quan Hòn Tằm")));
    }
    @Test
    void localFoodPageReturns200() throws Exception {
        mockMvc.perform(get("/am-thuc-dia-phuong"))
                .andExpect(status().isOk())
                .andExpect(view().name("local-food"));
    }

    @Test
    void specialtyDishApiReturnsList() throws Exception {
        mockMvc.perform(get("/api/specialty-dishes").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name", is("Bánh căn thử nghiệm")))
                .andExpect(jsonPath("$.data[0].recommendedPlace.name", is("Hòn Tằm")))
                .andExpect(jsonPath("$.data[0].recommendedPlace.tags[0]", is("Món bánh")));
    }

}
