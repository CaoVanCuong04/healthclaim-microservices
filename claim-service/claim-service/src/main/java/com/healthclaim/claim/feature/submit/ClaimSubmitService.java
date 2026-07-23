package com.healthclaim.claim.feature.submit;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.healthclaim.claim.client.PolicyServiceClient;
import com.healthclaim.claim.client.dto.PolicySearchResponse;
import com.healthclaim.claim.feature.submit.FraudCheckService.FraudCheckResult;
import com.healthclaim.claim.feature.submit.dto.AttachmentInfo;
import com.healthclaim.claim.feature.submit.dto.CreateClaimRequest;
import com.healthclaim.claim.feature.submit.dto.CreateClaimResponse;
import com.healthclaim.claim.feature.upload.UploadService;
import com.healthclaim.claim.feature.upload.dto.UploadResponse;
import com.healthclaim.claim.shared.entity.Claim;
import com.healthclaim.claim.shared.entity.ClaimAttachment;
import com.healthclaim.claim.shared.entity.ClaimHistory;
import com.healthclaim.claim.shared.enums.ClaimStatus;
import com.healthclaim.claim.shared.exception.InvalidFileException;
import com.healthclaim.claim.shared.exception.PolicyServiceException;
import com.healthclaim.claim.shared.repository.ClaimAttachmentRepository;
import com.healthclaim.claim.shared.repository.ClaimHistoryRepository;
import com.healthclaim.claim.shared.repository.ClaimRepository;

@Service
public class ClaimSubmitService {

    private static final int MAX_FILE_COUNT = 10;

    private final PolicyServiceClient policyServiceClient;
    private final ClaimRepository claimRepository;
    private final ClaimHistoryRepository claimHistoryRepository;
    private final ClaimAttachmentRepository claimAttachmentRepository;
    private final UploadService uploadService;
    private final FraudCheckService fraudCheckService;

    public ClaimSubmitService(PolicyServiceClient policyServiceClient,
                              ClaimRepository claimRepository,
                              ClaimHistoryRepository claimHistoryRepository,
                              ClaimAttachmentRepository claimAttachmentRepository,
                              UploadService uploadService,
                              FraudCheckService fraudCheckService) {
        this.policyServiceClient = policyServiceClient;
        this.claimRepository = claimRepository;
        this.claimHistoryRepository = claimHistoryRepository;
        this.claimAttachmentRepository = claimAttachmentRepository;
        this.uploadService = uploadService;
        this.fraudCheckService = fraudCheckService;
    }

