package com.zosh.service;

import com.zosh.modal.Review;
import com.zosh.payload.dto.SalonDTO;
import com.zosh.payload.dto.UserDTO;
import com.zosh.payload.request.CreateReviewRequest;
import com.zosh.repository.ReviewRepository;
import com.zosh.service.impl.ReviewServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    @Test
    void createReview_savesReviewWithCorrectFields() {
        CreateReviewRequest request = new CreateReviewRequest();
        request.setReviewText("Great haircut!");
        request.setReviewRating(5);

        UserDTO user = new UserDTO();
        user.setId(10L);

        SalonDTO salon = new SalonDTO();
        salon.setId(20L);

        when(reviewRepository.save(any(Review.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Review result = reviewService.createReview(request, user, salon);

        assertEquals("Great haircut!", result.getReviewText());
        assertEquals(10L, result.getUserId());
        assertEquals(20L, result.getSalonId());
    }

    @Test
    void updateReview_allowsOwnerToUpdate_withLargeUserId() throws Exception {
        Long largeUserId = 4501L;

        Review existingReview = new Review();
        existingReview.setId(1L);
        existingReview.setUserId(largeUserId);
        existingReview.setReviewText("Old text");
        existingReview.setRating(3);

        when(reviewRepository.findById(1L)).thenReturn(Optional.of(existingReview));
        when(reviewRepository.save(any(Review.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Review result = reviewService.updateReview(
                1L, "Updated text", 4, Long.valueOf(4501)
        );

        assertEquals("Updated text", result.getReviewText());
    }
}