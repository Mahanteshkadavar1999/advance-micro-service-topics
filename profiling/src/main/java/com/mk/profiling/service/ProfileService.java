package com.mk.profiling.service;

import com.mk.profiling.dto.ProfileDto;
import com.mk.profiling.entity.Address;
import com.mk.profiling.entity.UserProfile;
import com.mk.profiling.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {

    private final UserProfileRepository profileRepository;

    @Transactional
    public ProfileDto.ProfileResponse createProfile(Long userId, String mobileNumber,
                                                    ProfileDto.CreateProfileRequest request) {
        if (profileRepository.existsByUserId(userId)) {
            throw new RuntimeException("Profile already exists for this user");
        }
        if (profileRepository.existsByPanNumber(request.getPanNumber())) {
            throw new RuntimeException("PAN number already registered with another account");
        }

        UserProfile profile = UserProfile.builder()
                .userId(userId)
                .mobileNumber(mobileNumber)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .panNumber(request.getPanNumber().toUpperCase())
                .annualIncome(request.getAnnualIncome())
                .employmentType(request.getEmploymentType())
                .employerName(request.getEmployerName())
                .status(UserProfile.ProfileStatus.COMPLETE)
                .build();

        Address address = buildAddress(request.getAddress(), profile);
        profile.setAddress(address);

        UserProfile saved = profileRepository.save(profile);
        log.info("Profile created for userId={}", userId);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public ProfileDto.ProfileResponse getProfile(Long userId) {
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found for userId: " + userId));
        return mapToResponse(profile);
    }

    @Transactional
    public ProfileDto.ProfileResponse updateProfile(Long userId, ProfileDto.UpdateProfileRequest request) {
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        if (request.getFirstName() != null) profile.setFirstName(request.getFirstName());
        if (request.getLastName() != null) profile.setLastName(request.getLastName());
        if (request.getEmail() != null) profile.setEmail(request.getEmail());
        if (request.getAnnualIncome() != null) profile.setAnnualIncome(request.getAnnualIncome());
        if (request.getEmploymentType() != null) profile.setEmploymentType(request.getEmploymentType());
        if (request.getEmployerName() != null) profile.setEmployerName(request.getEmployerName());

        if (request.getAddress() != null) {
            Address address = profile.getAddress();
            if (address == null) address = new Address();
            updateAddress(address, request.getAddress(), profile);
            profile.setAddress(address);
        }

        UserProfile updated = profileRepository.save(profile);
        return mapToResponse(updated);
    }

    @Transactional
    public void markPanVerified(Long userId) {
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
        profile.setPanVerified(true);
        profile.setStatus(UserProfile.ProfileStatus.VERIFIED);
        profileRepository.save(profile);
    }

    private Address buildAddress(ProfileDto.AddressRequest req, UserProfile profile) {
        return Address.builder()
                .userProfile(profile)
                .addressLine1(req.getAddressLine1())
                .addressLine2(req.getAddressLine2())
                .city(req.getCity())
                .state(req.getState())
                .pincode(req.getPincode())
                .addressType(req.getAddressType())
                .build();
    }

    private void updateAddress(Address address, ProfileDto.AddressRequest req, UserProfile profile) {
        if (req.getAddressLine1() != null) address.setAddressLine1(req.getAddressLine1());
        if (req.getAddressLine2() != null) address.setAddressLine2(req.getAddressLine2());
        if (req.getCity() != null) address.setCity(req.getCity());
        if (req.getState() != null) address.setState(req.getState());
        if (req.getPincode() != null) address.setPincode(req.getPincode());
        address.setUserProfile(profile);
    }

    private ProfileDto.ProfileResponse mapToResponse(UserProfile p) {
        ProfileDto.AddressResponse addressResp = null;
        if (p.getAddress() != null) {
            Address a = p.getAddress();
            addressResp = ProfileDto.AddressResponse.builder()
                    .id(a.getId())
                    .addressLine1(a.getAddressLine1())
                    .addressLine2(a.getAddressLine2())
                    .city(a.getCity())
                    .state(a.getState())
                    .pincode(a.getPincode())
                    .country(a.getCountry())
                    .addressType(a.getAddressType())
                    .build();
        }

        return ProfileDto.ProfileResponse.builder()
                .id(p.getId())
                .userId(p.getUserId())
                .mobileNumber(p.getMobileNumber())
                .firstName(p.getFirstName())
                .lastName(p.getLastName())
                .email(p.getEmail())
                .panNumber(p.getPanNumber())
                .annualIncome(p.getAnnualIncome())
                .employmentType(p.getEmploymentType())
                .employerName(p.getEmployerName())
                .address(addressResp)
                .status(p.getStatus())
                .panVerified(p.isPanVerified())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