    @Transactional
    public CreateClaimResponse submit(CreateClaimRequest request, List<MultipartFile> files) {
        // 1. Gọi PolicyServiceClient lấy thông tin HĐ
        PolicySearchResponse policy = policyServiceClient.searchPolicy(request.getQ(), request.getIncidentDate());

        // 2. Validate HĐ còn hiệu lực tại ngày xảy ra sự cố
        if (policy == null) {
            throw new PolicyServiceException("Không tìm thấy hợp đồng phù hợp", HttpStatus.NOT_FOUND);
        }
        if (!policy.isValidAtIncidentDate()) {
            throw new PolicyServiceException("Hợp đồng không còn hiệu lực tại ngày sự cố", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        // 2b. Cảnh báo gian lận (chỉ gắn cờ, không chặn tạo claim)
        FraudCheckResult fraudCheckResult = fraudCheckService.check(policy.getCccd(), policy.getStartDate(),
                request.getIncidentDate());

        // 3. Validate TOÀN BỘ file đính kèm trước khi upload bất kỳ file nào lên Cloudinary
        if (files != null && files.size() > MAX_FILE_COUNT) {
            throw new InvalidFileException("Chỉ được đính kèm tối đa " + MAX_FILE_COUNT + " file");
        }
        if (files != null) {
            files.forEach(uploadService::validateFile);
        }

        // 4. Chỉ sau khi toàn bộ file đã pass validate mới bắt đầu upload lên Cloudinary
        List<UploadResponse> uploadedFiles = files != null
                ? files.stream().map(uploadService::uploadFile).toList()
                : List.of();

        LocalDateTime now = LocalDateTime.now();

        // 5. Lưu claim với status = SUBMITTED (claim_code tạm thời vì cột NOT NULL, sẽ cập nhật lại sau khi có ID)
        String tempClaimCode = "TEMP_" + System.nanoTime();
        Claim claim = Claim.builder()
                .claimCode(tempClaimCode)
                .policyNumber(policy.getPolicyNumber())
                .cccd(policy.getCccd())
                .customerName(policy.getInsuredCustomer().getName())
                .customerEmail(policy.getInsuredCustomer().getEmail())
                .customerPhone(policy.getInsuredCustomer().getPhone())
                .hospitalizedDay(request.getHospitalizedDay())
                .hospitalDischargeDate(request.getHospitalDischargeDate())
                .claimType(request.getClaimType())
                .hospitalCode(request.getHospitalCode())
                .hospitalName(request.getHospitalName())
                .incidentDate(request.getIncidentDate())
                .submittedDate(now)
                .requestedAmount(request.getRequestedAmount())
                .description(request.getDescription())
                .status(ClaimStatus.SUBMITTED)
                .bankCode(request.getBankCode())
                .bankName(request.getBankName())
                .bankAccountNumber(request.getBankAccountNumber())
                .bankAccountHolder(request.getBankAccountHolder())
                .fraudFlag(fraudCheckResult.flagged())
                .fraudReason(fraudCheckResult.reason())
                .createdAt(now)
                .updatedAt(now)
                .build();

        Claim savedClaim = claimRepository.save(claim);

        // 6. Sinh claim_code
        String claimCode = "HSBT_" + String.format("%06d", savedClaim.getId());

        // 7. Update claim_code vào DB
        savedClaim.setClaimCode(claimCode);

        // 8. Tự động chuyển SUBMITTED → UNDER_REVIEW
        savedClaim.setStatus(ClaimStatus.UNDER_REVIEW);
        savedClaim.setUpdatedAt(LocalDateTime.now());
        claimRepository.save(savedClaim);

        // 9. Lưu chứng từ đã upload lên Cloudinary ở bước 4
        if (!uploadedFiles.isEmpty()) {
            List<ClaimAttachment> attachments = uploadedFiles.stream()
                    .map(uploaded -> ClaimAttachment.builder()
                            .claim(savedClaim)
                            .fileName(uploaded.fileName())
                            .fileUrl(uploaded.fileUrl())
                            .uploadedAt(LocalDateTime.now())
                            .build())
                    .toList();
            claimAttachmentRepository.saveAll(attachments);
        }

        // 10. Lưu 2 dòng vào claim_history
        claimHistoryRepository.save(ClaimHistory.builder()
                .claim(savedClaim)
                .fromStatus("DRAFT")
                .toStatus("SUBMITTED")
                .changedBy("customer")
                .changedAt(now)
                .build());

        claimHistoryRepository.save(ClaimHistory.builder()
                .claim(savedClaim)
                .fromStatus("SUBMITTED")
                .toStatus("UNDER_REVIEW")
                .changedBy("SYSTEM")
                .changedAt(LocalDateTime.now())
                .build());

        List<AttachmentInfo> attachmentInfos = uploadedFiles.isEmpty()
                ? List.of()
                : uploadedFiles.stream()
                        .map(uploaded -> new AttachmentInfo(uploaded.fileName(), uploaded.fileUrl()))
                        .toList();

        return CreateClaimResponse.builder()
                .claimCode(savedClaim.getClaimCode())
                .status(savedClaim.getStatus())
                .submittedDate(savedClaim.getSubmittedDate())
                .customerName(savedClaim.getCustomerName())
                .cccd(savedClaim.getCccd())
                .policyNumber(savedClaim.getPolicyNumber())
                .claimType(savedClaim.getClaimType())
                .hospitalName(savedClaim.getHospitalName())
                .requestedAmount(savedClaim.getRequestedAmount())
                .description(savedClaim.getDescription())
                .bankName(savedClaim.getBankName())
                .bankAccountNumber(savedClaim.getBankAccountNumber())
                .bankAccountHolder(savedClaim.getBankAccountHolder())
                .attachments(attachmentInfos)
                .build();
    }
}
