package com.plotwise.service;

import com.plotwise.dto.*;
import com.plotwise.exception.DuplicateResourceException;
import com.plotwise.exception.ResourceNotFoundException;
import com.plotwise.model.Architect;
import com.plotwise.model.PortfolioItem;
import com.plotwise.model.User;
import com.plotwise.model.VerificationStatus;
import com.plotwise.repository.ArchitectRepository;
import com.plotwise.repository.PortfolioItemRepository;
import com.plotwise.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ArchitectService {

    private final UserRepository userRepository;
    private final ArchitectRepository architectRepository;
    private final PortfolioItemRepository portfolioItemRepository;
    private final PasswordEncoder passwordEncoder;

    public ArchitectService(
            UserRepository userRepository,
            ArchitectRepository architectRepository,
            PortfolioItemRepository portfolioItemRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.architectRepository = architectRepository;
        this.portfolioItemRepository = portfolioItemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String registerArchitect(ArchitectRegisterRequest request) {
        String email = UserService.normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already registered");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone().trim());
        user.setRole("ARCHITECT");

        User savedUser = userRepository.save(user);

        Architect architect = new Architect();
        architect.setUser(savedUser);
        architect.setExperienceYears(request.getExperienceYears());
        architect.setSpecialization(request.getSpecialization().trim());
        architect.setQualification(request.getQualification().trim());
        architect.setPortfolioUrl(request.getPortfolioUrl());
        architect.setBio(request.getBio());
        architect.setLicenseNumber(request.getLicenseNumber());
        architect.setCity(request.getCity());
        architect.setConsultationFee(request.getConsultationFee());
        architect.setVerificationStatus(VerificationStatus.PENDING);

        architectRepository.save(architect);

        return "Architect registered successfully. Verification pending.";
    }

    public Architect getArchitectByEmail(String email) {
        return architectRepository.findByUserEmail(UserService.normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("Architect profile not found"));
    }

    public Architect getArchitectById(Long architectId) {
        return architectRepository.findById(architectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Architect not found with id: " + architectId
                ));
    }

    @Transactional(readOnly = true)
    public ArchitectProfileResponse getMyProfile(String email) {
        Architect architect = getArchitectByEmail(email);
        return toProfileResponse(architect);
    }

    @Transactional
    public ArchitectProfileResponse updateMyProfile(
            String email,
            ArchitectProfileUpdateRequest request) {

        Architect architect = getArchitectByEmail(email);
        User user = architect.getUser();

        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone().trim());
        userRepository.save(user);

        architect.setExperienceYears(request.getExperienceYears());
        architect.setSpecialization(request.getSpecialization().trim());
        architect.setQualification(request.getQualification().trim());
        architect.setPortfolioUrl(request.getPortfolioUrl());
        architect.setBio(request.getBio());
        architect.setLicenseNumber(request.getLicenseNumber());
        architect.setCity(request.getCity());
        architect.setConsultationFee(request.getConsultationFee());

        Architect saved = architectRepository.save(architect);
        return toProfileResponse(saved);
    }

    @Transactional
    public PortfolioItemResponse addPortfolioItem(String email, PortfolioItemRequest request) {
        Architect architect = getArchitectByEmail(email);

        PortfolioItem item = new PortfolioItem();
        item.setArchitect(architect);
        applyPortfolioFields(item, request);

        PortfolioItem saved = portfolioItemRepository.save(item);
        return PortfolioItemResponse.fromEntity(saved);
    }

    @Transactional
    public PortfolioItemResponse updatePortfolioItem(
            String email,
            Long itemId,
            PortfolioItemRequest request) {

        Architect architect = getArchitectByEmail(email);
        PortfolioItem item = portfolioItemRepository
                .findByIdAndArchitectId(itemId, architect.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Portfolio item not found with id: " + itemId
                ));

        applyPortfolioFields(item, request);
        PortfolioItem saved = portfolioItemRepository.save(item);
        return PortfolioItemResponse.fromEntity(saved);
    }

    @Transactional
    public void deletePortfolioItem(String email, Long itemId) {
        Architect architect = getArchitectByEmail(email);
        PortfolioItem item = portfolioItemRepository
                .findByIdAndArchitectId(itemId, architect.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Portfolio item not found with id: " + itemId
                ));

        portfolioItemRepository.delete(item);
    }

    @Transactional(readOnly = true)
    public List<ArchitectProfileResponse> discoverArchitects(
            VerificationStatus status,
            String specialization,
            Integer minExperience) {

        VerificationStatus targetStatus = status != null ? status : VerificationStatus.APPROVED;
        List<Architect> architects = architectRepository
                .findByVerificationStatusOrderByCreatedAtDesc(targetStatus);

        return architects.stream()
                .filter(a -> a.getUser().isActive())
                .filter(a -> specialization == null || specialization.isBlank()
                        || (a.getSpecialization() != null
                        && a.getSpecialization().toLowerCase().contains(specialization.trim().toLowerCase())))
                .filter(a -> minExperience == null || a.getExperienceYears() >= minExperience)
                .map(this::toProfileResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ArchitectProfileResponse getArchitectPublicProfile(Long architectId) {
        Architect architect = getArchitectById(architectId);
        return toProfileResponse(architect);
    }

    public ArchitectProfileResponse toProfileResponse(Architect architect) {
        List<PortfolioItemResponse> items = portfolioItemRepository
                .findByArchitectIdOrderByCreatedAtDesc(architect.getId())
                .stream()
                .map(PortfolioItemResponse::fromEntity)
                .toList();

        return ArchitectProfileResponse.fromEntity(architect, items);
    }

    private void applyPortfolioFields(PortfolioItem item, PortfolioItemRequest request) {
        item.setTitle(request.getTitle().trim());
        item.setDescription(request.getDescription());
        item.setArchitecturalStyle(request.getArchitecturalStyle());
        item.setProjectLocation(request.getProjectLocation());
        item.setProjectUrl(request.getProjectUrl());
        item.setImageUrl(request.getImageUrl());
        item.setCompletionYear(request.getCompletionYear());
    }
}
