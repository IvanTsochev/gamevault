package bg.tusofia.gamevault.service;

import bg.tusofia.gamevault.dto.ProfileRequest;
import bg.tusofia.gamevault.dto.ProfileResponse;
import bg.tusofia.gamevault.entity.User;
import bg.tusofia.gamevault.entity.UserProfile;
import bg.tusofia.gamevault.exception.ConflictException;
import bg.tusofia.gamevault.exception.ResourceNotFoundException;
import bg.tusofia.gamevault.repository.UserProfileRepository;
import bg.tusofia.gamevault.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * CRUD for the 1:1 user profile. Anyone logged in can view a profile;
 * only the owner or an admin can change it.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ProfileService {

    private final UserService userService;
    private final UserProfileRepository profileRepository;

    @Transactional(readOnly = true)
    public ProfileResponse get(Long userId) {
        userService.getUser(userId);
        return profileRepository.findByUserId(userId)
                .map(ProfileResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("User " + userId + " has no profile yet"));
    }

    public ProfileResponse create(Long userId, ProfileRequest request, AuthUser caller) {
        caller.requireSelfOrAdmin(userId);
        User user = userService.getUser(userId);
        if (profileRepository.existsByUserId(userId)) {
            throw new ConflictException("User " + userId + " already has a profile - use PUT to update it");
        }
        UserProfile profile = new UserProfile();
        profile.setUser(user);
        apply(profile, request);
        user.setProfile(profile);
        return ProfileResponse.from(profileRepository.save(profile));
    }

    public ProfileResponse update(Long userId, ProfileRequest request, AuthUser caller) {
        caller.requireSelfOrAdmin(userId);
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User " + userId + " has no profile yet"));
        apply(profile, request);
        return ProfileResponse.from(profile);
    }

    public void delete(Long userId, AuthUser caller) {
        caller.requireSelfOrAdmin(userId);
        User user = userService.getUser(userId);
        if (user.getProfile() == null) {
            throw new ResourceNotFoundException("User " + userId + " has no profile yet");
        }
        user.setProfile(null); // orphanRemoval deletes the row
    }

    private static void apply(UserProfile profile, ProfileRequest request) {
        profile.setBio(request.bio());
        profile.setAvatarUrl(request.avatarUrl());
        profile.setCountry(request.country());
        profile.setBirthDate(request.birthDate());
    }
}
