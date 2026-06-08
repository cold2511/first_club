package com.firstclub.membership.service;

import com.firstclub.membership.config.MembershipProperties;
import com.firstclub.membership.domain.entity.UserEntity;
import com.firstclub.membership.domain.enums.TierCode;
import com.firstclub.membership.domain.repository.UserRepository;
import com.firstclub.membership.dto.request.CreateUserRequest;
import com.firstclub.membership.dto.response.PlanResponse;
import com.firstclub.membership.dto.response.TierResponse;
import com.firstclub.membership.dto.response.UserResponse;
import com.firstclub.membership.exception.MembershipException;
import com.firstclub.membership.mapper.MembershipMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class CatalogService {

    private final MembershipProperties properties;
    private final UserRepository userRepository;
    private final MembershipMapper mapper;

    public CatalogService(
            MembershipProperties properties,
            UserRepository userRepository,
            MembershipMapper mapper) {
        this.properties = properties;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    public List<PlanResponse> getPlans() {
        return properties.getPlans().stream()
                .map(mapper::toPlanResponse)
                .toList();
    }

    public List<TierResponse> getTiers() {
        return properties.getTiers().stream()
                .sorted(Comparator.comparing(MembershipProperties.TierConfig::getRank))
                .map(mapper::toTierResponse)
                .toList();
    }

    public MembershipProperties.PlanConfig getPlanConfig(com.firstclub.membership.domain.enums.PlanCode planCode) {
        return properties.getPlans().stream()
                .filter(p -> p.getCode() == planCode)
                .findFirst()
                .orElseThrow(() -> new MembershipException("INVALID_PLAN", "Plan not found: " + planCode));
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByExternalId(request.externalId())) {
            throw new MembershipException("USER_EXISTS", "User already exists: " + request.externalId());
        }
        UserEntity user = new UserEntity(request.externalId(), request.name(), request.cohort());
        return mapper.toUserResponse(userRepository.save(user));
    }

    public UserEntity requireUser(String externalId) {
        return userRepository.findByExternalId(externalId)
                .orElseThrow(() -> new MembershipException("USER_NOT_FOUND", "User not found: " + externalId));
    }
}
