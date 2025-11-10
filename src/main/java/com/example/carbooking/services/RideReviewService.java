package com.example.carbooking.services;

import com.example.carbooking.dto.RideReviewCreateDTO;
import com.example.carbooking.dto.RideReviewDTO;
import com.example.carbooking.models.RideReview;
import com.example.carbooking.models.User;
import com.example.carbooking.repositories.UserRepository;
import com.example.carbooking.repositories.jpa.JpaRideReviewRepository;
import com.example.carbooking.repositories.jpa.JpaUserRepository;
import com.example.carbooking.specifications.RideReviewSpecificationBuilder;
import com.example.carbooking.util.exceptions.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.example.carbooking.util.constants.ErrorMessages.USER_NOT_FOUND_BY_ID;

@Service
@Transactional
public class RideReviewService {
    private final JpaRideReviewRepository jpaRideReviewRepository;
    private final JpaUserRepository jpaUserRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public RideReviewService(JpaRideReviewRepository jpaRideReviewRepository, UserRepository userRepository, JpaUserRepository jpaUserRepository, ModelMapper modelMapper) {
        this.jpaRideReviewRepository = jpaRideReviewRepository;
        this.jpaUserRepository = jpaUserRepository;
        this.modelMapper = modelMapper;
    }

    public RideReviewDTO createReview(RideReviewCreateDTO reviewDTO){
        User reviewer = jpaUserRepository.findById(reviewDTO.getReviewerId())
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND_BY_ID, reviewDTO.getReviewerId())));
        User reviewee = jpaUserRepository.findById(reviewDTO.getRevieweeId())
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND_BY_ID, reviewDTO.getRevieweeId())));

        RideReview rideReview = new RideReview(reviewer, reviewee, reviewDTO.getRating(), reviewDTO.getComment());

        RideReview createdReview = jpaRideReviewRepository.save(rideReview);
        return getRideReviewDTO(createdReview);
    }

    @Transactional(readOnly = true)
    public Page<RideReviewDTO> getReviewsForReviewee(int revieweeId, Float minRating, Float maxRating, Pageable pageable){

        Specification<RideReview> spec = new RideReviewSpecificationBuilder()
                .apply(RideReviewSpecificationBuilder::withRevieweeId, revieweeId)
                .apply(RideReviewSpecificationBuilder::withRatingGreaterThan, minRating)
                .apply(RideReviewSpecificationBuilder::withRatingLessThan, maxRating)
                .build();

        return jpaRideReviewRepository.findAll(spec, pageable).map(this::getRideReviewDTO);
    }

    private RideReviewDTO getRideReviewDTO(RideReview review) {
        RideReviewDTO rideReviewDTO = modelMapper.map(review, RideReviewDTO.class);
        rideReviewDTO.setReviewerFirstName(review.getReviewer().getFirstName());
        rideReviewDTO.setReviewerLastName(review.getReviewer().getLastName());
        return rideReviewDTO;
    }
}
